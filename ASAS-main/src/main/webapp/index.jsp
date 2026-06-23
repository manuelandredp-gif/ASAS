<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>ImportEase | Web funcional</title>
  
  <link rel="stylesheet" href="assets/css/variables.css">
  <link rel="stylesheet" href="assets/css/layout.css">
  <link rel="stylesheet" href="assets/css/components.css">
  <link rel="stylesheet" href="assets/css/pages.css">
  <link rel="stylesheet" href="assets/css/wizard.css">
  <link rel="stylesheet" href="assets/css/herramientas.css">
  <link rel="stylesheet" href="assets/css/responsive.css">
</head>
<body>
  <div id="root"></div>

  <!-- Configuration & Validators -->
  <script src="assets/js/config.js"></script>
  <script src="assets/js/data/herramientas.data.js"></script>
  <script src="assets/js/validators.js"></script>

  <!-- Services -->
  <script src="assets/js/storage.js"></script>
  <script src="assets/js/importaciones.service.js"></script>
  <script src="assets/js/services/herramientas.service.js"></script>

  <!-- UI & Utils -->
  <script src="assets/js/ui.js"></script>

  <!-- Events / Action Map -->
  <script src="assets/js/events.js"></script>

  <!-- Views -->
  <script src="assets/js/views/auth.view.js"></script>
  <script src="assets/js/views/dashboard.view.js"></script>
  <script src="assets/js/views/nueva-importacion.view.js"></script>
  <script src="assets/js/views/mis-importaciones.view.js"></script>
  <script src="assets/js/views/detalle-importacion.view.js"></script>
  <script src="assets/js/views/aprender.view.js"></script>
  <script src="assets/js/views/ayuda.view.js"></script>
  <script src="assets/js/views/perfil.view.js"></script>
  <script src="assets/js/views/herramientas.view.js"></script>

  <!-- Router & Init -->
  <script src="assets/js/router.js"></script>
  <script src="assets/js/app.js"></script>
</body>
</html>
