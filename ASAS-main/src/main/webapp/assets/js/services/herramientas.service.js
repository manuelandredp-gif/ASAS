function buscarCodigoHs(query) {
  if (!query || query.trim() === "") return [];
  const q = query.toLowerCase().trim();
  return HS_DATASET.filter(item =>
    item.product.toLowerCase().includes(q) ||
    item.code.includes(q) ||
    item.category.toLowerCase().includes(q)
  );
}

function getHsInfo(productName) {
  if (!productName) return null;
  const q = productName.toLowerCase();
  return HS_DATASET.find(item => item.product.toLowerCase() === q) ||
         HS_DATASET.find(item => q.includes(item.product.toLowerCase().split(" ")[0]));
}

function verificarRestriccionesProducto(producto, caracteristicas) {
  const rs = restrictions(producto || "");
  const cats = caracteristicas || [];
  
  const entidadesIdentificadas = [];
  
  cats.forEach(cat => {
    if (cat === "WiFi/Bluetooth" || cat === "dron" || cat === "radio") {
      if (!entidadesIdentificadas.find(e => e.entity === "MTC")) {
        entidadesIdentificadas.push({
          entity: "MTC",
          status: "Revisar",
          detail: "Producto con conectividad inalámbrica. Requiere revisión de homologación.",
          ...ENTIDADES_RESTRICCION.MTC
        });
      }
    }
    if (cat === "alimento" || cat === "consumo humano") {
      if (!entidadesIdentificadas.find(e => e.entity === "DIGESA")) {
        entidadesIdentificadas.push({
          entity: "DIGESA",
          status: "Revisar",
          detail: "Producto de consumo humano. Requiere autorización sanitaria.",
          ...ENTIDADES_RESTRICCION.DIGESA
        });
      }
    }
    if (cat === "cosmético" || cat === "medicamento") {
      if (!entidadesIdentificadas.find(e => e.entity === "DIGEMID")) {
        entidadesIdentificadas.push({
          entity: "DIGEMID",
          status: "Revisar",
          detail: "Producto sanitario o cosmético. Requiere registro sanitario.",
          ...ENTIDADES_RESTRICCION.DIGEMID
        });
      }
    }
    if (cat === "vegetal" || cat === "origen vegetal" || cat === "origen animal") {
      if (!entidadesIdentificadas.find(e => e.entity === "SENASA")) {
        entidadesIdentificadas.push({
          entity: "SENASA",
          status: "Requiere",
          detail: "Producto de origen vegetal o animal. Requiere certificado fitosanitario o zoosanitario.",
          ...ENTIDADES_RESTRICCION.SENASA
        });
      }
    }
    if (cat === "etiquetado") {
      if (!entidadesIdentificadas.find(e => e.entity === "INDECOPI")) {
        entidadesIdentificadas.push({
          entity: "INDECOPI",
          status: "Revisar",
          detail: "Requiere revisión de etiquetado y normas técnicas.",
          ...ENTIDADES_RESTRICCION.INDECOPI
        });
      }
    }
  });
  
  rs.forEach(r => {
    if (!entidadesIdentificadas.find(e => e.entity === r.entity)) {
      entidadesIdentificadas.push({
        entity: r.entity,
        status: r.status,
        detail: r.detail,
        ...(ENTIDADES_RESTRICCION[r.entity] || {})
      });
    }
  });
  
  return entidadesIdentificadas;
}

function copiarAlPortapapeles(texto) {
  if (navigator.clipboard && navigator.clipboard.writeText) {
    navigator.clipboard.writeText(texto).then(() => {
      toast("Código copiado al portapapeles: " + texto);
    }).catch(() => {
      fallbackCopiar(texto);
    });
  } else {
    fallbackCopiar(texto);
  }
}

function fallbackCopiar(texto) {
  const ta = document.createElement("textarea");
  ta.value = texto;
  ta.style.position = "fixed";
  ta.style.opacity = "0";
  document.body.appendChild(ta);
  ta.select();
  document.execCommand("copy");
  document.body.removeChild(ta);
  toast("Código copiado: " + texto);
}

function calcularRiesgoPorFactores(producto, caracteristicas, valor) {
  let score = 0;
  const rs = verificarRestriccionesProducto(producto, caracteristicas);
  
  const requiere = rs.filter(r => r.status === "Requiere").length;
  const revisar = rs.filter(r => r.status === "Revisar").length;
  
  score += requiere * 30;
  score += revisar * 15;
  
  if (valor > 10000) score += 10;
  if (valor > 50000) score += 15;
  
  if (score >= 50) return { nivel: "Alto", color: "red", score };
  if (score >= 20) return { nivel: "Medio", color: "orange", score };
  return { nivel: "Bajo", color: "green", score };
}
