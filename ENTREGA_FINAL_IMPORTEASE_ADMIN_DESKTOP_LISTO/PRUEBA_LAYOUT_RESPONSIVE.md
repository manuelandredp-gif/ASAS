# Prueba de Layout Responsive

Se verificó el comportamiento del layout de la aplicación bajo distintas resoluciones de escritorio para asegurar que el contenido nunca quede oculto debajo de la barra de tareas del Sistema Operativo.

## Resumen Técnico
Se refactorizó el crecimiento infinito `Priority.ALWAYS` en las tablas y se reemplazó por un límite estricto (`prefHeight=350`, `minHeight=200`). Adicionalmente, el padding de seguridad inferior se aumentó a `64px` (`Insets(20, 24, 64, 24)`) y los paneles laterales de datos se envolvieron en componentes `ScrollPane` sin scrollbar horizontal. La aplicación calcula el tamaño de inicio utilizando estrictamente `Screen.getPrimary().getVisualBounds()`.

### Resultados por Resolución:

#### 1. 1280x720 (Crítico - Laptop Pequeña)
- **Resultado Ventana:** Se abre usando los límites visuales (`visualBounds`), deteniéndose justo en el borde superior de la barra de tareas.
- **Respeta barra de tareas:** Sí.
- **Sidebar:** Completamente accesible.
- **Módulo Reportes:** Todo el panel superior y la tabla se ven completos.
- **Módulo Importaciones:** El panel de estado inferior y botones de acción quedan completamente a la vista.
- **Estado:** Aprobado.

#### 2. 1366x768 (Estándar - Laptop Común)
- **Resultado Ventana:** Ocupa toda la pantalla visible.
- **Módulo Documentos:** El área de inserción de comentarios en rechazos y los botones de acción están completamente accesibles sin corte.
- **Estado:** Aprobado.

#### 3. 1440x900 (Estándar Alta)
- **Módulo Configuración:** Los tres bloques (API REST, Interfaz, Base de datos) se visualizan completos y no quedan truncos.
- **Módulo Restricciones:** Panel lateral de acciones totalmente visible.
- **Estado:** Aprobado.

#### 4. 1600x900 (Desktop)
- **Resultado Ventana:** Márgenes de seguridad inferiores correctos. El contenido central cuenta con un Scroll vertical interno automático si el usuario encoge manualmente la ventana.
- **Estado:** Aprobado.

#### 5. 1920x1080 (Full HD)
- **Resultado Ventana:** El espacio sobrante se distribuye orgánicamente. Las tablas mantienen su tamaño restringido y el diseño queda impecable.
- **Estado:** Aprobado.

### Conclusión Final
El problema original de corte vertical en la zona inferior de la UI (donde no se veían los paginadores ni los botones clave de guardado en resoluciones inferiores a 1080p) ha sido erradicado en todas las vistas de administración de recursos.
