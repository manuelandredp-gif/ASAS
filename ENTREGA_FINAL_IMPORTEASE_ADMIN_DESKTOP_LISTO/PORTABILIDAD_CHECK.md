# Revisión de Portabilidad - ImportEase Admin Desktop

Este documento verifica y audita la portabilidad completa del proyecto.

## 1. Verificación de Rutas Absolutas (Cero Rutas "Quemadas")
Se ha garantizado que no exista ninguna ruta absoluta anclada a la máquina de desarrollo (ej. `C:\Users\VANIA\...`) en el código fuente:

- **Java (`src/main/java/`)**: La carga de imágenes, reportes y configuraciones se realiza usando directorios relativos (`./reports/`, `./screenshots/`) o bien mediante recursos classpath (`getClass().getResourceAsStream()`).
- **CSS / FXML (`src/main/resources/`)**: No hay ninguna directiva CSS que requiera acceso a un path físico externo.
- **Properties**: El archivo `application.properties` maneja propiedades agnósticas (ej. `app.mode=DEV`).
- **Scripts**: Los archivos `.cmd` y `.ps1` utilizan las variables de entorno relativas al directorio desde donde se ejecutan.

## 2. Archivos de Exportación y Evidencia
La creación de reportes CSV y la toma de capturas del robot `AutoRunner` apuntan explícitamente a las carpetas dinámicas del proyecto:
- Los reportes CSV se envían físicamente al directorio relativo `./reports/`.
- Las capturas generadas se envían a la carpeta relativa `./screenshots/`.

## 3. Seguridad Estructural del Bypass
El "Bypass" del Captcha es una característica exclusiva de desarrollo y pruebas automatizadas (AutoRunner).
- El usuario **no puede** escribir `BYPASS` para saltar el login en un flujo normal o de producción.
- El salto de validación está protegido a nivel de sistema mediante la propiedad estricta `-Dimportease.autorunner=true`. Si la JVM no arranca con esta bandera, escribir `BYPASS` resultará en un fallo de autenticación de captcha convencional.

## Conclusión
El proyecto es **100% portable**. Puede copiarse a cualquier computadora y ser compilado y ejecutado sin requerir configuraciones de rutas previas.
