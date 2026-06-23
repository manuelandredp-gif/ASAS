function herramientas() {
  appLayout("herramientas", `
    <section class="hero">
      <span class="tag">NS Herramientas (${APP_CONFIG.mode})</span>
      <h1>Herramientas de comercio exterior</h1>
      <p>Accede a herramientas rápidas para tu proceso de importación.</p>
    </section>
    <section class="section">
      <div class="tools-grid">
        <div class="sub-herramienta" data-action="goTool" data-args="buscador-hs">
          <span class="icon">🔍</span>
          <div><h3>Buscador de Código HS / Hash</h3><p style="font-size:12px;color:var(--muted)">Encuentra la partida arancelaria de tu producto.</p></div>
        </div>
        <div class="sub-herramienta" data-action="goTool" data-args="calculadora">
          <span class="icon">💰</span>
          <div><h3>Calculadora de Tributos</h3><p style="font-size:12px;color:var(--muted)">Calcula costos referenciales de importación.</p></div>
        </div>
        <div class="sub-herramienta" data-action="goTool" data-args="verificador">
          <span class="icon">🛡️</span>
          <div><h3>Verificador de Restricciones</h3><p style="font-size:12px;color:var(--muted)">Revisa qué entidades regulan tu producto.</p></div>
        </div>
      </div>
    </section>
  `);
}

function goTool(tool) {
  const tools = {
    "buscador-hs": renderBuscadorHs,
    "calculadora": renderCalculadora,
    "verificador": renderVerificador
  };
  if (tools[tool]) {
    tools[tool]();
  } else {
    console.error("Herramienta no encontrada: " + tool);
  }
}

function renderBuscadorHs() {
  const historial = JSON.parse(localStorage.getItem("importease_hs_history") || "[]");
  appLayout("herramientas", `
    <section class="hero">
      <span class="tag">Buscador de Código HS / Hash</span>
      <h1>Busca tu partida arancelaria</h1>
      <p>Encuentra el código HS de tu producto para clasificarlo correctamente.</p>
      <div class="field" style="margin-top:16px">
        <input id="hsSearch" placeholder="Ej: audífonos, laptop, uvas..." data-action="buscarCodigoHs">
      </div>
      <div id="hsChips" class="herramienta-chips">
        ${["Audífonos Bluetooth","Laptop","Uvas frescas","Dron","Cosméticos","Router WiFi"].map(p => 
          `<span class="badge blue" style="cursor:pointer" data-action="hsChipClick" data-args="${p}">${p}</span>`
        ).join("")}
      </div>
      <p class="badge blue" style="margin-top:10px">ⓘ Los resultados son referenciales. Verifica con un agente aduanero.</p>
    </section>
    <section id="hsResultados" class="section" style="display:none"></section>
    ${historial.length > 0 ? `
    <section class="section" style="margin-top:18px">
      <div class="mini-title">Historial de búsquedas</div>
      <div id="hsHistory">${historial.map(h => `
        <div class="doc" style="margin-bottom:8px;padding:14px">
          <div><b>${h.product}</b><p style="font-size:12px">${h.code}</p></div>
          <button class="btn ghost" style="padding:6px 12px;min-height:auto;font-size:11px" data-action="copyHsCode" data-args="${h.code}">Copiar</button>
        </div>
      `).join("")}</div>
    </section>` : ""}
    <div class="btns" style="margin-top:18px">
      <button class="btn ghost" data-action="herramientas">← Volver a herramientas</button>
    </div>
  `);
}

function buscarCodigoHs() {
  const q = document.getElementById("hsSearch")?.value || "";
  const resultados = document.getElementById("hsResultados");
  if (!resultados) return;
  
  if (!q.trim()) {
    resultados.style.display = "none";
    return;
  }
  
  const items = buscarCodigoHs(q);
  
  if (items.length === 0) {
    resultados.innerHTML = `<div class="quick-card" style="text-align:center;padding:30px"><h3>Sin resultados</h3><p>No encontramos coincidencias para "${q}".</p></div>`;
    resultados.style.display = "block";
    return;
  }
  
  resultados.innerHTML = `
    <div class="mini-title">Resultados (${items.length})</div>
    ${items.map(item => `
      <div class="herramienta-card" style="display:flex;justify-content:space-between;align-items:center">
        <div>
          <b>${item.product}</b>
          <p style="font-size:13px;color:var(--azul);font-weight:900;margin:6px 0">${item.code}</p>
          <span class="badge ${item.restriction === 'NINGUNA' ? 'green' : 'orange'}">${item.category}</span>
        </div>
        <div style="display:flex;gap:8px">
          <button class="btn ghost" style="padding:8px;min-height:auto;font-size:12px" data-action="copyHsCode" data-args="${item.code}">Copiar</button>
          <button class="btn secondary" style="padding:8px;min-height:auto;font-size:12px" data-action="useHsInWizard" data-args='${JSON.stringify(item)}'>Usar en wizard</button>
        </div>
      </div>
    `).join("")}
    <p class="badge blue" style="margin-top:12px">ⓘ Resultados referenciales del dataset DEV.</p>
  `;
  resultados.style.display = "block";
  
  guardarHistorialHs(q, items);
}

