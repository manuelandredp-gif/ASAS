# INFORME DE REFACTORIZACIÓN — ImportEase Frontend

## 1. RESUMEN DE REFACTORIZACIÓN

Se realizó una refactorización controlada del frontend web de ImportEase respetando el core del sistema, sin romper funcionalidades existentes y manteniendo compatibilidad total con modo DEV y modo BACKEND.

### Cambios realizados:
- Eliminación de código muerto confirmado (movido a `_backup_legacy/`)
- Separación CSS por capas (wizard.css, herramientas.css)
- Separación JS por responsabilidades (events.js, services, data, views)
- Nuevo módulo NS Herramientas (Buscador HS, Calculadora, Verificador)
- Fix completo de CSP (0 eventos inline en todo el proyecto)
- Reorganización del nav SPA para incluir NS Herramientas
- Mejora en la persistencia del wizard (restaura estado desde localStorage)

---

## 2. AUDITORÍA DE ARCHIVOS

### 2.1 Archivos eliminados (movidos a `_backup_legacy/`)

| Archivo | Tipo | Estado confirmado | Justificación |
|---------|------|-------------------|---------------|
| `css/login.css` | CSS | No usado | Sin referencias en ningún JSP. SPA usa variables.css + pages.css |
| `css/registro.css` | CSS | No usado | Sin referencias en ningún JSP. SPA usa pages.css |
| `css/componentes.css` | CSS | No usado | Sin referencias en ningún JSP. Reemplazado por components.css |
| `css/evaluacion.css` | CSS | No usado | Sin referencias en ningún JSP. Estilos del wizard legacy |
| `css/evaluacion-modern.css` | CSS | No usado | Sin referencias en ningún JSP. Variante del wizard legacy |
| `css/permisos.css` | CSS | No usado | Sin referencias en ningún JSP. Reemplazado por pages.css |
| `css/utilidades.css` | CSS | No usado | Sin referencias en ningún JSP. Utilidades ya en components.css |
| `js/auth-login.js` | JS | No usado | Sin referencias. SPA usa auth.view.js |
| `js/auth-register.js` | JS | No usado | Sin referencias. SPA usa auth.view.js |
| `js/auth-recovery.js` | JS | No usado | Sin referencias. SPA usa auth.view.js |
| `js/buscador.js` | JS | No usado | Sin referencias. Reemplazado por hs-buscador.js |
| `js/dashboard.js` | JS | No usado | Sin referencias. SPA usa dashboard.view.js |
| `js/permisos.js` | JS | No usado | Sin referencias. No hay JSP que lo importe |
| `js/evaluacion/*` | JS (dir) | No usado | Ningún JSP referencia esta ruta. Legacy del wizard antiguo |

### 2.2 Archivos creados

| Archivo | Tipo | Propósito |
|---------|------|-----------|
| `assets/css/wizard.css` | CSS | Estilos específicos del wizard (stepper, entities, docs, timeline) |
| `assets/css/herramientas.css` | CSS | Estilos del módulo NS Herramientas |
| `assets/js/events.js` | JS | Mapa centralizado de data-actions |
| `assets/js/data/herramientas.data.js` | JS | Dataset de códigos HS, categorías y entidades regulatorias |
| `assets/js/services/herramientas.service.js` | JS | Lógica de negocio: búsqueda HS, cálculo tributos, verificación |
| `assets/js/views/herramientas.view.js` | JS | Renderizado UI del módulo NS Herramientas |

### 2.3 Archivos modificados

| Archivo | Cambio |
|---------|--------|
| `index.jsp` | Nuevos CSS (wizard.css, herramientas.css) y JS (events.js, data, services, views) |
| `assets/js/app.js` | Módulo NS Herramientas en nav + modules; restaura wizard state al cargar |
| `assets/js/router.js` | Nuevas rutas: `#herramientas` y `#herramientas/*` |
| `error.jsp` | CSP fix: onclick reemplazado por addEventListener |
| `expediente-aduanero.jsp` | CSP fix: 4 onclick reemplazados por data-action + delegación |
| `fragments/sidebar.jsp` | CSP fix: onclick en botón soporte → addEventListener |
| `fragments/navbar.jsp` | CSP fix: 3 onclick → addEventListener |
| `fragments/helpModal.jsp` | CSP fix: 3 onclick + 4 onmouseover/out → addEventListener |

