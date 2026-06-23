function detalle(id){
  const imp=data.imports.find(x=>x.id===id)||data.imports[0];
  appLayout("detalle",`
    <section class="hero">
      <span class="tag">Expediente ${imp.code}</span>
      <h1>${imp.product}</h1>
      <p>${imp.status} · ${imp.next}</p>
      <div class="btns"><button class="btn primary" data-action="download" data-args="${imp.id}">Descargar PDF</button><a class="btn secondary" href="#nueva-importacion">Continuar</a><a class="btn ghost" href="#mis-importaciones">Volver</a></div>
      <div class="progress" style="margin-top:20px"><i style="width:${imp.progress}%"></i></div>
    </section>
    <section class="section">
      <div class="tabs">${["resumen","documentos","restricciones","costos","historial"].map(t=>`<button class="tab ${detailTab===t?'active':''}" data-action="setDetailTab" data-args='{"tab":"${t}","id":"${imp.id}"}'>${cap(t)}</button>`).join("")}</div>
      ${detailContent(imp)}
    </section>
  `);
}
function detailContent(i){
  if(detailTab==="documentos") return `<div class="grid g2">${i.docs.map(d=>`<div class="quick-card"><span class="badge ${d.required?'orange':'blue'}">${d.status}</span><h3>${d.name}</h3><p>${d.desc}</p></div>`).join("")}</div>`;
  if(detailTab==="restricciones") return `<div class="grid g2">${i.restrictions.map(r=>`<div class="quick-card"><span class="badge ${r.status==='No aplica'?'green':r.status==='Requiere'?'red':'orange'}">${r.status}</span><h3>${r.entity}</h3><p>${r.detail}</p></div>`).join("")}</div>`;
  if(detailTab==="costos") return `<div class="table-wrap">${costRow("FOB",i.costs.fob)}${costRow("Flete",i.costs.flete)}${costRow("Seguro",i.costs.seguro)}${costRow("Base",i.costs.base)}${costRow("Tributos",i.costs.total)}${costRow("Total estimado",i.costs.final,true)}</div>`;
  if(detailTab==="historial") return `<div class="quick-card"><h2>Historial</h2><p>Aún no hay historial detallado para esta importación.</p></div>`;
  return `<div class="grid g2"><div class="quick-card">${info("Código",i.code)}${info("Producto",i.product)}${info("Partida",i.hs)}${info("Uso",i.use)}${info("País origen",i.origin)}</div><div class="quick-card"><h2>Riesgo</h2><span class="badge ${i.risk==='Bajo'?'green':i.risk==='Medio'?'orange':'red'}">${i.risk}</span><p style="margin-top:14px">Evaluación referencial según producto, documentos y restricciones.</p></div></div>`;
}