function hsChipClick(producto) {
  const input = document.getElementById("hsSearch");
  if (input) {
    input.value = producto;
    buscarCodigoHs();
  }
}

function copyHsCode(code) {
  copiarAlPortapapeles(code);
  const hsResultados = document.getElementById("hsResultados");
  if (hsResultados) {
    const hist = JSON.parse(localStorage.getItem("importease_hs_history") || "[]");
    if (!hist.find(h => h.code === code)) {
      const item = HS_DATASET.find(h => h.code === code);
      if (item) {
        hist.push({ product: item.product, code: item.code, date: new Date().toISOString() });
        localStorage.setItem("importease_hs_history", JSON.stringify(hist));
      }
    }
  }
}

function useHsInWizard(item) {
  if (typeof item === "string") item = JSON.parse(item);
  wizard.product = item.product;
  wizard.step = 1;
  wizard.docs = docs().map(d => ({...d, checked: d.required}));
  saveWizardState();
  toast("Producto '" + item.product + "' cargado en el wizard.");
  go("#nueva-importacion");
}

function guardarHistorialHs(query, results) {
  if (!results || results.length === 0) return;
  let hist = JSON.parse(localStorage.getItem("importease_hs_history") || "[]");
  results.forEach(r => {
    if (!hist.find(h => h.code === r.code)) {
      hist.push({ product: r.product, code: r.code, date: new Date().toISOString() });
    }
  });
  if (hist.length > 20) hist = hist.slice(-20);
  localStorage.setItem("importease_hs_history", JSON.stringify(hist));
}

function renderCalculadora() {
  appLayout("herramientas", `
    <section class="hero">
      <span class="tag">Calculadora de Tributos</span>
      <h1>Calcula tus costos referenciales</h1>
      <p>Ingresa los valores de tu importación para obtener una estimación.</p>
    </section>
    <section class="section">
      <div class="grid g2">
        <div>
          <div class="field"><label>Valor FOB (USD)</label><input id="calcFob" type="number" value="100" data-action="calcularTributos"></div>
          <div class="field"><label>Flete (USD)</label><input id="calcFlete" type="number" placeholder="20% del FOB" data-action="calcularTributos"></div>
          <div class="field"><label>Seguro (USD)</label><input id="calcSeguro" type="number" placeholder="5% del FOB" data-action="calcularTributos"></div>
          <div class="field"><label>Tasa Arancelaria (%)</label>
            <select id="calcTasa" data-action="calcularTributos">
              <option value="0">0% (Libros, algunos bienes)</option>
              <option value="4">4% (Medicamentos)</option>
              <option value="6" selected>6% (General)</option>
              <option value="11">11% (Textiles, calzado)</option>
            </select>
          </div>
          <div class="btns">
            <button class="btn primary" data-action="calcularTributos">Calcular</button>
            <button class="btn ghost" data-action="limpiarCalculadora">Limpiar</button>
          </div>
        </div>
        <div id="calcResultados">
          <div class="quick-card" style="text-align:center;padding:30px">
            <span style="font-size:48px">💰</span>
            <h3>Completa los campos</h3>
            <p>Ingresa FOB, flete y seguro para ver el cálculo.</p>
          </div>
        </div>
      </div>
      <div class="btns" style="margin-top:18px">
        <button class="btn secondary" data-action="verFormulaTributos">Ver fórmula 🧮</button>
        <button class="btn ghost" data-action="herramientas">← Volver a herramientas</button>
      </div>
    </section>
  `);
}

