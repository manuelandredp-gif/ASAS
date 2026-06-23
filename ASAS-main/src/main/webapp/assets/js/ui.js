function money(n){return "USD "+Number(n||0).toFixed(2)}
function go(h){location.hash=h}
function initials(n){return (n||"IL").split(" ").map(x=>x[0]).join("").slice(0,2)}
function toast(msg){document.querySelectorAll(".toast").forEach(x=>x.remove());const t=document.createElement("div");t.className="toast";t.textContent=msg;document.body.appendChild(t);setTimeout(()=>t.remove(),2500)}
function modal(title,text){const m=document.createElement("div");m.className="modal-bg";m.innerHTML=`<div class="modal"><h2>${title}</h2><p>${text}</p><div class="btns" style="justify-content:flex-end"><button class="btn primary" data-action="closeModal">Entendido</button></div></div>`;document.body.appendChild(m)}
function confirmBox(title,text,ok){const m=document.createElement("div");m.className="modal-bg";m.innerHTML=`<div class="modal"><h2>${title}</h2><p>${text}</p><div class="btns" style="justify-content:flex-end"><button class="btn ghost" data-action="closeModal">Cancelar</button><button class="btn danger" id="okBtn">Confirmar</button></div></div>`;document.body.appendChild(m);m.querySelector("#okBtn").addEventListener("click", ()=>{m.remove();ok();});}
function val(id){return document.getElementById(id)?.value||""}
function cap(s){return s.charAt(0).toUpperCase()+s.slice(1)}
function badge(s){s=(s||"").toLowerCase();if(s.includes("lista")||s.includes("final"))return"green";if(s.includes("pendiente")||s.includes("borrador")||s.includes("revisión"))return"orange";return"blue"}
function info(a,b){return `<div class="info"><span>${a}</span><b>${b}</b></div>`}
function kpi(t,n,d){return `<div class="kpi"><span>${t}</span><b>${n}</b><p>${d}</p></div>`}
function quick(i,t,d,h){return `<a class="quick-card" href="${h}"><span class="icon">${i}</span><h3>${t}</h3><p>${d}</p></a>`}
function download(id){const i=data.imports.find(x=>x.id===id);if(!i)return;file(`${i.code}_expediente.txt`,`EXPEDIENTE ${i.code}\nProducto: ${i.product}\nEstado: ${i.status}\nPartida: ${i.hs}\nRiesgo: ${i.risk}\nTotal: ${money(i.costs.final)}`);toast("Expediente descargado")}
function downloadCurrent(){file("expediente_preliminar.txt",`Producto: ${wizard.product}\nPartida: ${hs(wizard.product)}\nRiesgo: ${risk(wizard.product)}`);toast("Expediente descargado")}
function file(name,content){const b=new Blob([content],{type:"text/plain;charset=utf-8"});const a=document.createElement("a");a.href=URL.createObjectURL(b);a.download=name;a.click();URL.revokeObjectURL(a.href)}

// Aliases y Funciones Solicitadas de UI
function showToast(msg) { toast(msg); }
function showError(title, msg) { modal("⚠️ " + title, `<div style="color:var(--rojo); font-weight:600">${msg}</div>`); }
function showSuccess(title, msg) { modal("✨ " + title, `<div style="color:var(--verde); font-weight:600">${msg}</div>`); }
function showModal(title, text) { modal(title, text); }
function closeModal() {
  const m = document.querySelector('.modal-bg');
  if(m) m.remove();
}
function confirmDialog(title, text, ok) { confirmBox(title, text, ok); }

function showLoading(btnId, text = "Cargando...") {
  const btn = document.getElementById(btnId);
  if (btn) {
    btn.dataset.originalHtml = btn.innerHTML;
    btn.disabled = true;
    btn.innerHTML = `<span class="spinner" style="display:inline-block; width:12px; height:12px; border:2px solid currentColor; border-top-color:transparent; border-radius:50%; animation:spin 0.6s linear infinite; margin-right:8px;"></span>${text}`;
  }
}

function hideLoading(btnId) {
  const btn = document.getElementById(btnId);
  if (btn && btn.dataset.originalHtml) {
    btn.innerHTML = btn.dataset.originalHtml;
    btn.disabled = false;
  }
}

function renderEmptyState(title, desc, actionText, actionHash) {
  return `
    <div class="quick-card" style="text-align:center; padding:40px; background:var(--card); border:1px dashed var(--linea)">
      <div style="font-size:48px; margin-bottom:15px">🔍</div>
      <h3>${title}</h3>
      <p style="color:var(--muted); margin-bottom:20px">${desc}</p>
      ${actionText ? `<a class="btn primary" href="${actionHash}">${actionText}</a>` : ""}
    </div>
  `;
}

function renderBadge(status) {
  return `<span class="badge ${badge(status)}">${status}</span>`;
}

function renderProgress(percent) {
  return `
    <div style="display:flex; justify-content:space-between; font-size:12px; margin-bottom:4px">
      <b>Progreso</b><b>${percent}%</b>
    </div>
    <div class="progress"><i style="width:${percent}%"></i></div>
  `;
}

function setActiveNav(route) {
  document.querySelectorAll(".nav a").forEach(a => {
    a.classList.toggle("active", a.dataset.route === route);
  });
}

function setModuleTitle(title) {
  const modulePill = document.querySelector(".module-pill");
  const crumb = document.querySelector(".crumb");
  if (modulePill) modulePill.innerHTML = `<i class="dot"></i>${title}`;
  if (crumb) crumb.textContent = `Inicio › ${title}`;
}

