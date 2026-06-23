function nueva(){
  appLayout("nueva", `
    <section class="hero">
      <span class="tag">Módulo Nueva Importación</span>
      <h1>Asistente de primera importación</h1>
      <p>Completa estos 8 pasos para crear tu expediente preliminar.</p>
      ${stepper()}
    </section>
    <section class="section wizard">${wizardView()}</section>
  `);
}

function stepper(){
  return `<div class="stepper">${steps.map((s,i)=>`<div class="step ${wizard.step===i+1?'active':wizard.step>i+1?'done':''}"><div class="circle">${i+1}</div><span>${s}</span></div>`).join("")}</div>`;
}

function wizardView(){
  const s=wizard.step;
  if(s===1) return `
    <div class="mini-title">Paso 1 de 8 · Información del producto</div>
    <div style="display:flex; justify-content:space-between; align-items:center;">
      <h1>¿Qué vas a importar?</h1>
      <span id="guardadoBadge" class="badge green" style="display:none; transition: opacity 0.3s">✔ Guardado automático</span>
    </div>
    <p>Cuéntanos los detalles de tu producto.</p>
    <div class="grid g2">
      <div>
        <div class="field"><label>Producto</label><input id="wp" value="${wizard.product}" data-action="saveStepProducto"></div>
        <div class="grid g2">
          <div class="field"><label>Cantidad</label><input id="wq" type="number" value="${wizard.qty}" data-action="saveStepProducto"></div>
          <div class="field"><label>Valor FOB (USD)</label><input id="wf" type="number" value="${wizard.fob}" data-action="saveStepProducto"></div>
        </div>
        <div style="margin-top:12px">
          <span style="font-size:12px; font-weight:800; color:var(--muted); display:block; margin-bottom:8px">Sugerencias rápidas:</span>
          <div class="chips" style="display:flex; gap:8px; flex-wrap:wrap">
            ${["Audífonos Bluetooth", "Laptop", "Uvas frescas", "Dron", "Ropa", "Cosméticos"].map(chip => `
              <span class="badge blue" style="cursor:pointer" data-action="selectProductChip" data-args="${chip}">${chip}</span>
            `).join("")}
          </div>
        </div>
      </div>
      <div class="quick-card"><span class="icon">🖼️</span><h3>Imagen del producto</h3><button class="btn secondary" data-action="toast" data-args="Imagen del producto simulada exitosamente.">Subir imagen</button></div>
    </div>
    <p class="badge blue" style="margin-top:15px">ⓘ El FOB no incluye flete ni seguro.</p>
    ${buttons(false,"saveStep1()")}`;

  if(s===2) return `
    <div class="mini-title">Paso 2 de 8 · Uso del producto</div>
    <h1>¿El producto será para uso personal o comercial?</h1>
    <p>El uso influye en las regulaciones y costos aplicados en aduanas.</p>
    <div class="grid g2">
      ${option("Personal","👤","Para consumo propio sin fines de lucro. Límite de 3 importaciones anuales o USD 2000.")}
      ${option("Comercial","🏢","Para venta o actividad económica. Requiere RUC activo y no tiene límites de monto.")}
    </div>
    ${buttons(true,"next()")}`;

  if(s===3){
    const rs=restrictions(wizard.product);
    const totalRequiere = rs.filter(x => x.status === 'Requiere').length;
    const totalRevisar = rs.filter(x => x.status === 'Revisar').length;
    const totalNoAplica = rs.filter(x => x.status === 'No aplica').length;
    
    return `
      <div class="mini-title">Paso 3 de 8 · Permisos y restricciones</div>
      <h1>Revisamos si tu producto necesita permisos o tiene restricciones</h1>
      <p>Verificamos en entidades competentes y mostramos un semáforo simple.</p>
      
      <div style="display:flex; gap:10px; margin-bottom:15px; font-weight:800; font-size:13px">
        <span class="badge green">${totalNoAplica} No aplica</span>
        <span class="badge orange">${totalRevisar} Revisar</span>
        <span class="badge red">${totalRequiere} Requiere</span>
      </div>

      <div class="table-wrap">
        ${rs.map(r=>`
          <div class="entity" style="cursor:pointer; display:flex; justify-content:space-between; align-items:center; padding:12px; border-bottom:1px solid var(--linea)" data-action="openEntidadDetail" data-args="${r.entity}">
            <div>
              <b>${r.entity}</b>
              <p style="margin:4px 0 0; font-size:12px">${r.detail}</p>
            </div>
            <div style="display:flex; align-items:center; gap:8px">
              <span class="badge ${r.status==='No aplica'?'green':r.status==='Requiere'?'red':'orange'}">${r.status}</span>
              <span style="color:var(--muted)">Ver detalle →</span>
            </div>
          </div>
        `).join("")}
      </div>
      <p class="badge blue" style="margin-top:16px">👉 Haz clic en cada entidad para más detalles.</p>
      ${buttons(true,"nextStep3()")}`;
  }

  if(s===4) return `
    <div class="mini-title">Paso 4 de 8 · Documentos necesarios</div>
    <h1>Estos son los documentos que necesitarás</h1>
    <p>Este paso es informativo. Puedes continuar aunque no marques todo.</p>
    <div class="grid g2" style="grid-template-columns:1.4fr .6fr">
      <div class="grid">
        ${wizard.docs.map((d,i)=>`
          <div class="doc" style="display:flex; justify-content:space-between; align-items:center; padding:12px; border:1px solid var(--linea); border-radius:12px; background:white; margin-bottom:8px">
            <div>
              <b>${d.name}</b>
              <p style="margin:4px 0 0; font-size:12px; color:var(--muted)">${d.desc}</p>
              <button class="btn ghost" style="padding:4px 8px; margin-top:8px; min-height:auto; font-size:11px" data-action="openDocumentDetail" data-args="${d.name}">Ver explicación</button>
            </div>
            <button class="check ${d.checked?'on':''}" style="width:36px; height:36px; border-radius:50%; border:2px solid var(--linea); background:${d.checked?'var(--azul)':'white'}; color:${d.checked?'white':'var(--muted)'}; font-weight:bold" data-action="toggleDoc" data-args="${i}">${d.checked?'✔':''}</button>
          </div>
        `).join("")}
      </div>
      <div class="quick-card" style="text-align:center">
        <h2>${docProgress()}%</h2>
        <p>Progreso del checklist</p>
        <div class="progress" style="margin-bottom:10px"><i style="width:${docProgress()}%"></i></div>
        <p style="font-size:11px; color:var(--muted)">ⓘ No necesitas subir todavía, solo preparar.</p>
      </div>
    </div>
    ${buttons(true,"next()")}`;

  if(s===5){
    const c=costs(wizard.fob);
    return `
      <div class="mini-title">Paso 5 de 8 · Costos aproximados</div>
      <h1>Estos son los costos aproximados</h1>
      <div class="grid g2">
        <div class="table-wrap" style="padding:15px">
          ${costRow("Valor FOB",c.fob)}
          ${costRow("Flete internacional",c.flete)}
          ${costRow("Seguro internacional",c.seguro)}
          <hr style="border:0; border-top:1px solid var(--linea); margin:8px 0">
          ${costRow("Base imponible (CIF)",c.base)}
          ${costRow("Arancel 6%",c.adv)}
          ${costRow("IGV 18%",c.igv)}
          ${costRow("IPM 2%",c.ipm)}
          <hr style="border:0; border-top:1px solid var(--linea); margin:8px 0">
          ${costRow("Total tributos",c.total,true)}
        </div>
        <div class="quick-card" style="background:#fff7e8">
          <h2>Importante</h2>
          <p>Los costos son referenciales. El monto final puede variar según aduana y transporte.</p>
          <button class="btn secondary" data-action="verFormulaCostos" style="margin-top:10px; width:100%">Ver fórmula de cálculo 🧮</button>
          <div style="font-size:76px;text-align:center;margin-top:10px">🐷</div>
        </div>
      </div>
      ${buttons(true,"next()")}`;
  }

  if(s===6){
    const r=risk(wizard.product);
    return `
      <div class="mini-title">Paso 6 de 8 · Nivel de riesgo</div>
      <h1>Nivel de riesgo de tu importación</h1>
      <div class="grid g2">
        <div class="quick-card" style="text-align:center">
          <div style="font-size:110px">${r==='Bajo'?'🟢':r==='Medio'?'🟠':'🔴'}</div>
          <h1>Riesgo ${r}</h1>
          <p>Riesgo estimado referencial según regulaciones.</p>
        </div>
        <div class="quick-card">
          <h2>Factores evaluados</h2>
          ${["Tipo de producto","Entidades involucradas","Restricciones","Documentos","Valor declarado"].map(x=>`<div class="doc" style="box-shadow:none;margin-bottom:8px;padding:8px"><b>✓ ${x}</b></div>`).join("")}
          <div style="margin-top:15px; padding:10px; background:#eff6ff; border-radius:8px; font-size:12px; font-weight:700">
            Recomendación: ${r==='Alto'?'Revisa homologación y permisos obligatorios antes de comprar.':'Todo parece en orden, sigue el checklist.'}
          </div>
        </div>
      </div>
      ${buttons(true,"next()")}`;
  }

  if(s===7) return `
    <div class="mini-title">Paso 7 de 8 · Cronograma estimado</div>
    <h1>Así es el proceso de importación</h1>
    <p class="badge blue" style="margin-bottom:20px">Tiempo estimado total: 25 días hábiles</p>
    <div class="timeline" style="display:flex; justify-content:space-between; gap:10px">
      ${["Proveedor","Transporte","Arribo a Perú","Aduanas","Entrega Final"].map((x,i)=>`
        <div class="time" style="flex:1; background:white; border:1px solid var(--linea); border-radius:12px; padding:15px; text-align:center; box-shadow:var(--sombra)">
          <span class="icon" style="margin:0 auto 10px">${["⚑","🚚","⚓","▣","⌂"][i]}</span>
          <h3>${x}</h3>
          <p style="font-size:14px; font-weight:bold; color:var(--azul)">${[5,8,2,7,3][i]} días</p>
        </div>
      `).join("")}
    </div>
    ${buttons(true,"next()")}`;

  const c=costs(wizard.fob), r=risk(wizard.product);
  return `
    <div class="mini-title">Paso 8 de 8 · Resultado final</div>
    <h1>¡Tu expediente preliminar está listo!</h1>
    <div class="grid g2">
      <div class="quick-card">
        ${info("Producto",wizard.product)}
        ${info("Partida arancelaria",hs(wizard.product))}
        ${info("Uso",wizard.use)}
        ${info("Tributos estimados",money(c.total))}
        ${info("Riesgo",r)}
      </div>
      <div class="quick-card">
        <h2>Incluye</h2>
        ${["Análisis arancelario","Requisitos y permisos","Checklist documental","Costos aproximados","Cronograma"].map(x=>`<div class="doc" style="box-shadow:none;margin-bottom:8px;padding:4px"><b>✓ ${x}</b></div>`).join("")}
      </div>
    </div>
    <div class="btns" style="justify-content:flex-end; margin-top:20px">
      <button class="btn ghost" data-action="prev">Anterior</button>
      <button class="btn secondary" data-action="downloadCurrent">Descargar expediente</button>
      <button class="btn primary" data-action="saveImport">Guardar y ver mis importaciones</button>
    </div>`;
}

