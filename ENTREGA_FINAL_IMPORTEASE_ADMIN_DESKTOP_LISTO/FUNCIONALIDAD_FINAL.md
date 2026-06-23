# ImportEase Admin Desktop - Reporte de Funcionalidad Final

**Versión:** 1.0.0
**Modo:** DEV (Desarrollo Local / Offline)
**Fecha:** Junio 2026

---

## Estado General del Proyecto

| Métrica | Valor |
| :--- | :--- |
| Módulos funcionales | 14 |
| Pruebas unitarias | 26/26 ✅ |
| Compilación | BUILD SUCCESS ✅ |
| JAR generado | `target/importease-admin-desktop-1.0.0.jar` |
| Rutas absolutas en código | 0 |
| Portabilidad | ✅ Funciona en cualquier PC con JDK 17 + Maven |

---

## Módulos del Sistema

### 1. Login Administrativo
- Captcha alfanumérico generado localmente en tiempo real.
- Validación de credenciales contra MockDatabase.
- Control de acceso: cliente común es rechazado con alerta.
- Recuperación de contraseña funcional.

### 2. Dashboard Operativo
- 4 KPIs dinámicos (Importaciones, Documentos, Usuarios, Alertas).
- Gráfico de barras con estados de importaciones.
- Gráfico de pastel con distribución por categoría.
- Tabla de actividad reciente.

### 3. Usuarios
- Tabla poblada con 8 usuarios DEV (admin, administrador, operador, documentos, catalogos, contenido, auditor, cliente).
- Pestañas de filtro: Todos, Activo, Bloqueado, Suspendido.
- CRUD completo: crear, editar, bloquear, resetear contraseña.
- Estadísticas laterales actualizadas en tiempo real.

### 4. Roles y Permisos
- Lista de roles con descripciones.
- Árbol de permisos vinculado al rol seleccionado.
- Auto-selección del primer rol en carga.
- Activación/desactivación de permisos con guardado.

### 5. Expedientes / Importaciones
- 6 expedientes DEV (Laptop, Dron, Audífonos, etc.).
- Barra de progreso secuencial con estados.
- Panel inferior con detalle y datos arancelarios.
- Cambio de estado funcional (Aprobar/Observar).

### 6. Documentos
- SplitPane con tabla izquierda y panel de revisión derecho.
- Visualización de facturas, BL, certificados, permisos.
- Aprobación, observación y rechazo con diálogo de justificación.
- Simulación de descarga de documentos.

### 7. Restricciones
- 5 restricciones DEV (MTC, DIGESA, DIGEMID, etc.).
- CRUD funcional: crear, editar, desactivar.
- Filtros de tabla actualizados en tiempo real.

### 8. Entidades Competentes
- 8 entidades DEV (DIGEMID, DIGESA, SENASA, MTC, INDECOPI, SUNAT, VUCE, MINCETUR).
- Formulario premium estilizado con campos redondeados.
- Edición de datos de contacto, activación/desactivación.

### 9. Fuentes Oficiales
- 7 fuentes DEV (SUNAT Aduanas, VUCE, MINCETUR, DIGEMID, SENASA, DIGESA, MEF).
- Formulario premium con validación de URL.
- Test de URL con feedback visual.

### 10. Catálogos / HS Codes
- Partidas arancelarias con código HS, ad valorem, IGV, IPM.
- Filtro por capítulo (84, 85).
- Edición de descripción arancelaria con guardado.

### 11. Contenido Web
- Pestañas: Guías, FAQ, Glosario.
- Datos DEV poblados en cada sección.
- Crear/editar contenido en diálogos interactivos.
- Publicar/despublicar artículos con cambio de estado.
- Previsualización HTML a la derecha.

### 12. Auditoría
- Eventos de auditoría registrados automáticamente.
- Filtros por módulo, usuario y nivel de severidad.
- Exportación CSV en directorio relativo `./reports/`.
- Feed de alertas sospechosas.

### 13. Reportes
- KPIs de importación.
- Gráficos de barras y pastel con datos reales.
- Tabla de reportes generados.
- Generación y exportación CSV en `./reports/`.

### 14. Configuración
- 5 Cards Premium: Estado del Sistema, API, Datos DEV, Preferencias, Seguridad.
- Probar conexión a API con feedback.
- Guardar configuración en properties.
- Limpiar/restaurar datos DEV.

---

## Credenciales DEV

| Correo | Contraseña | Rol | Acceso |
| :--- | :--- | :--- | :--- |
| admin@importease.com | Admin123456* | SUPER_ADMIN | ✅ Total |
| administrador@importease.com | Admin123456* | ADMIN | ✅ Operativo |
| auditor@importease.com | Auditor123456* | AUDITOR | ✅ Dashboard, Auditoría, Reportes |
| contenido@importease.com | Contenido123456* | GESTOR_CONTENIDO | ✅ Contenido Web |
| documentos@importease.com | Documentos123456* | REVISOR_DOCUMENTAL | ✅ Documentos |
| catalogos@importease.com | Catalogos123456* | GESTOR_CATALOGOS | ✅ Catálogos |
| operador@importease.com | Operador123456* | OPERADOR_ADUANERO | ✅ Expedientes |
| cliente@importease.com | Cliente123456* | CLIENTE | ❌ Acceso denegado |

---

## Arquitectura del Sistema

```
Modo DEV:  App → ServiceRegistry → Dev*Service → MockDatabase (en memoria)
Modo PROD: App → ServiceRegistry → Api*Service → ApiClient → Backend REST
```

El cambio de modo se hace únicamente en `application.properties`:
```properties
app.mode=DEV   # o PROD
```

---

## Portabilidad

- Sin rutas absolutas en código fuente.
- Sin dependencia de usuario específico.
- Reportes CSV se generan en ruta relativa `./reports/`.
- Funciona en Windows, macOS y Linux con JDK 17 + Maven.
