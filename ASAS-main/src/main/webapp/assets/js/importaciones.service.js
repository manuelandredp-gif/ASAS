function makeImport(product,fob,code,status,progress,next,risk,date){
  return {
    id:code, code, product, fob, status, progress, next, risk, date,
    hs:hs(product), use:"Personal", origin:"CN",
    docs:docs(), restrictions:restrictions(product), costs:costs(fob)
  }
}
function docs(){return [
  {name:"Factura Comercial", desc:"Obligatorio", required:true, status:"Pendiente"},
  {name:"Packing List", desc:"Obligatorio", required:true, status:"Pendiente"},
  {name:"Bill of Lading o Guía Aérea", desc:"Obligatorio", required:true, status:"Pendiente"},
  {name:"Certificado de Origen", desc:"Si aplica", required:false, status:"Opcional"},
  {name:"Otros permisos o certificados", desc:"Si aplica", required:false, status:"Opcional"}
]}
function hs(p){
  p=(p||"").toLowerCase();
  if(p.includes("audio")||p.includes("bluetooth")) return "8517.62.00.00";
  if(p.includes("laptop")) return "8471.30.00.00";
  if(p.includes("uva")) return "0806.10.00.00";
  if(p.includes("dron")) return "8525.80.90.00";
  return "9999.99.00.00";
}
function costs(fob){
  fob=Number(fob||100);
  const flete=Math.max(20,round(fob*.2)), seguro=Math.max(5,round(fob*.05));
  const base=round(fob+flete+seguro), adv=round(base*.06), igv=round((base+adv)*.18), ipm=round(base*.02);
  return {fob,flete,seguro,base,adv,igv,ipm,total:round(adv+igv+ipm), final:round(base+adv+igv+ipm)}
}
function restrictions(p){
  p=(p||"").toLowerCase();
  const r=[
    ["DIGEMID","No requiere registro sanitario","No aplica"],
    ["DIGESA","No requiere permiso sanitario","No aplica"],
    ["MTC","No requiere autorización","No aplica"],
    ["SENASA","No requiere certificado","No aplica"],
    ["INDECOPI","Cumple etiquetado","No aplica"]
  ];
  if(p.includes("wifi")||p.includes("bluetooth")||p.includes("dron")) r[2]=["MTC","Revisar homologación por conectividad inalámbrica","Revisar"];
  if(p.includes("uva")) r[3]=["SENASA","Mercancía vegetal; puede requerir certificado","Requiere"];
  return r.map(x=>({entity:x[0],detail:x[1],status:x[2]}));
}
function round(n){return Math.round(n*100)/100}
function risk(product){
  const rs=restrictions(product);
  if(rs.some(x=>x.status==="Requiere")) return "Alto";
  if(rs.some(x=>x.status==="Revisar")) return "Medio";
  return "Bajo";
}
