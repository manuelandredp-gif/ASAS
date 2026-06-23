const steps = ["Producto","Uso","Permisos","Documentos","Costos","Riesgo","Cronograma","Resultado"];
const modules = {
  dashboard:"Inicio",
  nueva:"Nueva Importación",
  mis:"Mis Importaciones",
  detalle:"Detalle de Importación",
  herramientas:"NS Herramientas",
  aprender:"Aprender",
  ayuda:"Ayuda",
  perfil:"Mi Cuenta"
};

let wizard = {step:1, product:"Audífonos Bluetooth", qty:10, fob:100, use:"Personal", docs:null};
let detailTab = "resumen";
let profileTab = "perfil";

document.addEventListener("DOMContentLoaded", () => {
    data = loadStorage();
    const savedWizard = localStorage.getItem("importease_wizard_state");
    if (savedWizard) {
      try { Object.assign(wizard, JSON.parse(savedWizard)); } catch(e) {}
    }
    if (!wizard.docs) wizard.docs = docs().map(d=>({...d, checked:d.required}));
    router();
});
window.addEventListener("hashchange",router);

// Global event delegation para cumplir con CSP estricto
document.addEventListener("click", (e) => {
  const btn = e.target.closest("[data-action]");
  if (btn) {
    const action = btn.getAttribute("data-action");
    const rawArgs = btn.getAttribute("data-args");
    let args = rawArgs;
    if (rawArgs) {
      try {
        args = JSON.parse(rawArgs);
      } catch(err) {
        args = rawArgs;
      }
    }
    
    if (typeof window[action] === "function") {
      if (args !== undefined && args !== null) {
         Array.isArray(args) ? window[action](...args) : window[action](args);
      } else {
         window[action]();
      }
    } else {
      if (action === "setWizardUse") {
         wizard.use = args;
         nueva();
      } else if (action === "setDetailTab") {
         detailTab = args.tab;
         detalle(args.id);
      } else if (action === "setProfileTab") {
         profileTab = args;
         perfil();
      } else if (action === "closeModal") {
         closeModal();
      } else {
         console.error("Acción no registrada: " + action);
      }
    }
  }
});

document.addEventListener("change", (e) => {
  const target = e.target.closest("[data-action]");
  if (!target) return;
  const action = target.getAttribute("data-action");
  
  if (action === "selectTipoUsuario") {
     if (typeof selectTipoUsuario === "function") selectTipoUsuario();
  } else {
     console.error("Acción no registrada (change): " + action);
  }
});

document.addEventListener("input", (e) => {
  const target = e.target.closest("[data-action]");
  if (!target) return;
  const action = target.getAttribute("data-action");
  
  if (action === "checkPasswordStrength") {
     if (typeof checkPasswordStrength === "function") checkPasswordStrength();
  } else if (action === "searchAprender") {
     if (typeof filterTopics === "function") filterTopics();
  } else if (action === "searchAyuda") {
     if (typeof filterFaq === "function") filterFaq();
  } else if (action === "rucInput") {
     rucValidado = false;
     const msg = document.getElementById("msgRuc");
     if (msg) msg.innerText = "";
  } else {
     console.error("Acción no registrada (input): " + action);
  }
});

function publicLayout(view){
  const root = document.getElementById("root");
  root.innerHTML = `
    <main class="public">
      <section class="login-card">
        <div class="login-left">
          <div class="brand"><span class="logo">IE</span><div><b>ImportEase</b><small>Plataforma aduanera</small></div></div>
          <span class="tag">Importar a Perú nunca fue tan fácil</span>
          <h1>Tu guía simple para importar con seguridad</h1>
          <p>Analiza productos, revisa documentos, calcula costos referenciales y genera un expediente preliminar.</p>
          <div class="simple-art"><div class="ship"></div><div class="box"></div><div class="clip"></div></div>
        </div>
        <div class="login-right">${view}</div>
      </section>
    </main>`;
}

function appLayout(route, view){
  const root = document.getElementById("root");
  root.innerHTML = `
  <div class="app">
    <aside class="sidebar">
      <a class="brand" href="#dashboard"><span class="logo">IE</span><div><b>ImportEase</b><small>Plataforma aduanera</small></div></a>
      <nav class="nav">
        ${nav("dashboard","⌂","Inicio",route)}
        ${nav("nueva","＋","Nueva importación",route)}
        ${nav("mis","⌕","Mis importaciones",route)}
        ${nav("herramientas","⚙","NS Herramientas",route)}
        ${nav("aprender","▧","Aprender",route)}
        ${nav("ayuda","?","Ayuda",route)}
        ${nav("perfil","♙","Mi cuenta",route)}
      </nav>
      <div class="support">
        <strong>¿Necesitas ayuda?</strong>
        <p>Estamos aquí para acompañarte durante tu importación.</p>
        <button id="btnSoporte">Contactar soporte →</button>
      </div>
    </aside>
    <main class="main">
      <header class="topbar">
        <div>
          <div class="module-pill"><i class="dot"></i>${modules[route]||"Inicio"}</div>
          <div class="crumb">Inicio › ${modules[route]||"Inicio"}</div>
        </div>
        <div class="user"><span class="dev" style="${APP_CONFIG.mode==='DEV'?'':'background:#fff7e8;color:#b45309;border-color:#fed7aa'}">${APP_CONFIG.mode}</span><span class="avatar">${initials(data.user.name)}</span></div>
      </header>
      <section class="content">${view}</section>
    </main>
  </div>`;
  document.querySelectorAll(".nav a").forEach(a=>a.classList.toggle("active",a.dataset.route===route));
  const btnSoporte = document.getElementById("btnSoporte");
  if (btnSoporte) {
    btnSoporte.addEventListener("click", () => go('#ayuda'));
  }
}
function nav(route,icon,label,current){const h = route==='nueva'?'nueva-importacion':route==='mis'?'mis-importaciones':route;return `<a data-route="${route}" href="#${h}"><span>${icon}</span>${label}</a>`}
