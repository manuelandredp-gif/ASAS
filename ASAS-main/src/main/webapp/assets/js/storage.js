const STORAGE = "importease_simple_bonito_v2";
let data;

function loadStorage(){
  try{
    const raw = localStorage.getItem(STORAGE);
    if(raw) return JSON.parse(raw);
  }catch(e){}
  return {
    user:{name:"IMPORTADOR LOCAL", email:"vortexchancay@gmail.com", phone:"+51 987 654 321", company:"Importaciones JP SAC", type:"Particular", since:"15/06/2026", ruc:"20799596291"},
    imports:[
      makeImport("Xiaomi Redmi Note 13 5G - Smartphones con WiFi y Bluetooth",320,"OP-00101","Lista para despacho",86,"Descargar expediente","Medio","10/05/2026"),
      makeImport("Uvas Frescas Red Globe de Exportación",3200,"OP-00104","Borrador",12,"Definir régimen aduanero","Medio","22/05/2026"),
      makeImport("Audífonos Bluetooth",100,"OP-00105","En revisión",64,"Revisar documentos","Bajo","18/06/2026"),
      makeImport("Laptop Dell i7",780,"OP-00106","Pendiente documentos",48,"Subir factura comercial","Medio","10/06/2026")
    ],
    activity:[
      "Expediente OP-00105 actualizado",
      "Se generó un resumen de costos",
      "Consulta abierta en Aprender"
    ]
  }
}

function save(){localStorage.setItem(STORAGE, JSON.stringify(data))}
