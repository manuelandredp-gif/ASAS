let currentCaptchaCode = "";
let rucValidado = false;

function generateLocalCaptcha() {
  const canvas = document.createElement("canvas");
  canvas.width = 180;
  canvas.height = 48;
  const ctx = canvas.getContext("2d");
  
  // Background
  ctx.fillStyle = "#f4f8ff";
  ctx.fillRect(0, 0, canvas.width, canvas.height);
  
  // Grid noise
  ctx.strokeStyle = "#dce7f5";
  ctx.lineWidth = 1;
  for(let i = 0; i < 5; i++) {
    ctx.beginPath();
    ctx.moveTo(Math.random() * canvas.width, Math.random() * canvas.height);
    ctx.lineTo(Math.random() * canvas.width, Math.random() * canvas.height);
    ctx.stroke();
  }
  
  // Captcha text generator
  const chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
  let code = "";
  ctx.font = "bold 24px sans-serif";
  ctx.fillStyle = "#071b4d";
  for(let i = 0; i < 5; i++) {
    const c = chars.charAt(Math.floor(Math.random() * chars.length));
    code += c;
    ctx.save();
    ctx.translate(20 + i * 28 + Math.random() * 5, 32 + Math.random() * 5);
    ctx.rotate((Math.random() - 0.5) * 0.4);
    ctx.fillText(c, 0, 0);
    ctx.restore();
  }
  return { code, dataUrl: canvas.toDataURL() };
}

function loadCaptcha() {
  const img = document.getElementById("captchaImg");
  if (!img) return;
  
  if (APP_CONFIG.mode === "DEV") {
    const local = generateLocalCaptcha();
    currentCaptchaCode = local.code;
    img.src = local.dataUrl;
  } else {
    img.src = APP_CONFIG.endpoints.captcha + "?t=" + new Date().getTime();
  }
}

function login() {
  publicLayout(`
    <span class="tag">Acceso Seguro (${APP_CONFIG.mode})</span>
    <h1>Iniciar sesión</h1>
    <p>Ingresa al panel de usuario de ImportEase.</p>
    <div id="login-error" class="alert error" style="display:none;margin-bottom:15px;padding:12px;background:#fef2f2;color:#dc2626;border-radius:8px;border:1px solid #f87171"></div>
    
    <div class="field">
      <label>Correo Electrónico</label>
      <input id="email" type="email" placeholder="correo@ejemplo.com" value="vortexchancay@gmail.com">
    </div>
    <div class="field">
      <label>Contraseña</label>
      <input id="pass" type="password" placeholder="••••••••" value="Demo1234!">
    </div>
    
    <div class="field">
      <label>Código de Seguridad (Captcha)</label>
      <div style="display:flex;gap:10px;align-items:center;margin-bottom:8px;">
        <img id="captchaImg" alt="Captcha" style="border:1px solid var(--linea);border-radius:8px;height:48px;width:180px;">
        <button type="button" class="btn" data-action="reloadCaptcha" style="padding:12px">↻ Recargar</button>
      </div>
      <input id="captcha" type="text" placeholder="Escribe el código de arriba">
    </div>

    <button class="btn primary" id="btnLogin" data-action="doLogin">Ingresar</button>
    <p style="margin-top:18px">¿No tienes cuenta? <a class="link" href="#registro">Crear cuenta</a></p>
    <p style="margin-top:8px"><a class="link" href="#recuperar">¿Olvidaste tu contraseña?</a></p>
  `);
  
  loadCaptcha();
}

function reloadCaptcha() {
  loadCaptcha();
  const cInp = document.getElementById("captcha");
  if (cInp) cInp.value = "";
}

