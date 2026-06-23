function dashboard(){
  const active=data.imports.filter(x=>x.progress<100).length;
  const done=data.imports.filter(x=>x.progress===100).length;
  const pend=data.imports.reduce((a,i)=>a+i.docs.filter(d=>d.status==="Pendiente").length,0);
  const current=data.imports.find(x=>x.progress<100)||data.imports[0];
  
  appLayout("dashboard", `
    <section class="hero">
      <span class="tag">Módulo Inicio (${APP_CONFIG.mode})</span>
      <div class="welcome">
        <div>
          <h1>Bienvenido a ImportEase</h1>
          <p>Desde este dashboard puedes ver en qué módulo estás, continuar tu importación, revisar documentos pendientes y aprender conceptos clave.</p>
          <div class="btns">
            <a class="btn primary" href="#nueva-importacion">Nueva Importación</a>
            <a class="btn secondary" href="#mis-importaciones">Mis Importaciones</a>
          </div>
        </div>
        <div class="current">
          <div class="mini-title">Importación actual</div>
          <h2>${current.product}</h2>
          <p>${current.next}</p>
          <div style="display:flex;justify-content:space-between"><b>${current.progress}% completado</b><span class="badge ${badge(current.status)}">${current.status}</span></div>
          <div class="progress" style="margin-top:14px"><i style="width:${current.progress}%"></i></div>
          <div class="btns" style="margin-top:14px">
            <button class="btn primary" style="padding:8px 12px; min-height:36px; font-size:12px" data-action="continueCurrentImport">Continuar donde lo dejaste →</button>
          </div>
        </div>
      </div>
    </section>
    
    <section class="grid g4">
      ${kpi("Importaciones activas",active,"Operaciones en curso.")}
      ${kpi("Finalizadas",done,"Expedientes cerrados.")}
      ${kpi("Docs pendientes",pend,"Documentos por completar.")}
      ${kpi("Alertas",data.imports.filter(x=>x.risk!=="Bajo").length,"Casos con revisión.")}
    </section>
    
    <section class="grid g2" style="margin-top:22px">
      <div class="section">
        <div class="mini-title">Accesos rápidos</div>
        <h2>Continúa sin perder tiempo</h2>
        <div class="grid g2">
          ${quick("＋","Nueva Importación","Crea un expediente guiado.","#nueva-importacion")}
          ${quick("▧","Aprender","Revisa conceptos y cursos.","#aprender")}
        </div>
        ${APP_CONFIG.mode === "DEV" ? `<button class="btn danger" data-action="clearDevData" style="margin-top:18px; width:100%">Limpiar datos DEV 🗑️</button>` : ''}
      </div>
      <div class="section">
        <div class="mini-title">Actividad reciente</div>
        <h2>Últimos movimientos</h2>
        ${data.activity.map(x=>`<div class="doc" style="margin-bottom:10px"><span class="icon" style="margin:0">✓</span><b>${x}</b></div>`).join("")}
      </div>
    </section>
  `);
}

function continueCurrentImport() {
  go("#nueva-importacion");
}

function clearDevData() {
  confirmBox("Limpiar todos los datos DEV", "Esto borrará el localStorage y restablecerá la base de datos DEV simulada. ¿Confirmar?", () => {
    localStorage.clear();
    toast("Datos DEV restablecidos.");
    setTimeout(() => {
      window.location.reload();
    }, 800);
  });
}
