function perfil(){
  const u=data.user;
  appLayout("perfil",`
    <section class="hero">
      <span class="tag">Módulo Mi Cuenta (${APP_CONFIG.mode})</span>
      <div class="profile-head">
        <span class="profile-pic">👤</span>
        <div>
          <h1>Mi perfil</h1>
          <h2>${u.name}</h2>
          <p>${u.email}<br>${u.phone}</p>
        </div>
        <button class="btn secondary" data-action="setProfileTab" data-args="perfil">Editar perfil</button>
      </div>
      <div class="grid g3" style="margin-top:22px">
        ${kpi("Empresa",u.company || "No especificada","Opcional")}
        ${kpi("Tipo usuario",u.type,"Cuenta actual")}
        ${kpi("Miembro desde",u.since || "Reciente","Fecha registro")}
      </div>
    </section>
    <section class="section">
      <div class="tabs">
        ${["perfil","seguridad","preferencias","actividad","sesiones"].map(t=>`<button class="tab ${profileTab===t?'active':''}" data-action="setProfileTab" data-args="${t}">${cap(t)}</button>`).join("")}
      </div>
      <div style="margin-top:20px">
        ${profileContent()}
      </div>
    </section>
  `);
}

function profileContent(){
  const u=data.user;
  if(profileTab==="seguridad") return `
    <h2>Seguridad</h2>
    <div class="grid g2">
      <div class="field"><label>Contraseña actual</label><input type="password" id="pcurrent"></div>
      <div class="field"><label>Nueva contraseña</label><input type="password" id="pnueva"></div>
      <div class="field"><label>Confirmar nueva contraseña</label><input type="password" id="pconfirmar"></div>
    </div>
    <button class="btn primary" id="btnChangePw" data-action="changePassword">Cambiar contraseña</button>
  `;
  
  if(profileTab==="preferencias") return `
    <h2>Preferencias</h2>
    <div class="grid g2">
      <div class="field">
        <label>Idioma</label>
        <select id="prefLang"><option>Español</option><option>English</option></select>
      </div>
      <div class="field">
        <label>Notificaciones</label>
        <select id="prefNotif"><option>Activadas</option><option>Desactivadas</option></select>
      </div>
    </div>
    <button class="btn primary" data-action="toast" data-args="Preferencias guardadas exitosamente.">Guardar preferencias</button>
  `;
  
  if(profileTab==="actividad") return `
    <h2>Actividad Reciente</h2>
    <div class="grid">
      ${data.activity.map(x=>`<div class="doc" style="box-shadow:none; margin-bottom:8px; padding:10px; border:1px solid var(--linea)"><b>✓ ${x}</b></div>`).join("")}
    </div>
  `;
  
  if(profileTab==="sesiones") return `
    <h2>Sesiones Activas</h2>
    <div class="quick-card" style="margin-bottom:15px">
      <h3>Dispositivo actual</h3>
      <p>Windows · Chrome · TACNA, PE · Activa ahora</p>
    </div>
    <button class="btn danger" data-action="logout" style="width:100%">Cerrar sesión en todos los dispositivos</button>
  `;
  
  return `
    <h2>Editar Perfil</h2>
    <div class="grid g2">
      <div class="field"><label>Nombre / Razón Social</label><input id="pn" value="${u.name}"></div>
      <div class="field"><label>Correo Electrónico</label><input id="pe" value="${u.email}"></div>
      <div class="field"><label>Teléfono</label><input id="pp" value="${u.phone}"></div>
      <div class="field"><label>RUC/DNI</label><input id="pr" value="${u.ruc}"></div>
      <div class="field"><label>Empresa</label><input id="pc" value="${u.company}"></div>
      <div class="field">
        <label>Tipo de Cuenta</label>
        <select id="pt">
          <option ${u.type==='Particular'?'selected':''}>Particular</option>
          <option ${u.type==='Empresa'?'selected':''}>Empresa</option>
        </select>
      </div>
    </div>
    <div style="display:flex; justify-content:space-between; align-items:center; margin-top:20px">
      <button class="btn primary" id="btnSaveProfile" data-action="saveProfile">Guardar cambios</button>
      <button class="btn danger" data-action="logout">Cerrar sesión 🚪</button>
    </div>
  `;
}

