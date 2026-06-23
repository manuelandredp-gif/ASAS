const Validators = {
  validarEmail(email) {
    if (!email) return { valid: false, message: "El correo electrónico es obligatorio." };
    const regex = /^[\w.\-]+@[\w.\-]+\.[a-zA-Z]{2,}$/;
    if (!regex.test(email)) return { valid: false, message: "Ingresa un correo electrónico válido." };
    return { valid: true };
  },

  validarPassword(password) {
    if (!password) return { valid: false, message: "La contraseña es obligatoria." };
    if (password.length < 8) return { valid: false, message: "La contraseña debe tener al menos 8 caracteres." };
    const hasUpper = /[A-Z]/.test(password);
    const hasLower = /[a-z]/.test(password);
    const hasDigit = /\d/.test(password);
    const hasSpecial = /[^A-Za-z0-9]/.test(password);
    if (!hasUpper || !hasLower || !hasDigit || !hasSpecial) {
      return { valid: false, message: "La contraseña debe incluir mayúsculas, minúsculas, números y un carácter especial." };
    }
    return { valid: true };
  },

  validarRuc(ruc) {
    if (!ruc) return { valid: false, message: "El RUC es obligatorio." };
    if (ruc.length !== 11 || isNaN(ruc)) return { valid: false, message: "El RUC debe tener exactamente 11 dígitos numéricos." };
    
    const prefijo = ruc.substring(0, 2);
    if (!["10", "15", "17", "20"].includes(prefijo)) {
      return { valid: false, message: "El RUC debe iniciar con 10, 15, 17 o 20." };
    }

    let suma = 0;
    const multiplicadores = [5, 4, 3, 2, 7, 6, 5, 4, 3, 2];
    for (let i = 0; i < 10; i++) {
      suma += parseInt(ruc.charAt(i)) * multiplicadores[i];
    }
    let resto = suma % 11;
    let digitoValidacion = 11 - resto;
    if (digitoValidacion === 10) digitoValidacion = 0;
    if (digitoValidacion === 11) digitoValidacion = 1;

    if (parseInt(ruc.charAt(10)) !== digitoValidacion) {
      return { valid: false, message: "El RUC ingresado no pasa la validación de estructura (Módulo 11)." };
    }

    return { valid: true };
  },

  validarCaptcha(captcha) {
    if (!captcha || captcha.trim().isEmpty || captcha.trim() === "") {
      return { valid: false, message: "Ingresa el código de seguridad (captcha)." };
    }
    return { valid: true };
  },

  validarProducto(p) {
    if (!p || p.trim() === "") {
      return { valid: false, message: "El producto no puede estar vacío." };
    }
    return { valid: true };
  },

  validarNumeroMayorCero(n) {
    const val = Number(n);
    if (isNaN(val) || val <= 0) {
      return { valid: false, message: "El valor debe ser un número mayor a cero." };
    }
    return { valid: true };
  },

  validarFormularioRegistro(datos) {
    const vEmail = this.validarEmail(datos.email);
    if (!vEmail.valid) return vEmail;

    const vPass = this.validarPassword(datos.password);
    if (!vPass.valid) return vPass;

    if (datos.tipo === "empresa" || datos.ruc) {
      const vRuc = this.validarRuc(datos.ruc);
      if (!vRuc.valid) return vRuc;
    }

    if (!datos.nombres || !datos.apellidos) {
      return { valid: false, message: "Nombres y apellidos son obligatorios." };
    }

    if (!datos.terms) {
      return { valid: false, message: "Debes aceptar los términos y condiciones." };
    }

    return { valid: true };
  },

  validarFormularioLogin(datos) {
    const vEmail = this.validarEmail(datos.email);
    if (!vEmail.valid) return vEmail;

    if (!datos.password) {
      return { valid: false, message: "La contraseña es obligatoria." };
    }

    if (!datos.captcha) {
      return { valid: false, message: "El captcha es obligatorio." };
    }

    return { valid: true };
  },

  validarPasoWizard(step, wizardState) {
    if (step === 1) {
      const vProd = this.validarProducto(wizardState.product);
      if (!vProd.valid) return vProd;
      const vQty = this.validarNumeroMayorCero(wizardState.qty);
      if (!vQty.valid) return { valid: false, message: "Cantidad: " + vQty.message };
      const vFob = this.validarNumeroMayorCero(wizardState.fob);
      if (!vFob.valid) return { valid: false, message: "FOB: " + vFob.message };
    }
    if (step === 2) {
      if (!wizardState.use) {
        return { valid: false, message: "Debes seleccionar un uso (Personal o Comercial)." };
      }
    }
    return { valid: true };
  }
};
