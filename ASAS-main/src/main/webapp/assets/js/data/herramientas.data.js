const HS_DATASET = [
  { product: "Audífonos Bluetooth", code: "8517.62.00.00", category: "Electrónicos", restriction: "MTC", tasa: 6 },
  { product: "Laptop", code: "8471.30.00.00", category: "Electrónicos", restriction: "NINGUNA", tasa: 6 },
  { product: "Uvas frescas", code: "0806.10.00.00", category: "Alimentos", restriction: "SENASA", tasa: 6 },
  { product: "Dron", code: "8525.80.90.00", category: "Electrónicos", restriction: "MTC", tasa: 6 },
  { product: "Cosméticos", code: "3304.99.00.00", category: "Cosméticos", restriction: "DIGEMID", tasa: 6 },
  { product: "Router WiFi", code: "8517.62.00.00", category: "Electrónicos", restriction: "MTC", tasa: 6 },
  { product: "Ropa de algodón", code: "6109.10.00.00", category: "Textiles", restriction: "INDECOPI", tasa: 11 },
  { product: "Cámara digital", code: "8525.80.20.00", category: "Electrónicos", restriction: "NINGUNA", tasa: 6 },
  { product: "Celular", code: "8517.12.00.00", category: "Electrónicos", restriction: "MTC", tasa: 6 },
  { product: "Medicamentos", code: "3004.90.00.00", category: "Salud", restriction: "DIGEMID", tasa: 4 },
  { product: "Juguetes", code: "9503.00.00.00", category: "Juguetes", restriction: "INDECOPI", tasa: 11 },
  { product: "Zapatos", code: "6403.99.00.00", category: "Calzado", restriction: "INDECOPI", tasa: 11 },
  { product: "Vino", code: "2204.10.00.00", category: "Bebidas", restriction: "DIGESA", tasa: 6 },
  { product: "Muebles", code: "9403.60.00.00", category: "Muebles", restriction: "NINGUNA", tasa: 6 },
  { product: "Libros", code: "4901.99.00.00", category: "Libros", restriction: "NINGUNA", tasa: 0 },
];

const CATEGORIAS_HERRAMIENTAS = [
  { id: "electronico", label: "Electrónico", chars: ["WiFi/Bluetooth", "radio", "dron"] },
  { id: "alimento", label: "Alimento/Bebida", chars: ["alimento", "bebida", "consumo humano", "vegetal"] },
  { id: "cosmetico", label: "Cosmético/Salud", chars: ["cosmético", "medicamento", "sanitario"] },
  { id: "vegetal", label: "Origen vegetal/animal", chars: ["vegetal", "fruta", "semilla", "origen vegetal", "origen animal"] },
  { id: "etiquetado", label: "Requiere etiquetado", chars: ["etiquetado", "marca", "norma técnica"] },
];

const ENTIDADES_RESTRICCION = {
  MTC: { nombre: "MTC", evalua: "Telecomunicaciones, radiofrecuencia, WiFi, Bluetooth, drones, GPS", aplica: "Productos con conectividad inalámbrica", recomendacion: "Revisar homologación antes de importar" },
  DIGEMID: { nombre: "DIGEMID", evalua: "Medicamentos, dispositivos médicos, cosméticos sanitarios", aplica: "Productos del rubro salud o registro sanitario", recomendacion: "Revisar clasificación antes de continuar" },
  DIGESA: { nombre: "DIGESA", evalua: "Alimentos, bebidas, higiene, consumo humano", aplica: "Productos que requieren autorización sanitaria", recomendacion: "Validar autorización sanitaria" },
  SENASA: { nombre: "SENASA", evalua: "Animales, vegetales, semillas, frutas, origen agropecuario", aplica: "Mercancía con control sanitario agrario", recomendacion: "Revisar certificado fitosanitario o zoosanitario" },
  INDECOPI: { nombre: "INDECOPI", evalua: "Etiquetado, defensa consumidor, propiedad intelectual", aplica: "Productos que requieren etiquetado o cumplimiento técnico", recomendacion: "Verificar marcas y normas de etiquetado" },
};

function calcularTributosDEV(fob, flete, seguro, tasa) {
  fob = Number(fob || 0);
  flete = Number(flete || Math.max(20, fob * 0.2));
  seguro = Number(seguro || Math.max(5, fob * 0.05));
  const base = round2(fob + flete + seguro);
  const arancel = round2(base * (tasa || 6) / 100);
  const igv = round2((base + arancel) * 0.18);
  const ipm = round2(base * 0.02);
  const totalTributos = round2(arancel + igv + ipm);
  const totalEstimado = round2(base + totalTributos);
  return { fob, flete, seguro, base, arancel, igv, ipm, totalTributos, totalEstimado, tasa: tasa || 6 };
}