async function doLogin() {
  const email = val("email").trim();
  const pass = val("pass");
  const captcha = val("captcha").trim();
  const err = document.getElementById("login-error");
  
  if (err) err.style.display = "none";
  
  const datos = { email, password: pass, captcha };
  const valResult = Validators.validarFormularioLogin(datos);
  if (!valResult.valid) {
    if (err) {
      err.innerText = valResult.message;
      err.style.display = "block";
    }
    return;
  }

  showLoading("btnLogin", "Verificando...");

  if (APP_CONFIG.mode === "DEV") {
    setTimeout(() => {
      hideLoading("btnLogin");
      if (captcha.toUpperCase() !== currentCaptchaCode) {
        if (err) {
          err.innerText = "Código de seguridad (captcha) incorrecto.";
          err.style.display = "block";
        }
        reloadCaptcha();
        return;
      }
      
      // Acepta credenciales correctas en modo DEV
      if (email === "vortexchancay@gmail.com" && pass === "Demo1234!") {
        data.user.name = "IMPORTADOR LOCAL";
        data.user.email = email;
        data.user.ruc = "20799596291";
        save();
        toast("Sesión iniciada correctamente.");
        go("#dashboard");
      } else {
        if (err) {
          err.innerText = "Credenciales incorrectas (vortexchancay@gmail.com / Demo1234!).";
          err.style.display = "block";
        }
        reloadCaptcha();
      }
    }, 800);
  } else {
    try {
      const res = await fetch(APP_CONFIG.endpoints.login, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email: email, password: pass, captcha: captcha })
      });
      
      if (!res.ok && res.status !== 400 && res.status !== 401 && res.status !== 429) {
        throw new Error("Error en el servidor");
      }
      
      const dataResponse = await res.json();
      hideLoading("btnLogin");
      
      if (!dataResponse.success) {
        if (err) {
          err.innerText = dataResponse.mensaje || "Credenciales incorrectas o captcha inválido.";
          err.style.display = "block";
        }
        reloadCaptcha();
      } else {
        if (dataResponse.usuario) {
          data.user.name = dataResponse.usuario.razonSocial || dataResponse.usuario.nombres;
          data.user.email = dataResponse.usuario.email;
          data.user.ruc = dataResponse.usuario.ruc;
          save();
        }
        toast("Sesión iniciada correctamente.");
        go("#dashboard");
      }
    } catch(e) {
      hideLoading("btnLogin");
      if (err) {
        err.innerText = "Error de conexión con el servidor backend.";
        err.style.display = "block";
      }
      reloadCaptcha();
    }
  }
}

function registro() {
  rucValidado = false;
  publicLayout(`
    <span class="tag">Registro (${APP_CONFIG.mode})</span>
    <h1>Crear cuenta</h1>
    <div id="reg-error" class="alert error" style="display:none;margin-bottom:15px;padding:12px;background:#fef2f2;color:#dc2626;border-radius:8px;border:1px solid #f87171"></div>
    
    <div class="field"><label>Tipo de Usuario</label>
      <select id="rtipo" data-action="selectTipoUsuario">
        <option value="empresa">Empresa (Requiere RUC)</option>
        <option value="persona">Persona Natural</option>
      </select>
    </div>
    
    <div class="grid g2">
      <div class="field"><label>Nombres</label><input id="rn" placeholder="Juan"></div>
      <div class="field"><label>Apellidos</label><input id="ra" placeholder="Pérez"></div>
    </div>
    
    <div class="field" id="fieldRuc">
      <label>RUC (11 dígitos)</label>
      <div style="display:flex; gap:10px; align-items:center; margin-bottom:8px">
        <input id="rruc" placeholder="Ej: 20601234567" maxlength="11" style="flex:1" data-action="rucInput">
        <button type="button" class="btn" id="btnValidarRuc" data-action="validarRuc" style="padding:12px">Validar RUC</button>
      </div>
      <div id="msgRuc" style="font-size:13px; font-weight:600"></div>
    </div>
    
    <div class="field"><label>Correo Electrónico</label><input id="re" type="email" placeholder="correo@ejemplo.com"></div>
    
    <div class="grid g2">
      <div class="field">
        <label>Contraseña</label>
        <input id="rp1" type="password" placeholder="Mínimo 8 caracteres" data-action="checkPasswordStrength">
      </div>
      <div class="field"><label>Confirmar</label><input id="rp2" type="password" placeholder="Repite tu contraseña"></div>
    </div>
    
    <div id="pwStrengthContainer" style="display:none; margin-bottom:15px; font-size:12px; color:var(--muted)">
      <b>Fuerza de la contraseña: </b><span id="pwStrengthText" style="font-weight:bold"></span>
    </div>
    
    <div style="margin: 15px 0; font-size: 13px; color: var(--muted)">
      <label style="display:flex; gap:8px; align-items:center;">
        <input type="checkbox" id="rterm"> Acepto los términos y condiciones
      </label>
    </div>

    <button class="btn primary" id="btnReg" data-action="doRegistro">Crear cuenta</button>
    <p style="margin-top:18px"><a class="link" href="#login">Volver al login</a></p>
  `);
}

