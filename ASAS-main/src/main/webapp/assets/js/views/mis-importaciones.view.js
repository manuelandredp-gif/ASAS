function mis(){
  const cur=data.imports.find(x=>x.progress<100)||data.imports[0];
  appLayout("mis", `
    <section class="hero">
      <span class="tag">Módulo Mis Importaciones</span>
      <h1>Tus importaciones en un solo lugar</h1>
      <p>Revisa el estado, filtra por producto y continúa sin perder contexto.</p>
      <div class="btns"><a class="btn primary" href="#nueva-importacion">Nueva Importación</a><a class="btn secondary" href="#aprender">Aprender</a></div>
    </section>
    <section class="current" style="margin-bottom:22px">
      <span class="tag">Importación actual</span>
      <h2>${cur.product}</h2>
      <p>${cur.next}</p>
      <div style="display:flex;justify-content:space-between"><b>Progreso</b><b>${cur.progress}%</b></div>
      <div class="progress" style="margin-top:12px"><i style="width:${cur.progress}%"></i></div>
      <div class="btns"><a class="btn primary" href="#nueva-importacion">Continuar proceso</a><a class="btn secondary" href="#detalle/${cur.id}">Ver detalle</a></div>
    </section>
    <section class="grid g4">
      ${kpi("Activas",data.imports.filter(x=>x.progress<100).length,"En proceso.")}
      ${kpi("Finalizadas",data.imports.filter(x=>x.progress===100).length,"Completadas.")}
      ${kpi("Pendientes",data.imports.reduce((a,i)=>a+i.docs.filter(d=>d.status==="Pendiente").length,0),"Documentos.")}
      ${kpi("Alertas",data.imports.filter(x=>x.risk!=="Bajo").length,"Revisión.")}
    </section>
    <section class="section" style="margin-top:22px">
      <div class="mini-title">Filtros</div><h2>Refina tu búsqueda</h2>
      <div class="grid g2"><div class="field"><label>Estado</label><select id="fs"><option>Todos</option><option>Borrador</option><option>En revisión</option></select></div><div class="field"><label>Producto</label><input id="fp" placeholder="Busca por producto"></div></div>
    </section>
    <section class="section"><div class="mini-title">Listado</div><h2>Mis importaciones</h2><div id="table">${table(data.imports)}</div></section>
  `);
  
  const fs = document.getElementById("fs");
  const fp = document.getElementById("fp");
  if(fs) fs.addEventListener("change", filterImports);
  if(fp) fp.addEventListener("input", filterImports);
}
function table(list){
  if(list.length === 0) {
    return renderEmptyState("Aún no tienes importaciones", "Utiliza el asistente guiado para crear tu primer expediente preliminar.", "Crear primera importación", "#nueva-importacion");
  }
  return `<div class="table-wrap"><table><thead><tr><th>Código</th><th>Producto</th><th>Fecha</th><th>Estado</th><th>Progreso</th><th>Acciones</th></tr></thead><tbody>${list.map(i=>`<tr><td><b>${i.code}</b></td><td>${i.product}<small>${i.next}</small></td><td>${i.date}</td><td><span class="badge ${badge(i.status)}">${i.status}</span></td><td><b>${i.progress}%</b><div class="progress"><i style="width:${i.progress}%"></i></div></td><td><div class="btns" style="margin:0"><a class="btn secondary" href="#detalle/${i.id}">Ver</a><button class="btn ghost" data-action="download" data-args="${i.id}">PDF</button><button class="btn danger" data-action="removeImp" data-args="${i.id}">Eliminar</button></div></td></tr>`).join("")}</tbody></table></div>`
}
function filterImports(){const s=val("fs"),p=val("fp").toLowerCase();document.getElementById("table").innerHTML=table(data.imports.filter(i=>(s==="Todos"||i.status===s)&&i.product.toLowerCase().includes(p)))}
function removeImp(id){confirmBox("Eliminar expediente","¿Estás seguro de que deseas eliminar este expediente? Se quitará de tu listado local de forma definitiva.",()=>{data.imports=data.imports.filter(x=>x.id!==id);save();mis();toast("Expediente eliminado.");})}