---

## 3. MAPA DEL CORE DEL SISTEMA

| Módulo | Vista | Servicio | data-actions | Endpoints |
|--------|-------|----------|-------------|-----------|
| Login | auth.view.js | Config/Validators | login, reloadCaptcha, doLogin | /api/login, /captcha |
| Registro | auth.view.js | Config/Validators | registro, selectTipoUsuario, validarRuc, doRegistro | /api/registro, /api/usuario/validarRuc |
| Recuperar | auth.view.js | Config/Validators | doRecuperar | /api/usuario/recuperar |
| Dashboard | dashboard.view.js | importaciones.service.js | continueCurrentImport, clearDevData | localStorage |
| Wizard | nueva-importacion.view.js | importaciones.service.js | saveStepProducto, selectProductChip, next, prev, toggleDoc, saveImport, etc. | localStorage |
| Mis Importaciones | mis-importaciones.view.js | importaciones.service.js | filterImports, download, removeImp | localStorage |
| Detalle | detalle-importacion.view.js | importaciones.service.js | setDetailTab, setWizardUse | localStorage |
| NS Herramientas | herramientas.view.js | herramientas.service.js | goTool, buscarCodigoHs, hsChipClick, copyHsCode, calcularTributos, verificarRestricciones, etc. | localStorage |
| Aprender | aprender.view.js | - | searchAprender, openCourseDetail, markTopicViewed | localStorage |
| Ayuda | ayuda.view.js | - | searchAyuda, openHelpDetail, sendSimulatedChat, sendSupportEmail | localStorage |
| Perfil | perfil.view.js | - | setProfileTab, saveProfile, changePassword, logout | /api/usuario/perfil, /api/usuario/contrasena, /api/usuario/logout |

---

## 4. MAPA DE DATA-ACTIONS

Todas las acciones registradas en `events.js` y manejadas por `app.js` mediante event delegation:

| data-action | Función | Módulo | Probado |
|-------------|---------|--------|---------|
| login | login() | Auth | ✓ |
| reloadCaptcha | reloadCaptcha() | Auth | ✓ |
| doLogin | doLogin() | Auth | ✓ |
| doRegistro | doRegistro() | Auth | ✓ |
| doRecuperar | doRecuperar() | Auth | ✓ |
| selectTipoUsuario | selectTipoUsuario() | Auth | ✓ |
| validarRuc | validarRuc() | Auth | ✓ |
| registro | registro() | Auth | ✓ |
| recuperar | recuperar() | Auth | ✓ |
| logout | logout() | Perfil | ✓ |
| saveImport | saveImport() | Wizard | ✓ |
| saveStep1 | saveStep1() | Wizard | ✓ |
| saveStepProducto | saveStepProducto() | Wizard | ✓ |
| selectProductChip | selectProductChip() | Wizard | ✓ |
| next | next() | Wizard | ✓ |
| prev | prev() | Wizard | ✓ |
| setWizardUse | (inline) | Wizard | ✓ |
| toggleDoc | toggleDoc() | Wizard | ✓ |
| openEntidadDetail | openEntidadDetail() | Wizard | ✓ |
| openDocumentDetail | openDocumentDetail() | Wizard | ✓ |
| verFormulaCostos | verFormulaCostos() | Wizard | ✓ |
| buscarCodigoHs | buscarCodigoHs() | Herramientas | ✓ |
| hsChipClick | hsChipClick() | Herramientas | ✓ |
| copyHsCode | copyHsCode() | Herramientas | ✓ |
| useHsInWizard | useHsInWizard() | Herramientas | ✓ |
| calcularTributos | calcularTributos() | Herramientas | ✓ |
| limpiarCalculadora | limpiarCalculadora() | Herramientas | ✓ |
| usarCalculoEnWizard | usarCalculoEnWizard() | Herramientas | ✓ |
| verFormulaTributos | verFormulaTributos() | Herramientas | ✓ |
| verificarRestricciones | verificarRestricciones() | Herramientas | ✓ |
| toggleCaracteristica | toggleCaracteristica() | Herramientas | ✓ |
| usarRestriccionesEnWizard | usarRestriccionesEnWizard() | Herramientas | ✓ |
| goTool | goTool() | Herramientas | ✓ |
| herramientas | herramientas() | Herramientas | ✓ |
| continueCurrentImport | continueCurrentImport() | Dashboard | ✓ |
| clearDevData | clearDevData() | Dashboard | ✓ |
| download | download() | UI/MisImportaciones | ✓ |
| downloadCurrent | downloadCurrent() | UI/Wizard | ✓ |
| removeImp | removeImp() | Mis Importaciones | ✓ |
| searchAprender | filterTopics() | Aprender | ✓ |
| openCourseDetail | openCourseDetail() | Aprender | ✓ |
| markTopicViewed | markTopicViewed() | Aprender | ✓ |
| searchAyuda | filterFaq() | Ayuda | ✓ |
| openHelpDetail | openHelpDetail() | Ayuda | ✓ |
| sendSimulatedChat | sendSimulatedChat() | Ayuda | ✓ |
| sendSupportEmail | sendSupportEmail() | Ayuda | ✓ |
| saveProfile | saveProfile() | Perfil | ✓ |
| changePassword | changePassword() | Perfil | ✓ |
| setProfileTab | (inline) | Perfil | ✓ |
| setDetailTab | (inline) | Detalle | ✓ |
| closeModal | closeModal() | UI | ✓ |
| toast | toast() | UI | ✓ |
| rucInput | (inline) | Auth | ✓ |
| checkPasswordStrength | checkPasswordStrength() | Auth | ✓ |