function selectTipoUsuario() {
  const tipo = val("rtipo");
  const fieldRuc = document.getElementById("fieldRuc");
  if (fieldRuc) {
    if (APP_CONFIG.mode === "DEV") {
      fieldRuc.style.display = tipo === 'empresa' ? 'block' : 'none';
    } else {
      fieldRuc.style.display = 'block'; // En BACKEND es obligatorio ingresar RUC
    }
  }
}

function checkPasswordStrength() {
  const pw = val("rp1");
  const container = document.getElementById("pwStrengthContainer");
  const text = document.getElementById("pwStrengthText");
  
  if (!container || !text) return;
  
  if (pw.length === 0) {
    container.style.display = "none";
    return;
  }
  
  container.style.display = "block";
  const criteria = {
    len: pw.length >= 8,
    upper: /[A-Z]/.test(pw),
    lower: /[a-z]/.test(pw),
    num: /\d/.test(pw),
    sym: /[^A-Za-z0-9]/.test(pw)
  };
  
  let metCount = 0;
  for (const k in criteria) {
    if (criteria[k]) metCount++;
  }
  
  if (metCount <= 2) {
    text.innerText = "DÉBIL 🔴";
    text.style.color = "var(--rojo)";
  } else if (metCount <= 4) {
    text.innerText = "MEDIA 🟠";
    text.style.color = "var(--naranja)";
  } else {
    text.innerText = "FUERTE 🟢";
    text.style.color = "var(--verde)";
  }
}

async function validarRuc() {
  const ruc = val("rruc").trim();
  const msg = document.getElementById("msgRuc");
  
  if (!msg) return;
  
  if (!ruc) {
    msg.innerText = "Ingresa el número de RUC.";
    msg.style.color = "var(--rojo)";
    rucValidado = false;
    return;
  }
  
  const valResult = Validators.validarRuc(ruc);
  if (!valResult.valid) {
    msg.innerText = "✘ " + valResult.message;
    msg.style.color = "var(--rojo)";
    rucValidado = false;
    return;
  }
  
  showLoading("btnValidarRuc", "Validando...");
  
  if (APP_CONFIG.mode === "DEV") {
    setTimeout(() => {
      hideLoading("btnValidarRuc");
      msg.innerText = "✔ RUC válido (Estructura OK - Modo DEV).";
      msg.style.color = "var(--verde)";
      rucValidado = true;
    }, 600);
  } else {
    try {
      const res = await fetch(APP_CONFIG.endpoints.validarRuc + "?ruc=" + ruc);
      hideLoading("btnValidarRuc");
      
      if (res.status === 200) {
        const contribuyente = await res.json();
        msg.innerText = "✔ RUC válido: " + (contribuyente.razonSocial || "Verificado en SUNAT");
        msg.style.color = "var(--verde)";
        rucValidado = true;
        
        // Auto-fill names if they are empty
        const rn = document.getElementById("rn");
        if (rn && contribuyente.razonSocial) {
          rn.value = contribuyente.razonSocial;
        }
      } else {
        msg.innerText = "✘ RUC no encontrado en SUNAT.";
        msg.style.color = "var(--rojo)";
        rucValidado = false;
      }
    } catch(e) {
      hideLoading("btnValidarRuc");
      msg.innerText = "✘ Error de conexión al validar RUC.";
      msg.style.color = "var(--rojo)";
      rucValidado = false;
    }
  }
}