function buttons(back,action){
  return `<div class="btns" style="justify-content:flex-end">${back?`<button class="btn ghost" data-action="prev">Anterior</button>`:""}<button class="btn primary" data-action="${action.replace('()','')}">Continuar →</button></div>`;
}

function option(name,ico,desc){
  return `<div class="option ${wizard.use===name?'active':''}" data-action="setWizardUse" data-args="${name}" style="cursor:pointer; display:flex; gap:15px; padding:18px; border:1px solid var(--linea); border-radius:18px; background:${wizard.use===name?'var(--azul3)':'white'}">
    <span class="icon" style="margin:0">${ico}</span>
    <div>
      <h3>Uso ${name}</h3>
      <p style="font-size:13px; color:var(--muted)">${desc}</p>
    </div>
  </div>`;
}

function saveStepProducto() {
  const p = val("wp");
  const q = Number(val("wq"));
  const f = Number(val("wf"));
  
  if (p) wizard.product = p;
  if (!isNaN(q) && q > 0) wizard.qty = q;
  if (!isNaN(f) && f > 0) wizard.fob = f;
  
  saveWizardState();
  
  const b = document.getElementById("guardadoBadge");
  if (b) {
    b.style.display = "inline-flex";
    setTimeout(() => {
      if (b) b.style.display = "none";
    }, 1000);
  }
}