async function saveProfile(){
  const name=val("pn").trim();
  const email=val("pe").trim();
  const phone=val("pp").trim();
  const ruc=val("pr").trim();
  const company=val("pc").trim();
  const type=val("pt");
  
  const valEmail = Validators.validarEmail(email);
  if(!valEmail.valid) {
    showError("Perfil", valEmail.message);
    return;
  }
  
  if (APP_CONFIG.mode === "DEV") {
    Object.assign(data.user, { name, email, phone, ruc, company, type });
    save();
    toast("Perfil actualizado (DEV)");
    perfil();
  } else {
    // Si estamos en BACKEND, el controlador pide passwordActual para actualizar perfil
    confirmBox("Confirmar Actualización", "Para guardar los cambios en el servidor, ingresa tu contraseña actual:<br><input type='password' id='confirmPassProfile' style='margin-top:10px; width:100%'>", () => {
      const passwordActual = document.getElementById("confirmPassProfile").value;
      if (!passwordActual) {
        toast("Contraseña requerida.");
        return;
      }
      
      showLoading("btnSaveProfile", "Guardando...");
      fetch("/api/usuario/perfil", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ nombre: name, correo: email, passwordActual })
      })
      .then(res => res.json())
      .then(resData => {
        hideLoading("btnSaveProfile");
        if (resData.success) {
          Object.assign(data.user, { name, email, phone, ruc, company, type });
          save();
          toast("Perfil actualizado en el servidor.");
          perfil();
        } else {
          showError("Error al Guardar", resData.mensaje || "No se pudo actualizar. Contraseña incorrecta.");
        }
      })
      .catch(e => {
        hideLoading("btnSaveProfile");
        showError("Error de Conexión", "No se pudo actualizar el perfil.");
      });
    });
  }
}

function changePassword() {
  const current = val("pcurrent");
  const nueva = val("pnueva");
  const confirmar = val("pconfirmar");
  
  if (!current) {
    showError("Seguridad", "Debes ingresar tu contraseña actual.");
    return;
  }
  
  const valResult = Validators.validarPassword(nueva);
  if (!valResult.valid) {
    showError("Nueva Contraseña", valResult.message);
    return;
  }
  
  if (nueva !== confirmar) {
    showError("Seguridad", "La nueva contraseña y su confirmación no coinciden.");
    return;
  }
  
  if (APP_CONFIG.mode === "DEV") {
    toast("Contraseña actualizada (DEV).");
    document.getElementById("pcurrent").value = "";
    document.getElementById("pnueva").value = "";
    document.getElementById("pconfirmar").value = "";
  } else {
    showLoading("btnChangePw", "Guardando...");
    fetch("/api/usuario/contrasena", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ actual: current, nueva: nueva, confirmar: confirmar })
    })
    .then(res => res.json())
    .then(resData => {
      hideLoading("btnChangePw");
      if (resData.success) {
        toast("Contraseña actualizada correctamente.");
        document.getElementById("pcurrent").value = "";
        document.getElementById("pnueva").value = "";
        document.getElementById("pconfirmar").value = "";
      } else {
        showError("Error al cambiar contraseña", resData.mensaje || "Verifica tu contraseña actual.");
      }
    })
    .catch(e => {
      hideLoading("btnChangePw");
      showError("Error de Conexión", "No se pudo cambiar la contraseña.");
    });
  }
}

function logout() {
  if (APP_CONFIG.mode === "DEV") {
    toast("Sesión cerrada (DEV).");
    go("#login");
  } else {
    fetch("/api/usuario/logout", { method: "POST" })
    .then(() => {
      toast("Sesión cerrada.");
      go("#login");
    })
    .catch(() => {
      go("#login");
    });
  }
}