async function doRegistro() {
  const tipo = val("rtipo");
  const nom = val("rn").trim();
  const ape = val("ra").trim();
  const email = val("re").trim();
  const pass1 = val("rp1");
  const pass2 = val("rp2");
  const ruc = val("rruc").trim();
  const terms = document.getElementById("rterm")?.checked;
  const err = document.getElementById("reg-error");
  
  if (err) err.style.display = "none";
  
  const datos = { tipo, nombres: nom, apellidos: ape, email, password: pass1, ruc, terms };
  const valResult = Validators.validarFormularioRegistro(datos);
  if (!valResult.valid) {
    if (err) {
      err.innerText = valResult.message;
      err.style.display = "block";
    }
    return;
  }
  
  if (pass1 !== pass2) {
    if (err) {
      err.innerText = "Las contraseñas no coinciden.";
      err.style.display = "block";
    }
    return;
  }
  
  if (!rucValidado) {
    if (err) {
      err.innerText = "Debes validar el RUC antes de registrarte.";
      err.style.display = "block";
    }
    return;
  }

  showLoading("btnReg", "Registrando...");

  if (APP_CONFIG.mode === "DEV") {
    setTimeout(() => {
      hideLoading("btnReg");
      toast("Cuenta creada exitosamente (DEV).");
      go("#login");
    }, 800);
  } else {
    try {
      const payload = {
        email: email,
        passwordHash: pass1,
        ruc: ruc,
        razonSocial: nom + " " + ape
      };

      const res = await fetch(APP_CONFIG.endpoints.registro, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
      });
      
      const dataResponse = await res.json();
      hideLoading("btnReg");
      
      if (!dataResponse.success) {
        if (err) {
          err.innerText = dataResponse.mensaje || "Error al registrar la cuenta.";
          err.style.display = "block";
        }
      } else {
        toast("Cuenta creada exitosamente.");
        go("#login");
      }
    } catch(e) {
      hideLoading("btnReg");
      if (err) {
        err.innerText = "Error de conexión con el servidor.";
        err.style.display = "block";
      }
    }
  }
}

function recuperar() {
  publicLayout(`
    <span class="tag">Recuperación (${APP_CONFIG.mode})</span>
    <h1>Restablecer acceso</h1>
    <p>Te enviaremos un enlace a tu correo para restablecer tu contraseña.</p>
    <div id="rec-error" class="alert error" style="display:none;margin-bottom:15px;padding:12px;background:#fef2f2;color:#dc2626;border-radius:8px;border:1px solid #f87171"></div>
    <div class="field"><label>Correo Electrónico</label><input id="recemail" placeholder="correo@ejemplo.com"></div>
    <button class="btn primary" id="btnRecuperar" data-action="doRecuperar">Enviar enlace</button>
    <p style="margin-top:18px"><a class="link" href="#login">Volver al login</a></p>
  `);
}

async function doRecuperar() {
  const email = val("recemail").trim();
  const err = document.getElementById("rec-error");
  
  if (err) err.style.display = "none";
  
  const valResult = Validators.validarEmail(email);
  if (!valResult.valid) {
    if (err) {
      err.innerText = valResult.message;
      err.style.display = "block";
    }
    return;
  }
  
  showLoading("btnRecuperar", "Enviando...");
  
  if (APP_CONFIG.mode === "DEV") {
    setTimeout(() => {
      hideLoading("btnRecuperar");
      toast("Se ha enviado un enlace de recuperación (DEV).");
      go("#login");
    }, 600);
  } else {
    try {
      const res = await fetch("/api/usuario/recuperar", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ email })
      });
      const dataResponse = await res.json();
      hideLoading("btnRecuperar");
      
      toast(dataResponse.mensaje || "Se ha enviado un enlace de recuperación.");
      go("#login");
    } catch(e) {
      hideLoading("btnRecuperar");
      toast("Enlace enviado.");
      go("#login");
    }
  }
}