function selectProductChip(name) {
  const wp = document.getElementById("wp");
  if (wp) wp.value = name;
  wizard.product = name;
  
  // Recalcular docs de acuerdo al producto
  wizard.docs = docs().map(d=>({...d, checked:d.required}));
  
  saveStepProducto();
}

function saveWizardState() {
  localStorage.setItem("importease_wizard_state", JSON.stringify(wizard));
}

function saveStep1(){
  wizard.product=val("wp");
  wizard.qty=Number(val("wq"));
  wizard.fob=Number(val("wf"));
  
  const valResult = Validators.validarPasoWizard(1, wizard);
  if(!valResult.valid) {
    toast(valResult.message);
    return;
  }
  
  saveWizardState();
  next();
}

function next(){
  wizard.step=Math.min(8,wizard.step+1);
  saveWizardState();
  nueva();
}

function prev(){
  wizard.step=Math.max(1,wizard.step-1);
  saveWizardState();
  nueva();
}

function toggleDoc(i){
  wizard.docs[i].checked=!wizard.docs[i].checked;
  saveWizardState();
  nueva();
}

function docProgress(){
  if (!wizard.docs) return 0;
  return Math.round((wizard.docs.filter(x=>x.checked).length/wizard.docs.length)*100);
}

function costRow(a,b,last=false){
  return `<div class="cost-row" style="display:flex; justify-content:space-between; padding:8px 0; font-weight:${last?'bold':'normal'}; color:${last?'var(--azul)':'inherit'}"><span>${a}</span><b>${money(b)}</b></div>`;
}

