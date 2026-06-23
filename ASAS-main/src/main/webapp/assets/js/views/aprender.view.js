function aprender(){
  if (!data.viewedTopics) data.viewedTopics = [];
  appLayout("aprender",`
    <section class="hero">
      <span class="tag">Módulo Aprender</span>
      <h1>Aprende sobre importaciones</h1>
      <p>Conceptos simples para principiantes.</p>
      <input id="learn" placeholder="Buscar tema..." data-action="searchAprender">
    </section>
    
    <section class="section">
      <div class="mini-title">Cursos de Importación</div>
      <div class="grid g4">
        ${["¿Qué es importar?","Tributos","Documentos","Proceso"].map((x,i)=>`
          <div class="quick-card" style="cursor:pointer" data-action="openCourseDetail" data-args="${x}">
            <span class="icon">${["🚢","💰","📄","🌐"][i]}</span>
            <h3>${x}</h3>
            <p>Nivel principiante · <b>Ver curso →</b></p>
          </div>
        `).join("")}
      </div>
    </section>
    
    <section class="section">
      <div class="mini-title">Conceptos básicos</div>
      <h2>Explicaciones rápidas</h2>
      <div id="topics" class="grid g4">${topicCards()}</div>
    </section>
  `);
}

const topics=[
  ["FOB","Valor FOB (Free on Board) es el precio de la mercancía puesta a bordo del transporte en origen."],
  ["CIF","Valor CIF (Cost, Insurance & Freight) incluye el costo del producto, el flete y el seguro internacional."],
  ["HS","El Código de Sistema Armonizado (HS Code) es una clasificación numérica internacional para mercancías."],
  ["DAM","La Declaración Aduanera de Mercancías (DAM) es el documento oficial para declarar mercancías en aduana."],
  ["VUCE","La Ventanilla Única de Comercio Exterior es una plataforma para gestionar permisos de mercancías restringidas."],
  ["IGV","El Impuesto General a las Ventas (18%) se aplica a la importación sobre la suma del valor CIF y aranceles."],
  ["Ad Valorem","El arancel Ad Valorem es un impuesto porcentual que se aplica sobre el valor CIF de las mercancías."],
  ["Packing List","La Lista de Empaque es un documento que describe el embalaje, contenido, peso y dimensiones del envío."]
];

function topicCards(list=topics){
  const viewed = data.viewedTopics || [];
  return list.map(t=> {
    const isViewed = viewed.includes(t[0]);
    return `
      <div class="quick-card" style="position:relative">
        ${isViewed ? `<span class="badge green" style="position:absolute; top:10px; right:10px; font-size:10px; padding:3px 6px">Visto</span>` : ''}
        <span class="icon">${t[0][0]}</span>
        <h3>${t[0]}</h3>
        <p>${t[1].substring(0, 45)}...</p>
        <div style="display:flex; gap:6px; margin-top:10px">
          <button class="btn secondary" style="flex:1; padding:6px 10px; min-height:auto; font-size:12px" data-action="modal" data-args='["Concepto: ${t[0]}","${t[1]}"]'>Explicación</button>
          ${!isViewed ? `<button class="btn ghost" style="flex:1; padding:6px 10px; min-height:auto; font-size:12px" data-action="markTopicViewed" data-args="${t[0]}">Check</button>` : ''}
        </div>
      </div>
    `;
  }).join("");
}

function filterTopics(){
  const q=val("learn").toLowerCase();
  document.getElementById("topics").innerHTML=topicCards(topics.filter(t=>t.join(" ").toLowerCase().includes(q)));
}

function markTopicViewed(topicName) {
  if (!data.viewedTopics) data.viewedTopics = [];
  if (!data.viewedTopics.includes(topicName)) {
    data.viewedTopics.push(topicName);
    data.activity.unshift("Tema " + topicName + " visto");
    save();
    toast(`Concepto ${topicName} marcado como visto ✔`);
    aprender();
  }
}

function openCourseDetail(courseName) {
  const courseDetails = {
    "¿Qué es importar?": `
      <h3>Curso: Introducción al Comercio Exterior</h3>
      <p>Aprende las bases de la importación a Perú de manera segura y legal.</p>
      <ul style="margin-top:10px; padding-left:20px; line-height:1.6">
        <li>Concepto de territorio aduanero y regímenes comerciales.</li>
        <li>Diferencias entre importación simplificada (hasta USD 2000) e importación general.</li>
        <li>Primeros pasos para contactar proveedores en plataformas como Alibaba.</li>
      </ul>
      <p style="margin-top:10px; font-weight:bold; color:var(--azul)">✔ Completar este curso te dará una base sólida.</p>
    `,
    "Tributos": `
      <h3>Curso: Impuestos y Liquidación Aduanera</h3>
      <p>Aprende a calcular los aranceles e impuestos referenciales de tus envíos.</p>
      <ul style="margin-top:10px; padding-left:20px; line-height:1.6">
        <li>Cálculo del Ad Valorem (0%, 4%, 6% o 11% según partida).</li>
        <li>Aplicación de IGV (16%) e IPM (2%) sobre la base imponible.</li>
        <li>Percepción del IGV para importadores nuevos (10%) y frecuentes (3.5%).</li>
      </ul>
      <p style="margin-top:10px; font-weight:bold; color:var(--azul)">✔ Evita multas y sobrecostos conociendo tus impuestos.</p>
    `,
    "Documentos": `
      <h3>Curso: Documentación Obligatoria</h3>
      <p>Conoce los papeles esenciales que exige SUNAT para liberar tu carga.</p>
      <ul style="margin-top:10px; padding-left:20px; line-height:1.6">
        <li>Estructura correcta de una Factura Comercial (Commercial Invoice).</li>
        <li>Cómo redactar un Packing List detallado sin errores de peso.</li>
        <li>Documentos de transporte internacional: Bill of Lading (marítimo) y Air Waybill (aéreo).</li>
      </ul>
      <p style="margin-top:10px; font-weight:bold; color:var(--azul)">✔ Un checklist documental limpio garantiza un despacho rápido.</p>
    `,
    "Proceso": `
      <h3>Curso: Flujo del Despacho Aduanero</h3>
      <p>Paso a paso de la logística internacional y los canales de control.</p>
      <ul style="margin-top:10px; padding-left:20px; line-height:1.6">
        <li>Tránsito de la mercancía y arribo al puerto/aeropuerto peruano.</li>
        <li>Canales de control de SUNAT: Verde (libre), Naranja (documentario) y Rojo (físico).</li>
        <li>Retiro de carga del almacén temporal y entrega en tu local.</li>
      </ul>
      <p style="margin-top:10px; font-weight:bold; color:var(--azul)">✔ Domina los tiempos del flujo logístico de extremo a extremo.</p>
    `
  };
  modal("Curso de ImportEase", courseDetails[courseName] || "<p>Detalles del curso no disponibles.</p>");
}