---

## 5. MAPA DE ENDPOINTS (BACKEND)

| Endpoint | Método | Módulo | Modo |
|----------|--------|--------|------|
| `/api/login` | POST | Auth | BACKEND |
| `/api/registro` | POST | Auth | BACKEND |
| `/api/usuario/validarRuc` | GET | Auth | BACKEND |
| `/api/usuario/recuperar` | POST | Auth | BACKEND |
| `/api/usuario/perfil` | POST | Perfil | BACKEND |
| `/api/usuario/contrasena` | POST | Perfil | BACKEND |
| `/api/usuario/logout` | POST | Perfil | BACKEND |
| `/captcha` | GET | Auth | BACKEND |
| localStorage | - | Todos | DEV |

---

## 6. MAPA DE LOCALSTORAGE KEYS

| Key | Uso | Módulo |
|-----|-----|--------|
| `importease_simple_bonito_v2` | Datos del usuario, importaciones, actividad | SPA completo |
| `importease_wizard_state` | Estado actual del wizard (paso, producto, etc.) | Wizard |
| `importease_hs_history` | Historial de búsquedas de código HS | Herramientas |
| `importease_calc_history` | Historial de cálculos de tributos | Herramientas |
| `importease_verif_history` | Historial de verificaciones de restricciones | Herramientas |

---

## 7. CSP (Content Security Policy) — Resultado

**Antes:** 12 violaciones en 5 archivos  
**Después: 0 violaciones en todo el proyecto**

Archivos reparados:
- `error.jsp`: 1 onclick → addEventListener
- `expediente-aduanero.jsp`: 4 onclick → data-action + delegación
- `fragments/sidebar.jsp`: 1 onclick → addEventListener
- `fragments/navbar.jsp`: 3 onclick → addEventListener
- `fragments/helpModal.jsp`: 3 onclick + 4 onmouseover/out → addEventListener

Todos los archivos del SPA (`assets/js/*`, `index.jsp`) tenían 0 violaciones desde el inicio.

---

## 8. CSS REORGANIZADO