function calcularTributos() {
  const fob = Number(document.getElementById("calcFob")?.value || 0);
  const fleteInput = document.getElementById("calcFlete");
  const seguroInput = document.getElementById("calcSeguro");
  const tasa = Number(document.getElementById("calcTasa")?.value || 6);
  
  const flete = fleteInput?.value ? Number(fleteInput.value) : Math.max(20, fob * 0.2);
  const seguro = seguroInput?.value ? Number(seguroInput.value) : Math.max(5, fob * 0.05);
  
  const c = calcularTributosDEV(fob, flete, seguro, tasa);
  
  const resultados = document.getElementById("calcResultados");
  if (!resultados) return;
  
  resultados.innerHTML = `
    <div class="resultado-card">
      <div class="mini-title">Resultado del Cálculo</div>
      <div class="calc-row"><span>Valor FOB</span><b>$${c.fob.toFixed(2)}</b></div>
      <div class="calc-row"><span>Flete</span><b>$${c.flete.toFixed(2)}</b></div>
      <div class="calc-row"><span>Seguro</span><b>$${c.seguro.toFixed(2)}</b></div>
      <hr style="border:0;border-top:1px solid var(--linea);margin:8px 0">
      <div class="calc-row"><span>Base Imponible (CIF)</span><b>$${c.base.toFixed(2)}</b></div>
      <div class="calc-row"><span>Arancel (${c.tasa}%)</span><b>$${c.arancel.toFixed(2)}</b></div>
      <div class="calc-row"><span>IGV (18%)</span><b>$${c.igv.toFixed(2)}</b></div>
      <div class="calc-row"><span>IPM (2%)</span><b>$${c.ipm.toFixed(2)}</b></div>
      <div class="calc-row" style="background:#ecfdf5;border-radius:12px;padding:14px 10px;font-size:18px;border-bottom:0">
        <span style="font-weight:950">Total Tributos</span>
        <b style="color:var(--azul)">$${c.totalTributos.toFixed(2)}</b>
      </div>
      <div class="calc-row" style="font-size:20px;font-weight:950;border-bottom:0">
        <span>Total Estimado</span>
        <b style="color:var(--azul)">$${c.totalEstimado.toFixed(2)}</b>
      </div>
      <button class="btn secondary" style="width:100%;margin-top:16px" data-action="usarCalculoEnWizard" data-args='${JSON.stringify(c)}'>Enviar al wizard →</button>
    </div>
  `;
  
  guardarHistorialCalculo(c);
}

function limpiarCalculadora() {
  const fob = document.getElementById("calcFob");
  const flete = document.getElementById("calcFlete");
  const seguro = document.getElementById("calcSeguro");
  if (fob) fob.value = "";
  if (flete) flete.value = "";
  if (seguro) seguro.value = "";
  const resultados = document.getElementById("calcResultados");
  if (resultados) {
    resultados.innerHTML = `<div class="quick-card" style="text-align:center;padding:30px"><span style="font-size:48px">💰</span><h3>Completa los campos</h3><p>Ingresa FOB, flete y seguro para ver el cálculo.</p></div>`;
  }
}

function usarCalculoEnWizard(data) {
  if (typeof data === "string") data = JSON.parse(data);
  wizard.fob = data.fob;
  if (wizard.step < 5) wizard.step = 5;
  saveWizardState();
  toast("Datos de costos enviados al wizard.");
  go("#nueva-importacion");
}

function verFormulaTributos() {
  modal("Fórmulas de Cálculo", `
    <p><b>Base Imponible (CIF) =</b> FOB + Flete + Seguro</p>
    <p style="margin-top:8px"><b>Arancel =</b> Base Imponible × Tasa Arancelaria</p>
    <p style="margin-top:8px"><b>IGV =</b> (Base Imponible + Arancel) × 18%</p>
    <p style="margin-top:8px"><b>IPM =</b> Base Imponible × 2%</p>
    <p style="margin-top:8px"><b>Total Tributos =</b> Arancel + IGV + IPM</p>
    <p style="margin-top:12px;font-weight:bold;color:var(--azul)">Total Estimado = Base Imponible + Total Tributos</p>
  `);
}

function guardarHistorialCalculo(calculo) {
  let hist = JSON.parse(localStorage.getItem("importease_calc_history") || "[]");
  hist.push({ ...calculo, date: new Date().toISOString() });
  if (hist.length > 20) hist = hist.slice(-20);
  localStorage.setItem("importease_calc_history", JSON.stringify(hist));
}