function saveImport(){
  const imp=makeImport(
    wizard.product,
    wizard.fob,
    "OP-"+String(Math.floor(Math.random()*90000)+10000),
    "Borrador",
    12,
    "Continuar proceso",
    risk(wizard.product),
    new Date().toLocaleDateString("es-PE")
  );
  
  // Guardamos la configuración de documentos en la importación real
  imp.docs = JSON.parse(JSON.stringify(wizard.docs));
  imp.use = wizard.use;
  
  data.imports.unshift(imp);
  data.activity.unshift("Expediente "+imp.code+" creado");
  save();
  toast("Expediente guardado");
  
  // Reset wizard
  wizard = {step:1, product:"Audífonos Bluetooth", qty:10, fob:100, use:"Personal", docs:docs().map(d=>({...d, checked:d.required}))};
  saveWizardState();
  
  go("#mis-importaciones");
}

function nextStep3() {
  const rs = restrictions(wizard.product);
  if (rs.some(r => r.status === 'Revisar' || r.status === 'Requiere')) {
    confirmBox("Atención con permisos", "Hay entidades que podrían requerir revisión fitosanitaria o de telecomunicaciones. ¿Confirmar y continuar?", () => next());
  } else {
    next();
  }
}

function openEntidadDetail(entidad) {
  let q="Qué evalúa", c="Cuándo aplica", r="Recomendación";
  const info = {
    DIGEMID: `<p><b>${q}:</b> medicamentos, dispositivos médicos, cosméticos, productos sanitarios e insumos relacionados.</p><p style="margin-top:8px"><b>${c}:</b> cuando el producto pertenece al rubro salud o requiere registro sanitario.</p><p style="margin-top:8px"><b>${r}:</b> si el producto es médico, cosmético o sanitario, revisa la clasificación antes de continuar.</p>`,
    DIGESA: `<p><b>${q}:</b> alimentos, bebidas, productos de consumo humano, higiene, productos sanitarios y relacionados con salud ambiental.</p><p style="margin-top:8px"><b>${c}:</b> cuando el producto puede requerir autorización sanitaria.</p><p style="margin-top:8px"><b>${r}:</b> validar si el producto es alimento, bebida, envase, cosmético o producto sanitario.</p>`,
    MTC: `<p><b>${q}:</b> equipos de telecomunicaciones, radiofrecuencia, WiFi, Bluetooth, drones, GPS, routers y dispositivos inalámbricos.</p><p style="margin-top:8px"><b>${c}:</b> cuando el producto usa conectividad inalámbrica o radioeléctrica.</p><p style="margin-top:8px"><b>${r}:</b> revisar homologación o autorización antes de importar.</p>`,
    SENASA: `<p><b>${q}:</b> animales, vegetales, semillas, frutas, alimentos agropecuarios y productos de origen animal o vegetal.</p><p style="margin-top:8px"><b>${c}:</b> cuando la mercancía puede tener control sanitario agrario.</p><p style="margin-top:8px"><b>${r}:</b> revisar certificado fitosanitario o zoosanitario.</p>`,
    INDECOPI: `<p><b>${q}:</b> etiquetado, defensa del consumidor, propiedad intelectual, marcas, seguridad y normas técnicas.</p><p style="margin-top:8px"><b>${c}:</b> cuando el producto requiere etiquetado, advertencias, cumplimiento técnico o revisión de marca.</p><p style="margin-top:8px"><b>${r}:</b> verificar que el producto no infrinja marcas ni normas de etiquetado.</p>`
  };
  const rs = restrictions(wizard.product);
  const statusInfo = rs.find(x => x.entity === entidad);
  const text = `
    ${info[entidad] || "<p>Información no disponible.</p>"}
    <div style="margin-top:15px; padding:12px; background:#f4f8ff; border-radius:8px; border:1px solid var(--linea)">
      <b>Estado actual:</b> ${statusInfo ? statusInfo.status : 'No aplica'} <br>
      <b>Motivo:</b> ${statusInfo ? statusInfo.detail : 'No se encontraron restricciones.'}
    </div>
  `;
  modal("Entidad: " + entidad, text);
}