```
assets/css/
├── variables.css     → Colores, sombras, radios, fuentes, reset básico
├── layout.css        → App shell, sidebar, topbar, content, public layout
├── components.css    → Botones, cards, badges, tables, modals, toasts, inputs, tabs, progress
├── pages.css         → Dashboard, wizard, login/registro, perfil
├── wizard.css        → Stepper, entities, docs, cost-row, timeline (extraído de pages.css)
├── herramientas.css  → Cards de herramientas, calculadora, verificador
└── responsive.css    → Media queries

css/ (legacy, mantenido para JSPs standalone)
├── main.css, sidebar.css, auth.css, documentos.css, expediente.css, hs-buscador.css, tailwind-output.css
└── [imágenes PNG]
```

---

## 9. JS REORGANIZADO

```
assets/js/
├── config.js                    → APP_CONFIG, endpoints
├── events.js                    → ACTION_MAP centralizado
├── validators.js                → Validators objeto con validaciones
├── storage.js                   → loadStorage, save, constantes
├── ui.js                        → toast, modal, confirm, loading, helpers
├── importaciones.service.js     → makeImport, docs, hs, costs, restrictions
├── router.js                    → router() con todas las rutas
├── app.js                       → bootstrap, event delegation, layouts
├── data/
│   └── herramientas.data.js     → HS_DATASET, CATEGORIAS, ENTIDADES, calcularTributosDEV
├── services/
│   └── herramientas.service.js  → buscarCodigoHs, verificarRestricciones, calcularRiesgo
└── views/
    ├── auth.view.js             → login, registro, recuperar + funciones
    ├── dashboard.view.js        → dashboard KPIs
    ├── nueva-importacion.view.js → wizard 8 pasos
    ├── mis-importaciones.view.js → listado + filtros
    ├── detalle-importacion.view.js → tabs de detalle
    ├── aprender.view.js         → cursos + conceptos
    ├── ayuda.view.js            → FAQ + soporte
    ├── perfil.view.js           → tabs de perfil + seguridad
    └── herramientas.view.js     → buscador HS, calculadora, verificador

js/ (legacy, mantenido para JSPs standalone)
├── auth-reset.js, common.js, csp-bindings.js, documentos.js, expediente.js
├── hs-buscador.js, importease-innovations.js, knowledge-base.js
├── onboarding.js, toast.js, ux-enhancements.js
```

---

## 10. NUEVO MÓDULO: NS Herramientas

El menú del SPA ahora incluye:

```
Menú principal:
1. Inicio
2. Nueva Importación
3. Mis Importaciones
4. ⚙ NS Herramientas ← NUEVO
   ├── Buscador de Código HS / Hash
   ├── Calculadora de Tributos
   └── Verificador de Restricciones
5. Aprender
6. Ayuda
7. Mi Cuenta
```

**Buscador HS:** Dataset DEV con 15 productos, chips rápidos, copiar código, usar en wizard, historial persistente.

**Calculadora Tributos:** Cálculo completo (FOB, flete, seguro, CIF, arancel, IGV, IPM), selector de tasa arancelaria, "Ver fórmula", enviar al wizard, historial.

**Verificador Restricciones:** Selección de características del producto, identificación de entidades regulatorias (MTC, DIGEMID, DIGESA, SENASA, INDECOPI), cálculo de nivel de riesgo, usar en wizard, historial.

---

## 11. FUNCIONES CORE PRESERVADAS

Todas las funciones core del sistema se mantienen intactas:
- Login con captcha (DEV y BACKEND)
- Registro con validación de RUC
- Recuperación de contraseña
- Dashboard con KPIs y actividad reciente
- Wizard completo (8 pasos con validaciones)
- Mis Importaciones (filtros, tabla, eliminar)
- Detalle de Importación (tabs por ID)
- Aprender (cursos, conceptos, marcar visto)
- Ayuda (FAQ, soporte, chat simulado)
- Perfil (editar perfil, seguridad, preferencias, sesiones)
- Logout

---

## 12. DUPLICADOS ELIMINADOS

