function router(){
  const h=location.hash||"#dashboard";
  if(h==="#login")return login();
  if(h==="#registro")return registro();
  if(h==="#recuperar")return recuperar();
  if(h==="#dashboard")return dashboard();
  if(h==="#nueva-importacion")return nueva();
  if(h==="#mis-importaciones")return mis();
  if(h.startsWith("#detalle/"))return detalle(h.split("/")[1]);
  if(h==="#herramientas")return herramientas();
  if(h.startsWith("#herramientas/"))return goTool(h.split("/")[1]);
  if(h==="#aprender")return aprender();
  if(h==="#ayuda")return ayuda();
  if(h==="#perfil")return perfil();
  dashboard();
}