function renderVerificador() {
  appLayout("herramientas", `
    <section class="hero">
      <span class="tag">Verificador de Restricciones</span>
      <h1>Revisa restricciones de tu producto</h1>
      <p>Identifica qué entidades regulan tu producto y qué necesitas para importarlo.</p>
    </section>
    <section class="section">
      <div class="grid g2">
        <div>
          <div class="field"><label>Producto</label><input id="verProducto" placeholder="Ej: Dron con cámara WiFi" data-action="verificarRestricciones"></div>
          <div class="field"><label>Categorías / Características</label>
            <div style="display:flex;gap:8px;flex-wrap:wrap;margin-top:8px">
              ${CATEGORIAS_HERRAMIENTAS.map(c => `
                <span class="badge blue" style="cursor:pointer" data-action="toggleCaracteristica" data-args="${c.id}" data-cat-id="${c.id}">${c.label}</span>
              `).join("")}
            </div>
            <div id="caracteristicasSeleccionadas" style="margin-top:10px;display:flex;gap:6px;flex-wrap:wrap"></div>
          </div>
          <button class="btn primary" data-action="verificarRestricciones">Verificar restricciones</button>
        </div>
        <div id="verResultados">
          <div class="quick-card" style="text-align:center;padding:30px">
            <span style="font-size:48px">🛡️</span>
            <h3>Selecciona un producto</h3>
            <p>Ingresa el producto y sus características para verificar.</p>
          </div>
        </div>
      </div>
      <div class="btns" style="margin-top:18px">
        <button class="btn ghost" data-action="herramientas">← Volver a herramientas</button>
      </div>
    </section>
  `);
  
  window._caracteristicasSeleccionadas = [];
}

function toggleCaracteristica(catId) {
  if (!window._caracteristicasSeleccionadas) window._caracteristicasSeleccionadas = [];
  
  const idx = window._caracteristicasSeleccionadas.indexOf(catId);
  if (idx >= 0) {
    window._caracteristicasSeleccionadas.splice(idx, 1);
  } else {
    window._caracteristicasSeleccionadas.push(catId);
  }
  
  const cont = document.getElementById("caracteristicasSeleccionadas");
  if (!cont) return;
  
  const cat = CATEGORIAS_HERRAMIENTAS.find(c => c.id === catId);
  if (!cat) return;
  
  cont.innerHTML = window._caracteristicasSeleccionadas.map(id => {
    const c = CATEGORIAS_HERRAMIENTAS.find(x => x.id === id);
    return c ? `<span class="badge green">${c.label} ✔</span>` : "";
  }).join("");
}

function verificarRestricciones() {
  const producto = document.getElementById("verProducto")?.value || "";
  const cats = window._caracteristicasSeleccionadas || [];
  
  const entidades = verificarRestriccionesProducto(producto, 
    cats.map(id => {
      const c = CATEGORIAS_HERRAMIENTAS.find(x => x.id === id);
      return c ? c.chars[0] : "";
    }).filter(Boolean)
  );
  
  const resultados = document.getElementById("verResultados");
  if (!resultados) return;
  
  const riesgos = cats.map(id => {
    const c = CATEGORIAS_HERRAMIENTAS.find(x => x.id === id);
    return c ? c.chars[0] : "";
  }).filter(Boolean);
  
  const riesgo = calcularRiesgoPorFactores(producto, riesgos, 0);
  
  resultados.innerHTML = `
    <div class="resultado-card">
      <div class="mini-title">Resultado de Verificación</div>
      ${entidades.length === 0 ? `
        <div style="text-align:center;padding:20px">
          <span style="font-size:48px">✅</span>
          <h3>Sin restricciones identificadas</h3>
          <p>No se encontraron entidades regulatorias para este producto.</p>
        </div>
      ` : entidades.map(e => `
        <div class="doc" style="margin-bottom:10px;padding:16px;cursor:pointer" data-action="openEntidadDetail" data-args="${e.entity}">
          <div>
            <b>${e.entity}</b>
            <p style="font-size:12px;color:var(--muted);margin:4px 0">${e.detail}</p>
          </div>
          <span class="badge ${e.status === 'No aplica' ? 'green' : e.status === 'Requiere' ? 'red' : 'orange'}">${e.status}</span>
        </div>
      `).join("")}
      <hr style="border:0;border-top:1px solid var(--linea);margin:12px 0">
      <div style="display:flex;justify-content:space-between;align-items:center">
        <div>
          <b>Nivel de riesgo estimado:</b>
          <span class="badge ${riesgo.color}" style="margin-left:8px">${riesgo.nivel}</span>
        </div>
        <button class="btn secondary" style="padding:8px 14px;min-height:auto;font-size:12px" data-action="usarRestriccionesEnWizard">Usar en wizard →</button>
      </div>
    </div>
  `;
  
  guardarHistorialVerificacion(producto, entidades);
}

function usarRestriccionesEnWizard() {
  toast("Restricciones consideradas en el wizard.");
  go("#nueva-importacion");
}

function guardarHistorialVerificacion(producto, entidades) {
  if (!producto) return;
  let hist = JSON.parse(localStorage.getItem("importease_verif_history") || "[]");
  hist.push({ producto, entidades: entidades.map(e => e.entity), date: new Date().toISOString() });
  if (hist.length > 20) hist = hist.slice(-20);
  localStorage.setItem("importease_verif_history", JSON.stringify(hist));
}