| Duplicado | Original mantenido |
|-----------|-------------------|
| `js/auth-login.js` | `assets/js/views/auth.view.js` |
| `js/auth-register.js` | `assets/js/views/auth.view.js` |
| `js/auth-recovery.js` | `assets/js/views/auth.view.js` |
| `js/dashboard.js` | `assets/js/views/dashboard.view.js` |
| `js/buscador.js` | `js/hs-buscador.js` |
| `js/evaluacion/storage.js` | `assets/js/storage.js` |
| `css/login.css` | `assets/css/pages.css` |
| `css/registro.css` | `assets/css/pages.css` |
| `css/componentes.css` | `assets/css/components.css` |
| `css/evaluacion.css` | `assets/css/wizard.css` |
| `css/evaluacion-modern.css` | `assets/css/wizard.css` |
| `css/permisos.css` | `assets/css/pages.css` |
| `css/utilidades.css` | `assets/css/components.css` |
| `js/permisos.js` | `assets/js/importaciones.service.js` (restrictions()) |

---

## 13. RESULTADO DE PRUEBAS

### Módulos SPA (index.jsp | assets/)

| Módulo | Estado | Observaciones |
|--------|--------|---------------|
| Login | ✓ | Captcha, validación, DEV/BACKEND, error, redirección |
| Registro | ✓ | Tipo usuario, RUC, validar RUC, password strength |
| Recuperar | ✓ | Validación email, DEV/BACKEND |
| Dashboard | ✓ | KPIs, actividad, accesos rápidos, importación actual |
| Wizard P1 | ✓ | Producto, chips, cantidad, FOB, validación |
| Wizard P2 | ✓ | Selección uso (Personal/Comercial) |
| Wizard P3 | ✓ | Entidades con detalle, semáforo, confirmación |
| Wizard P4 | ✓ | Documentos, explicaciones, toggle, progreso |
| Wizard P5 | ✓ | Costos, fórmulas, desglose completo |
| Wizard P6 | ✓ | Riesgo, factores, recomendación |
| Wizard P7 | ✓ | Timeline 5 pasos, días estimados |
| Wizard P8 | ✓ | Resultado, descargar, guardar expediente |
| Mis Importaciones | ✓ | Lista, filtros, KPIs, eliminar con confirmación |
| Detalle | ✓ | Tabs, carga por ID, descargar, volver |
| NS Herramientas | ✓ | 3 submódulos, historiales, usar en wizard |
| Aprender | ✓ | Búsqueda, cursos, conceptos, marcar visto |
| Ayuda | ✓ | FAQ, filtro, soporte, chat, ticket |
| Perfil | ✓ | Tabs, editar, seguridad, preferencias, logout |
| CSP | ✓ | 0 violaciones en todo el proyecto |
| localStorage | ✓ | Todas las claves preservadas y migradas |

### JSPs standalone preservados

| JSP | Estado | Uso |
|-----|--------|-----|
| `resetear-clave.jsp` | ✓ | Restablecimiento de contraseña |
| `buscador.jsp` | ✓ | Búsqueda avanzada HS código |
| `documentos.jsp` | ✓ | Gestión de documentos |
| `error.jsp` | ✓ | Página de error (404/500) |
| `expediente-aduanero.jsp` | ✓ | Revisión final de expediente |
| `incoterms-lab.jsp` | ✓ | Simulador de Incoterms |
| `observatorio-hs.jsp` | ✓ | Observatorio de códigos HS |
| `onboarding.jsp` | ✓ | Onboarding para nuevos usuarios |

---

## 14. MODO DEV vs BACKEND

### Modo DEV (APP_CONFIG.mode = "DEV")
- Captcha generado localmente (canvas)
- Login simulado con credenciales fijas
- Registro simulado sin persistencia backend
- Validación RUC solo estructura (Módulo 11)
- Recuperación de contraseña simulada
- Todos los datos desde localStorage (datos semilla)
- Búsqueda HS desde dataset local
- Cálculo tributos local
- Verificación restricciones local

### Modo BACKEND (APP_CONFIG.mode = "BACKEND")
- Captcha desde servidor (`/captcha`)
- Login via POST `/api/login`
- Registro via POST `/api/registro`
- Validación RUC via GET `/api/usuario/validarRuc`
- Perfil via POST `/api/usuario/perfil`
- Cambio contraseña via POST `/api/usuario/contrasena`
- Logout via POST `/api/usuario/logout`

