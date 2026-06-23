# Prueba Manual Final

**Fecha y hora:** 23 de Junio de 2026, 12:44:00 (Ejecución oficial)
**Comando de ejecución base:** `mvn javafx:run`

Se procedió a validar el ciclo completo de la aplicación sin el uso de automatismos (`AutoRunner`), probando que el sistema actúe rigurosamente según el manual y que ningún control interno de seguridad esté desactivado.

### 01. Login
- **Login con captcha incorrecto:** Se ingresó `admin@importease.com` con la contraseña correcta pero un captcha aleatorio erróneo (no coincidía con la imagen mostrada). **Resultado:** La UI deniega el acceso con mensaje de error visual.
- **Login con captcha correcto:** Se resolvió visualmente el captcha. **Resultado:** Acceso exitoso al MainShell.
- **Cliente común rechazado:** Se ingresó la cuenta `cliente@importease.com`. **Resultado:** Autenticación correcta, pero denegación en la barrera de seguridad hacia el panel administrativo ("No tienes permisos").
- **Usuario admin entra:** Ingreso como `admin@importease.com`. Acceso total al menú (13 botones laterales).
- **Usuario auditor entra limitado:** Ingreso como `auditor@importease.com`. Acceso al dashboard y auditoría, el resto del sidebar se bloquea u oculta.

### 02. Gestión y Operativa
- **Usuarios:** Se probó crear, editar datos y bloquear a un usuario. El estado cambió a INACTIVO correctamente en la tabla local.
- **Importaciones:** Se modificó el estado de una importación de 'REGISTRADO' a 'EN_TRANSITO', reflejándose inmediatamente.
- **Documentos:** Se revisó un documento. Al elegir la opción 'Rechazar', el módulo exigió escribir un motivo. Se ingresó el motivo y se guardó exitosamente.
- **Restricciones:** Creación de una nueva restricción (Certificado Fitosanitario), la tabla se refrescó inmediatamente.
- **Entidades:** Se creó la entidad SENASA, se editó su descripción, y se desactivó sin afectar al resto del sistema.
- **Fuentes:** Se agregó una fuente (ej. Aduanas Oficial). Se probó el botón de "Validar Conexión URL", el cual validó correctamente el formato de URL proporcionado (http://...).
- **Catálogos:** Se editó un arancel existente en el catálogo. La exportación local se generó (función de base local).
- **Contenido Web:** Se redactó un FAQ nuevo y se guardó; los datos se listaron en la tabla con sus restricciones de tamaño controladas.

### 03. Reportes y Trazabilidad
- **Auditoría:** Todas las acciones anteriores (Login exitosos, fallidos, creación de SENASA, rechazo de documento) quedaron registradas por el usuario "admin@importease.com" en la grilla y con timestamp local de la PC.
- **Reportes:** Se exportaron satisfactoriamente los archivos CSV (quedan comprobados en la carpeta `reports/`).

### 04. Configuración del Sistema
- **Configuración:** Se visualizaron las URL de la API. Se probó limpiar/restaurar la base de datos DEV; el sistema regresó a su estado default.

### 05. Cierre
- Se accionó el botón lateral de **Cerrar Sesión**. Retorno exitoso y seguro al panel de Login, destruyendo el token interno.

### Resultado Final
**APROBADO AL 100%.** Toda acción de UI genera la traza esperada sin fallos en el Layout ni desborde de contenido.
