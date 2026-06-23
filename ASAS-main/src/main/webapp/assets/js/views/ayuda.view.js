function ayuda(){
  appLayout("ayuda",`
    <section class="hero">
      <span class="tag">Módulo Ayuda</span>
      <h1>¿En qué podemos ayudarte?</h1>
      <p>Encuentra respuestas rápidas sin salir de ImportEase.</p>
    </section>
    
    <section class="grid g2">
      ${["Preguntas frecuentes","Chat en vivo","Guías paso a paso","Soporte por correo"].map((x,i)=>`
        <div class="help-card" style="cursor:pointer; display:flex; gap:15px; padding:18px; border:1px solid var(--linea); border-radius:18px; background:white; box-shadow:var(--sombra)" data-action="openHelpDetail" data-args="${x}">
          <span class="icon" style="margin:0">${["❓","💬","📖","✉️"][i]}</span>
          <div>
            <h3>${x}</h3>
            <p style="font-size:12px; color:var(--muted)">Haz clic para abrir ayuda de: ${x}.</p>
          </div>
        </div>
      `).join("")}
    </section>
    
    <section class="section" style="margin-top:22px">
      <div class="mini-title">Centro de ayuda</div>
      <h2>Busca primero, resuelve después</h2>
      <input id="faq" placeholder="Buscar ayuda..." data-action="searchAyuda">
      <div id="faqs" class="grid g3" style="margin-top:18px">${faqCards()}</div>
    </section>
  `);
}

const faqs=[
  ["¿Cómo iniciar una importación?","Ve al módulo Nueva Importación e ingresa el producto, la cantidad y su valor FOB."],
  ["¿Qué documentos necesito?","La factura comercial, packing list y documento de transporte son obligatorios siempre."],
  ["¿Qué es la partida arancelaria?","Es un código de 10 dígitos que clasifica tu mercancía para aplicar los impuestos correctos."],
  ["¿Dónde veo mi estado?","En el módulo Mis Importaciones verás tu listado de expedientes guardados."],
  ["¿Puedo descargar en PDF?","Sí, desde la vista Resultado final del asistente o desde el Detalle de cada expediente."],
  ["¿Qué es la VUCE?","Es la Ventanilla Única de Comercio Exterior para tramitar permisos ante ministerios como MTC o DIGEMID."]
];

function faqCards(list=faqs){
  return list.map(f=>`
    <div class="quick-card">
      <h3>${f[0]}</h3>
      <p>${f[1].substring(0, 50)}...</p>
      <button class="btn secondary" data-action="modal" data-args='["Pregunta: ${f[0]}","${f[1]}"]'>Ver respuesta</button>
    </div>
  `).join("");
}

function filterFaq(){
  const q=val("faq").toLowerCase();
  document.getElementById("faqs").innerHTML=faqCards(faqs.filter(f=>f.join(" ").toLowerCase().includes(q)));
}

function openHelpDetail(helpType) {
  if (helpType === "Preguntas frecuentes") {
    modal("Preguntas Frecuentes", `
      <p>Utiliza el buscador del centro de ayuda en la parte inferior para encontrar respuestas al instante sobre:</p>
      <ul style="margin-top:10px; padding-left:20px; line-height:1.6">
        <li>Requisitos de SUNAT y Aduanas</li>
        <li>Tributos, aranceles y percepciones</li>
        <li>Restricciones fitosanitarias y de MTC</li>
      </ul>
    `);
  } else if (helpType === "Chat en vivo") {
    modal("Soporte por Chat en Vivo (Simulado)", `
      <div style="text-align:center; padding:10px">
        <span style="font-size:48px">💬</span>
        <h3>Agente de Soporte ImportEase</h3>
        <p style="color:var(--verde); font-weight:bold">🔴 Operadores en Tacna / Lima disponibles</p>
        <div style="margin-top:15px; padding:10px; background:#eff6ff; border-radius:8px; text-align:left; font-size:13px">
          <b>ChatBot:</b> ¡Hola! ¿Tienes dudas sobre restricciones de DIGEMID o MTC? Escribe tu mensaje:
          <input type="text" id="chatMsgInput" placeholder="Escribe tu duda aquí..." style="margin-top:8px">
        </div>
        <button class="btn primary" style="margin-top:15px; width:100%" data-action="sendSimulatedChat">Iniciar conversación</button>
      </div>
    `);
  } else if (helpType === "Guías paso a paso") {
    modal("Guías Paso a Paso de Importación", `
      <p>Sigue estas guías para una importación sin contratiempos:</p>
      <ol style="margin-top:10px; padding-left:20px; line-height:1.8">
        <li><b>Fase 1:</b> Cotiza FOB y flete, y verifica restricciones fitosanitarias/sanitarias.</li>
        <li><b>Fase 2:</b> Reúne y revisa factura comercial, packing list y el código HS.</li>
        <li><b>Fase 3:</b> Contrata el transporte, declara ante SUNAT aduanas y paga los tributos liquidados.</li>
      </ol>
    `);
  } else if (helpType === "Soporte por correo") {
    modal("Soporte por Correo Electrónico", `
      <h3>Envíanos una consulta formal</h3>
      <p style="font-size:12px; margin-bottom:15px">Nuestro equipo de analistas de aduanas te responderá en menos de 12 horas hábiles.</p>
      <div class="field">
        <label>Asunto de consulta</label>
        <input type="text" id="supSubject" placeholder="Ej: Homologación de celular MTC">
      </div>
      <div class="field">
        <label>Mensaje detallado</label>
        <textarea id="supMsg" style="width:100%; height:80px; border:1px solid #cfd9e8; border-radius:15px; padding:10px; outline:none; font-weight:700" placeholder="Escribe tu consulta aquí..."></textarea>
      </div>
      <button class="btn primary" style="width:100%" data-action="sendSupportEmail">Enviar ticket de soporte ✉️</button>
    `);
  }
}

function sendSimulatedChat() {
  const msg = val("chatMsgInput");
  if (!msg) {
    toast("Escribe un mensaje para el chat.");
    return;
  }
  closeModal();
  toast("Chat iniciado. Un especialista te contactará a la brevedad.");
}

function sendSupportEmail() {
  const subject = val("supSubject");
  const msg = val("supMsg");
  
  if (!subject || !msg) {
    toast("Completa todos los campos del formulario.");
    return;
  }
  
  closeModal();
  toast("Consulta enviada. Ticket #IE-" + Math.floor(10000 + Math.random()*90000) + " creado.");
}