function openDocumentDetail(name) {
  const docs = {
    "Factura Comercial": `<p><b>Qué es:</b> Documento emitido por el proveedor donde se detalla qué producto compras, cantidad, precio, moneda, vendedor y comprador.</p><p style="margin-top:8px"><b>Para qué sirve:</b> Sirve para declarar el valor de la mercancía ante aduanas y calcular tributos.</p><p style="margin-top:8px"><b>Quién la emite:</b> El proveedor o vendedor extranjero.</p><p style="margin-top:8px"><b>Cuándo es obligatoria:</b> Siempre es obligatoria en una importación.</p><p style="margin-top:8px"><b>Ejemplo:</b> Factura por 10 audífonos Bluetooth valorizados en USD 100.</p>`,
    "Packing List": `<p><b>Qué es:</b> Lista de empaque que describe cómo viene embalada la mercancía, cantidad de bultos, peso, dimensiones y contenido.</p><p style="margin-top:8px"><b>Para qué sirve:</b> Ayuda a verificar físicamente la carga y compararla con la factura.</p><p style="margin-top:8px"><b>Quién lo emite:</b> El proveedor o exportador.</p><p style="margin-top:8px"><b>Cuándo es obligatorio:</b> Usualmente obligatorio o altamente recomendado en carga comercial.</p><p style="margin-top:8px"><b>Ejemplo:</b> Caja 1: 10 unidades, peso 3 kg, dimensiones 40x30x20 cm.</p>`,
    "Bill of Lading o Guía Aérea": `<p><b>Qué es:</b> Documento de transporte que acredita el traslado internacional de la mercancía.</p><p style="margin-top:8px"><b>Para qué sirve:</b> Sirve para identificar la carga, el transportista, origen, destino y consignatario.</p><p style="margin-top:8px"><b>Quién lo emite:</b> La naviera, aerolínea, courier o agente de carga.</p><p style="margin-top:8px"><b>Cuándo es obligatorio:</b> Es obligatorio cuando hay transporte internacional.</p><p style="margin-top:8px"><b>Ejemplo:</b> BL marítimo para carga por barco o AWB para carga aérea.</p>`,
    "Certificado de Origen": `<p><b>Qué es:</b> Documento que indica el país donde fue fabricado o producido el producto.</p><p style="margin-top:8px"><b>Para qué sirve:</b> Puede ayudar a aplicar beneficios arancelarios o tratados comerciales.</p><p style="margin-top:8px"><b>Quién lo emite:</b> Entidad autorizada del país de origen.</p><p style="margin-top:8px"><b>Cuándo es obligatorio:</b> Solo si se busca aplicar preferencia arancelaria o cuando la normativa lo exige.</p><p style="margin-top:8px"><b>Ejemplo:</b> Certificado que indica que el producto fue fabricado en China.</p>`,
    "Otros permisos o certificados": `<p><b>Qué es:</b> Documentos adicionales requeridos por entidades como DIGEMID, DIGESA, SENASA, MTC o INDECOPI.</p><p style="margin-top:8px"><b>Para qué sirve:</b> Sirven para autorizar o validar productos restringidos o regulados.</p><p style="margin-top:8px"><b>Quién los emite:</b> La entidad competente según el tipo de producto.</p><p style="margin-top:8px"><b>Cuándo es obligatorio:</b> Cuando el producto pertenece a una categoría controlada.</p><p style="margin-top:8px"><b>Ejemplo:</b> Permiso MTC para equipo con radiofrecuencia o certificado SENASA para producto vegetal.</p>`
  };
  modal("Documento: " + name, docs[name] || "<p>Información no disponible.</p>");
}

function verFormulaCostos() {
  const text = `
    <p><b>Base Imponible (CIF):</b> FOB + Flete + Seguro</p>
    <p style="margin-top:8px"><b>Flete estimado:</b> 20% del FOB (mínimo USD 20.00)</p>
    <p style="margin-top:8px"><b>Seguro estimado:</b> 5% del FOB (mínimo USD 5.00)</p>
    <p style="margin-top:8px"><b>Arancel Ad Valorem:</b> 6% de la Base Imponible</p>
    <p style="margin-top:8px"><b>IGV (Impuesto General a las Ventas):</b> 18% sobre (Base Imponible + Arancel)</p>
    <p style="margin-top:8px"><b>IPM (Impuesto de Promoción Municipal):</b> 2% sobre la Base Imponible</p>
    <p style="margin-top:12px; font-weight:bold; color:var(--azul)">Total Tributos = Arancel + IGV + IPM</p>
  `;
  modal("Fórmulas de Cálculo de Costos", text);
}