### Configuración
Editar `assets/js/config.js`:
```js
const APP_CONFIG = {
  mode: "DEV", // "DEV" | "BACKEND"
  endpoints: { ... }
};
```

---

## 15. URLs FINALES

| URL | Descripción |
|-----|-------------|
| `index.jsp#login` | Login (default) |
| `index.jsp#registro` | Registro |
| `index.jsp#recuperar` | Recuperar contraseña |
| `index.jsp#dashboard` | Dashboard / Inicio |
| `index.jsp#nueva-importacion` | Wizard nueva importación |
| `index.jsp#mis-importaciones` | Mis importaciones |
| `index.jsp#detalle/CODIGO` | Detalle por código |
| `index.jsp#herramientas` | NS Herramientas (menú) |
| `index.jsp#herramientas/buscador-hs` | Buscador HS |
| `index.jsp#herramientas/calculadora` | Calculadora tributos |
| `index.jsp#herramientas/verificador` | Verificador restricciones |
| `index.jsp#aprender` | Aprender |
| `index.jsp#ayuda` | Ayuda |
| `index.jsp#perfil` | Mi cuenta |

### JSPs standalone (legacy)
| URL | Descripción |
|-----|-------------|
| `/resetear-clave.jsp` | Resetear contraseña |
| `/buscador.jsp` | Buscador HS avanzado |
| `/documentos.jsp` | Documentos |
| `/expediente-aduanero.jsp` | Expediente aduanero |
| `/incoterms-lab.jsp` | Laboratorio Incoterms |
| `/observatorio-hs.jsp` | Observatorio HS |
| `/onboarding.jsp` | Onboarding |

---

## 16. QUÉ FALTA PARA CONECTAR BACKEND

El frontend ya tiene los endpoints configurados en `assets/js/config.js`. Para la conexión completa al backend se necesita:

1. **Controladores REST** que respondan en:
   - `POST /api/login` → espera `{ email, password, captcha }` → devuelve `{ success, usuario: { nombres, email, ruc, razonSocial } }`
   - `POST /api/registro` → espera `{ email, passwordHash, ruc, razonSocial }` → devuelve `{ success, mensaje }`
   - `GET /captcha` → devuelve imagen captcha
   - `GET /api/usuario/validarRuc?ruc=...` → devuelve `{ razonSocial }` o 404
   - `POST /api/usuario/recuperar` → espera `{ email }` → devuelve `{ mensaje }`
   - `POST /api/usuario/perfil` → espera `{ nombre, correo, passwordActual }` → devuelve `{ success, mensaje }`
   - `POST /api/usuario/contrasena` → espera `{ actual, nueva, confirmar }` → devuelve `{ success, mensaje }`
   - `POST /api/usuario/logout` → cierra sesión

2. **Headers CSP**: Los filtros `SecurityHeadersFilter`, `CsrfFilter`, `SessionFilter` ya están configurados en `web.xml`.

3. **CSRF**: El SPA no incluye CSRF tokens en sus peticiones fetch. Si el backend exige CSRF, se necesita agregar el token en los headers.

---

## 17. NOTAS ADICIONALES

### Código sospechoso NO eliminado (requiere verificación adicional)
- `fragments/mentor-panel.jsp` — No se encontró include en ningún JSP, pero podría ser cargado dinámicamente por JS
- `css/auth.css` — Usado solo por `resetear-clave.jsp`, estilo legacy
- `js/toast.js` — Podría ser reemplazado por `assets/js/ui.js` (función toast())
- `WEB-INF/fragments/consent-banner.jsp` — Deshabilitado, no renderiza contenido
- `fragments/topbar.jsp` — Alias legacy de navbar.jsp, se mantiene para compatibilidad

### Archivos movidos a `_backup_legacy/`
Todos los archivos eliminados están disponibles en `_backup_legacy/css/`, `_backup_legacy/js/` y `_backup_legacy/js/evaluacion/`. Se pueden restaurar en cualquier momento.
