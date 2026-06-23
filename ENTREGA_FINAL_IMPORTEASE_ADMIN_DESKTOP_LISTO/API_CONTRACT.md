# ImportEase Admin Desktop - API Contract (REST API Specification)

This document describes the REST API contract exposed by the backend web services of `Importease_Aduanero_Final` for the JavaFX Desktop Client. All endpoints consume and produce `application/json` format (unless specified otherwise for file downloads).

---

## 🔒 1. Authentication Module (`Auth`)

### 1.1 Request CSRF Token
*   **Endpoint:** `GET /api/admin/auth/csrf`
*   **Method:** `GET`
*   **Description:** Obtains the CSRF token to be included in headers for subsequent state-modifying requests (`POST`, `PUT`, `PATCH`, `DELETE`).
*   **Request:** None
*   **Response:**
    *   `200 OK`
        ```json
        {
          "status": "active",
          "token": "4a5c8b2d-1a8e-4a6c-8f9d-7a6b5c4d3e2f"
        }
        ```
*   **Response Headers:** `X-CSRF-TOKEN: 4a5c8b2d-1a8e-4a6c-8f9d-7a6b5c4d3e2f`
*   **Permissions:** Public / None
*   **Possible Errors:**
    *   `500 Internal Server Error`: Session registry unavailable.

### 1.2 Generate Captcha
*   **Endpoint:** `GET /api/admin/auth/captcha`
*   **Method:** `GET`
*   **Description:** Generates an alphanumeric captcha image base64 encoded and its corresponding identifier.
*   **Request:** None
*   **Response:**
    *   `200 OK`
        ```json
        {
          "captchaId": "c3ca9a7e-128a-4933-be72-a1b72cc5df8a",
          "imageBase64": "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAJY..."
        }
        ```
*   **Permissions:** Public / None
*   **Possible Errors:**
    *   `500 Internal Server Error`: Captcha generation engine failed.

### 1.3 User Login
*   **Endpoint:** `POST /api/admin/auth/login`
*   **Method:** `POST`
*   **Description:** Authenticates user credentials and verifies the captcha challenge.
*   **Headers:** `X-CSRF-Token`
*   **Request Body:**
    ```json
    {
      "email": "admin@importease.com",
      "password": "Admin123456*",
      "captchaId": "c3ca9a7e-128a-4933-be72-a1b72cc5df8a",
      "captchaAnswer": "A7K92"
    }
    ```
*   **Response:**
    *   `200 OK` (Successful authentication, returns user metadata, permissions, and sets a session cookie `JSESSIONID`)
        ```json
        {
          "email": "admin@importease.com",
          "nombre": "Administrador General",
          "roles": ["SUPER_ADMIN"],
          "permisos": [
            "DASHBOARD:VIEW",
            "USERS:VIEW", "USERS:CREATE", "USERS:UPDATE", "USERS:BLOCK", "USERS:RESET_PASSWORD", "USERS:ASSIGN_ROLES",
            "ROLES:VIEW", "ROLES:UPDATE",
            "EXPEDIENTS:VIEW", "EXPEDIENTS:CHANGE_STATUS", "EXPEDIENTS:ADD_OBSERVATION", "EXPEDIENTS:DOWNLOAD_PDF",
            "DOCUMENTS:VIEW", "DOCUMENTS:APPROVE", "DOCUMENTS:OBSERVE", "DOCUMENTS:REJECT", "DOCUMENTS:DOWNLOAD",
            "RESTRICTIONS:VIEW", "RESTRICTIONS:CREATE", "RESTRICTIONS:UPDATE", "RESTRICTIONS:DISABLE",
            "ENTITIES:VIEW", "ENTITIES:CREATE", "ENTITIES:UPDATE",
            "SOURCES:VIEW", "SOURCES:CREATE", "SOURCES:UPDATE",
            "CATALOGS:VIEW", "CATALOGS:CREATE", "CATALOGS:UPDATE", "CATALOGS:IMPORT", "CATALOGS:EXPORT",
            "CONTENT:VIEW", "CONTENT:CREATE", "CONTENT:UPDATE", "CONTENT:PUBLISH",
            "AUDIT:VIEW", "AUDIT:EXPORT",
            "REPORTS:VIEW", "REPORTS:EXPORT",
            "CONFIG:VIEW", "CONFIG:UPDATE"
          ]
        }
        ```
*   **Permissions:** Public / None
*   **Possible Errors:**
    *   `400 Bad Request`: Captcha expired or empty fields.
    *   `401 Unauthorized`: Invalid password or wrong captcha answer.
    *   `403 Forbidden`: Credentials are correct, but the user is suspended or lacks administrative portal permissions (e.g. standard CLIENTE).
    *   `429 Too Many Requests`: Account temporarily locked after multiple failed attempts.

### 1.4 User Logout
*   **Endpoint:** `POST /api/admin/auth/logout`
*   **Method:** `POST`
*   **Description:** Invalidates the current user session.
*   **Request:** None
*   **Response:**
    *   `200 OK`
        ```json
        { "message": "Sesión cerrada correctamente" }
        ```
*   **Permissions:** Authenticated user session required.
*   **Possible Errors:**
    *   `401 Unauthorized`: Session already invalid or expired.

### 1.5 Request Password Reset
*   **Endpoint:** `POST /api/admin/auth/password-reset/request`
*   **Method:** `POST`
*   **Description:** Requests an access recovery code sent to the specified administrator email.
*   **Request Body:**
    ```json
    {
      "email": "administrador@importease.com"
    }
    ```
*   **Response:**
    *   `200 OK`
        ```json
        { "message": "Instrucciones de recuperación enviadas a su correo." }
        ```
*   **Permissions:** Public / None
*   **Possible Errors:**
    *   `400 Bad Request`: Invalid email format.
    *   `404 Not Found`: Email not registered.

---

## 📊 2. Dashboard Module (`Dashboard`)

### 2.1 General Dashboard Metrics
*   **Endpoint:** `GET /api/admin/dashboard`
*   **Method:** `GET`
*   **Description:** Obtains primary operational KPIs and general dashboard statistics.
*   **Request:** None
*   **Response:**
    *   `200 OK`
        ```json
        {
          "usuariosActivos": 142,
          "expedientesAbiertos": 48,
          "documentosPendientes": 12,
          "restriccionesActivas": 56,
          "alertas": 3,
          "eventosAuditoriaHoy": 124,
          "importacionesPorDia": [
            { "fecha": "2026-06-20", "cantidad": 12 },
            { "fecha": "2026-06-21", "cantidad": 15 },
            { "fecha": "2026-06-22", "cantidad": 8 }
          ],
          "importacionesAcumuladas": [
            { "fecha": "2026-06-20", "cantidad": 520 },
            { "fecha": "2026-06-21", "cantidad": 535 },
            { "fecha": "2026-06-22", "cantidad": 543 }
          ],
          "distribucionEstados": [
            { "estado": "Completadas", "cantidad": 512 },
            { "estado": "En revisión", "cantidad": 68 },
            { "estado": "En proceso", "cantidad": 32 },
            { "estado": "Rechazadas", "cantidad": 30 }
          ]
        }
        ```
*   **Permissions:** `DASHBOARD:VIEW`
*   **Possible Errors:**
    *   `401 Unauthorized`: Session expired.
    *   `403 Forbidden`: Missing required permissions.

### 2.2 System Health Status
*   **Endpoint:** `GET /api/admin/sistema/health`
*   **Method:** `GET`
*   **Description:** Returns the health check status of the database and web server.
*   **Request:** None
*   **Response:**
    *   `200 OK`
        ```json
        {
          "status": "UP",
          "components": {
            "db": { "status": "UP", "details": { "database": "PostgreSQL", "hello": 1 } },
            "diskSpace": { "status": "UP", "details": { "total": 499581333504, "free": 328014528512, "threshold": 10485760 } },
            "ping": { "status": "UP" }
          }
        }
        ```
*   **Permissions:** `CONFIG:VIEW` or Public
*   **Possible Errors:**
    *   `503 Service Unavailable`: One or more components are down (e.g. database disconnect).

### 2.3 Ping
*   **Endpoint:** `GET /api/admin/sistema/ping`
*   **Method:** `GET`
*   **Description:** Lightweight ping endpoint to check connection vitality.
*   **Request:** None
*   **Response:**
    *   `200 OK`
        ```json
        { "ping": "pong", "timestamp": 1782200785480 }
        ```
*   **Permissions:** Public / None
*   **Possible Errors:** None.

---

## 👥 3. Users Module (`Usuarios`)

### 3.1 List Users
*   **Endpoint:** `GET /api/admin/usuarios`
*   **Method:** `GET`
*   **Description:** Retrieve and filter a paginated list of users.
*   **Query Parameters:**
    *   `search` (Optional) - Match name, email, RUC, or DNI.
    *   `rol` (Optional) - Filter by user role.
    *   `estado` (Optional) - Filter by state (ACTIVO, BLOQUEADO, SUSPENDIDO).
*   **Response:**
    *   `200 OK`
        ```json
        [
          {
            "id": "USR-101",
            "nombres": "María",
            "apellidos": "González",
            "email": "maria.gonzalez@importease.com",
            "ruc": "20601234567",
            "telefono": "+51 987654321",
            "roles": "OPERADOR_ADUANERO",
            "estado": "ACTIVO",
            "fechaCreacion": "2025-01-15T10:30:00Z",
            "ultimoAcceso": "2026-06-22T19:05:12Z"
          }
        ]
        ```
*   **Permissions:** `USERS:VIEW`
*   **Possible Errors:**
    *   `401 Unauthorized`: Session expired.

### 3.2 Create User
*   **Endpoint:** `POST /api/admin/usuarios`
*   **Method:** `POST`
*   **Description:** Create a new administrative or standard user.
*   **Request Body:**
    ```json
    {
      "nombres": "Ana",
      "apellidos": "Martínez",
      "email": "ana.martinez@importease.com",
      "ruc": "20709876543",
      "telefono": "+51 912345678",
      "roles": "REVISOR_DOCUMENTAL",
      "estado": "ACTIVO"
    }
    ```
*   **Response:**
    *   `201 Created`
        ```json
        {
          "id": "USR-102",
          "nombres": "Ana",
          "apellidos": "Martínez",
          "email": "ana.martinez@importease.com",
          "roles": "REVISOR_DOCUMENTAL",
          "estado": "ACTIVO",
          "passwordTemporal": "Temp*98765"
        }
        ```
*   **Permissions:** `USERS:CREATE`
*   **Possible Errors:**
    *   `400 Bad Request`: Email already exists, or invalid input parameters.

### 3.3 Update User
*   **Endpoint:** `PUT /api/admin/usuarios/{id}`
*   **Method:** `PUT`
*   **Description:** Edit the profile parameters of an existing user.
*   **Request Body:**
    ```json
    {
      "nombres": "Ana María",
      "apellidos": "Martínez L.",
      "telefono": "+51 999888777",
      "roles": "REVISOR_DOCUMENTAL"
    }
    ```
*   **Response:**
    *   `200 OK`
        ```json
        {
          "id": "USR-102",
          "nombres": "Ana María",
          "apellidos": "Martínez L.",
          "email": "ana.martinez@importease.com",
          "roles": "REVISOR_DOCUMENTAL",
          "estado": "ACTIVO"
        }
        ```
*   **Permissions:** `USERS:UPDATE`
*   **Possible Errors:**
    *   `404 Not Found`: User ID not found.

### 3.4 Patch User Status (Block/Activate)
*   **Endpoint:** `PATCH /api/admin/usuarios/{id}/estado`
*   **Method:** `PATCH`
*   **Description:** Changes the state status of a user (e.g. block/suspend).
*   **Request Body:**
    ```json
    {
      "estado": "BLOQUEADO"
    }
    ```
*   **Response:**
    *   `200 OK`
        ```json
        {
          "id": "USR-102",
          "estado": "BLOQUEADO"
        }
        ```
*   **Permissions:** `USERS:BLOCK`
*   **Possible Errors:**
    *   `400 Bad Request`: Invalid state status value.
    *   `404 Not Found`: User ID not found.

### 3.5 Reset User Password
*   **Endpoint:** `POST /api/admin/usuarios/{id}/reset-password`
*   **Method:** `POST`
*   **Description:** Formulates a temporary password override for the selected user.
*   **Request:** None
*   **Response:**
    *   `200 OK`
        ```json
        {
          "id": "USR-102",
          "tempPassword": "Reset*123456"
        }
        ```
*   **Permissions:** `USERS:RESET_PASSWORD`
*   **Possible Errors:**
    *   `404 Not Found`: User ID not found.

### 3.6 Get User Session Activity
*   **Endpoint:** `GET /api/admin/usuarios/{id}/actividad`
*   **Method:** `GET`
*   **Description:** Fetches auditing trail and access records specific to the target user.
*   **Response:**
    *   `200 OK`
        ```json
        [
          {
            "fecha": "2026-06-22T19:05:12Z",
            "accion": "Inicio de Sesión",
            "modulo": "Usuarios",
            "ip": "187.189.45.23",
            "resultado": "Éxito"
          }
        ]
        ```
*   **Permissions:** `USERS:VIEW`
*   **Possible Errors:**
    *   `404 Not Found`: User ID not found.

---

## 🔐 4. Roles & Permissions Module (`Roles`)

### 4.1 List Roles and Permissions
*   **Endpoint:** `GET /api/admin/roles`
*   **Method:** `GET`
*   **Description:** Retrieves all role objects along with their mapped scope permissions.
*   **Response:**
    *   `200 OK`
        ```json
        [
          {
            "rol": "OPERADOR_ADUANERO",
            "descripcion": "Gestión operativa de expedientes de importación",
            "permisos": ["DASHBOARD:VIEW", "EXPEDIENTS:VIEW", "EXPEDIENTS:CHANGE_STATUS"],
            "editable": true
          }
        ]
        ```
*   **Permissions:** `ROLES:VIEW`
*   **Possible Errors:** None.

### 4.2 Update Role Permissions
*   **Endpoint:** `PUT /api/admin/roles/{rol}/permisos`
*   **Method:** `PUT`
*   **Description:** Re-maps the permission list assigned to an editable role.
*   **Request Body:**
    ```json
    {
      "permisos": [
        "DASHBOARD:VIEW",
        "EXPEDIENTS:VIEW",
        "EXPEDIENTS:CHANGE_STATUS",
        "EXPEDIENTS:ADD_OBSERVATION"
      ]
    }
    ```
*   **Response:**
    *   `200 OK`
        ```json
        {
          "rol": "OPERADOR_ADUANERO",
          "permisos": ["DASHBOARD:VIEW", "EXPEDIENTS:VIEW", "EXPEDIENTS:CHANGE_STATUS", "EXPEDIENTS:ADD_OBSERVATION"]
        }
        ```
*   **Permissions:** `ROLES:UPDATE`
*   **Possible Errors:**
    *   `400 Bad Request`: Editing a protected role (e.g. `SUPER_ADMIN`), or passing invalid permissions.
    *   `404 Not Found`: Role name not found.

---

## 📦 5. Import Folders Module (`Expedientes`)

### 5.1 List Import Expedientes
*   **Endpoint:** `GET /api/admin/expedientes`
*   **Method:** `GET`
*   **Description:** Get all import dossiers initiated by web users.
*   **Query Parameters:**
    *   `search` (Optional) - Query by product name or code.
    *   `estado` (Optional) - Filter by state (PENDIENTE_DOCUMENTOS, EN_REVISION, OBSERVADO, APROBADO).
*   **Response:**
    *   `200 OK`
        ```json
        [
          {
            "id": "IMP-2025-0198",
            "producto": "Medicamentos Oncológicos",
            "usuario": "FarmaSalud S.A.C.",
            "ruc": "20501294812",
            "partidaSugerida": "3004.90.29.00",
            "estado": "EN_REVISION",
            "riesgo": "Restringido",
            "costoEstimado": 45000.0,
            "fecha": "2026-06-22",
            "progreso": 0.65
          }
        ]
        ```
*   **Permissions:** `EXPEDIENTS:VIEW`
*   **Possible Errors:** None.

### 5.2 Get Expediente Detail
*   **Endpoint:** `GET /api/admin/expedientes/{id}`
*   **Method:** `GET`
*   **Description:** Fetches all details, historical observations, and related documents.
*   **Response:**
    *   `200 OK`
        ```json
        {
          "id": "IMP-2025-0198",
          "producto": "Medicamentos Oncológicos",
          "usuario": "FarmaSalud S.A.C.",
          "estado": "EN_REVISION",
          "partidaSugerida": "3004.90.29.00",
          "riesgo": "Restringido",
          "observaciones": [
            { "fecha": "2026-06-22T10:00:00Z", "autor": "Juan Pérez", "texto": "Revisando documentos sectoriales." }
          ],
          "documentos": [
            { "id": "DOC-5542", "tipo": "Certificado de Origen", "estado": "APROBADO" }
          ]
        }
        ```
*   **Permissions:** `EXPEDIENTS:VIEW`
*   **Possible Errors:**
    *   `404 Not Found`: Expediente ID not found.

### 5.3 Patch Expediente State
*   **Endpoint:** `PATCH /api/admin/expedientes/{id}/estado`
*   **Method:** `PATCH`
*   **Description:** Transition the folder state in the approval flow workflow.
*   **Request Body:**
    ```json
    {
      "estado": "APROBADO"
    }
    ```
*   **Response:**
    *   `200 OK`
        ```json
        {
          "id": "IMP-2025-0198",
          "estado": "APROBADO"
        }
        ```
*   **Permissions:** `EXPEDIENTS:CHANGE_STATUS`
*   **Possible Errors:**
    *   `400 Bad Request`: Invalid transition (e.g. BORRADOR directly to APROBADO without documents).

### 5.4 Add Observation to Expediente
*   **Endpoint:** `POST /api/admin/expedientes/{id}/observaciones`
*   **Method:** `POST`
*   **Description:** Post an audit comment or request for rectifications inside the folder log.
*   **Request Body:**
    ```json
    {
      "observacion": "El documento sectorial de DIGEMID expira en menos de 30 días."
    }
    ```
*   **Response:**
    *   `201 Created`
        ```json
        {
          "id": "IMP-2025-0198",
          "observacion": {
            "fecha": "2026-06-23T08:12:41Z",
            "autor": "Administrador",
            "texto": "El documento sectorial de DIGEMID expira en menos de 30 días."
          }
        }
        ```
*   **Permissions:** `EXPEDIENTS:ADD_OBSERVATION`
*   **Possible Errors:**
    *   `400 Bad Request`: Empty observation content.

### 5.5 Download Expediente PDF Report
*   **Endpoint:** `GET /api/admin/expedientes/{id}/pdf`
*   **Method:** `GET`
*   **Description:** Stream download a compiled administrative review PDF summary file.
*   **Request:** None
*   **Response:** `200 OK` (binary stream, Content-Type: `application/pdf`)
*   **Permissions:** `EXPEDIENTS:DOWNLOAD_PDF`
*   **Possible Errors:**
    *   `404 Not Found`: Expediente ID not found.

---

## 📄 6. Documents Module (`Documentos`)

### 6.1 List Documents
*   **Endpoint:** `GET /api/admin/documentos`
*   **Method:** `GET`
*   **Description:** Get all dossier attachments.
*   **Query Parameters:**
    *   `expedienteId` (Optional) - Filter by parent folder.
    *   `estado` (Optional) - Filter by document state (PENDIENTE, CARGADO, APROBADO, RECHAZADO).
*   **Response:**
    *   `200 OK`
        ```json
        [
          {
            "id": "DOC-5542",
            "expedienteId": "IMP-2025-0198",
            "tipo": "Factura Comercial",
            "nombreArchivo": "factura_1283.pdf",
            "estado": "EN_REVISION",
            "fechaCarga": "2026-06-22"
          }
        ]
        ```
*   **Permissions:** `DOCUMENTS:VIEW`

### 6.2 Get Document Metadata Detail
*   **Endpoint:** `GET /api/admin/documentos/{id}`
*   **Method:** `GET`
*   **Description:** Retrieves specific details and audit logs of an uploaded file.
*   **Response:**
    *   `200 OK`
        ```json
        {
          "id": "DOC-5542",
          "tipo": "Factura Comercial",
          "nombreArchivo": "factura_1283.pdf",
          "estado": "EN_REVISION",
          "observacion": ""
        }
        ```
*   **Permissions:** `DOCUMENTS:VIEW`

### 6.3 Approve Document
*   **Endpoint:** `PATCH /api/admin/documentos/{id}/aprobar`
*   **Method:** `PATCH`
*   **Description:** Approve the document validation.
*   **Request:** None
*   **Response:**
    *   `200 OK`
        ```json
        {
          "id": "DOC-5542",
          "estado": "APROBADO"
        }
        ```
*   **Permissions:** `DOCUMENTS:APPROVE`

### 6.4 Observe Document
*   **Endpoint:** `PATCH /api/admin/documentos/{id}/observar`
*   **Method:** `PATCH`
*   **Description:** Set the document as observed (requiring changes) with notes.
*   **Request Body:**
    ```json
    {
      "observacion": "El sello del emisor no es legible en el margen inferior."
    }
    ```
*   **Response:**
    *   `200 OK`
        ```json
        {
          "id": "DOC-5542",
          "estado": "OBSERVADO",
          "observacion": "El sello del emisor no es legible en el margen inferior."
        }
        ```
*   **Permissions:** `DOCUMENTS:OBSERVE`
*   **Possible Errors:**
    *   `400 Bad Request`: Missing mandatory 'observacion' comment.

### 6.5 Reject Document
*   **Endpoint:** `PATCH /api/admin/documentos/{id}/rechazar`
*   **Method:** `PATCH`
*   **Description:** Reject the document attachment.
*   **Request Body:**
    ```json
    {
      "observacion": "La factura comercial no corresponde con el importador."
    }
    ```
*   **Response:**
    *   `200 OK`
        ```json
        {
          "id": "DOC-5542",
          "estado": "RECHAZADO",
          "observacion": "La factura comercial no corresponde con el importador."
        }
        ```
*   **Permissions:** `DOCUMENTS:REJECT`
*   **Possible Errors:**
    *   `400 Bad Request`: Missing mandatory rejection reason.

### 6.6 Download Document File
*   **Endpoint:** `GET /api/admin/documentos/{id}/download`
*   **Method:** `GET`
*   **Description:** Downloads the actual binary file uploaded by the client.
*   **Request:** None
*   **Response:** `200 OK` (octet-stream / pdf)
*   **Permissions:** `DOCUMENTS:DOWNLOAD`

---

## 🛡️ 7. Restrictions Module (`Restricciones`)

### 7.1 List Restrictions
*   **Endpoint:** `GET /api/admin/restricciones`
*   **Method:** `GET`
*   **Description:** Retrieve the list of active restrictions and custom rules.
*   **Response:**
    *   `200 OK`
        ```json
        [
          {
            "id": "RST-001",
            "hsCode": "3004.90.29.00",
            "descripcion": "Medicamentos para uso humano que requieren registro sanitario.",
            "entidad": "DIGEMID",
            "tipo": "Revisión",
            "estado": "Activo",
            "baseNormativa": "Ley General de Salud N° 26842",
            "fuente": "VUCE",
            "observacion": "Verificar fechas de vigencia."
          }
        ]
        ```
*   **Permissions:** `RESTRICTIONS:VIEW`

### 7.2 Create Restriction Rule
*   **Endpoint:** `POST /api/admin/restricciones`
*   **Method:** `POST`
*   **Description:** Add a new customs restriction rule.
*   **Request Body:**
    ```json
    {
      "hsCode": "0207.14.00.00",
      "descripcion": "Carne de aves fresca, refrigerada o congelada.",
      "entidad": "SENASA",
      "tipo": "Revisión",
      "estado": "Activo",
      "baseNormativa": "R.D. 0012-2024-SENASA",
      "fuente": "VUCE",
      "observacion": "Certificado sanitario oficial exigido."
    }
    ```
*   **Response:**
    *   `201 Created`
        ```json
        { "id": "RST-057", "hsCode": "0207.14.00.00", "estado": "Activo" }
        ```
*   **Permissions:** `RESTRICTIONS:CREATE`
*   **Possible Errors:**
    *   `400 Bad Request`: HS code format incorrect or blank fields.

### 7.3 Update Restriction
*   **Endpoint:** `PUT /api/admin/restricciones/{id}`
*   **Method:** `PUT`
*   **Description:** Modifies an existing restriction configuration.
*   **Request Body:**
    ```json
    {
      "descripcion": "Carne de aves modificada",
      "baseNormativa": "Nuevas directivas 2026"
    }
    ```
*   **Response:**
    *   `200 OK`
        ```json
        { "id": "RST-057", "descripcion": "Carne de aves modificada" }
        ```
*   **Permissions:** `RESTRICTIONS:UPDATE`

### 7.4 Change Restriction State
*   **Endpoint:** `PATCH /api/admin/restricciones/{id}/estado`
*   **Method:** `PATCH`
*   **Description:** Changes state status (e.g. Disable/Inactivate).
*   **Request Body:**
    ```json
    {
      "estado": "Inactivo"
    }
    ```
*   **Response:**
    *   `200 OK`
        ```json
        { "id": "RST-057", "estado": "Inactivo" }
        ```
*   **Permissions:** `RESTRICTIONS:DISABLE`

---

## 🏛️ 8. Competent Entities Module (`Entidades`)

### 8.1 List Entities
*   **Endpoint:** `GET /api/admin/entidades`
*   **Method:** `GET`
*   **Description:** List all registered regulator agencies.
*   **Response:**
    *   `200 OK`
        ```json
        [
          {
            "id": "ENT-DIGEMID",
            "sigla": "DIGEMID",
            "nombre": "Dirección General de Medicamentos, Insumos y Drogas",
            "descripcion": "Regulador de productos farmacéuticos.",
            "tipo": "Salud",
            "webOficial": "https://www.digemid.minsa.gob.pe",
            "contacto": "consultas@digemid.gob.pe",
            "estado": "Activo"
          }
        ]
        ```
*   **Permissions:** `ENTITIES:VIEW`

### 8.2 Create Entity
*   **Endpoint:** `POST /api/admin/entidades`
*   **Method:** `POST`
*   **Request Body:**
    ```json
    {
      "sigla": "SANIPES",
      "nombre": "Organismo Nacional de Sanidad Pesquera",
      "descripcion": "Regula la sanidad pesquera y acuícola.",
      "tipo": "Pesca",
      "webOficial": "https://www.sanipes.gob.pe",
      "contacto": "info@sanipes.gob.pe",
      "estado": "Activo"
    }
    ```
*   **Response:**
    *   `201 Created`
        ```json
        { "id": "ENT-SANIPES", "sigla": "SANIPES" }
        ```
*   **Permissions:** `ENTITIES:CREATE`

### 8.3 Update Entity
*   **Endpoint:** `PUT /api/admin/entidades/{id}`
*   **Method:** `PUT`
*   **Request Body:**
    ```json
    {
      "contacto": "nuevocontacto@sanipes.gob.pe"
    }
    ```
*   **Response:**
    *   `200 OK`
        ```json
        { "id": "ENT-SANIPES", "contacto": "nuevocontacto@sanipes.gob.pe" }
        ```
*   **Permissions:** `ENTITIES:UPDATE`

---

## 🌐 9. Official Sources Module (`Fuentes`)

### 9.1 List Sources
*   **Endpoint:** `GET /api/admin/fuentes`
*   **Method:** `GET`
*   **Description:** Get all legal information sources.
*   **Response:**
    *   `200 OK`
        ```json
        [
          {
            "id": "SRC-SUNAT",
            "nombre": "SUNAT Aduanas",
            "entidad": "SUNAT",
            "url": "https://www.sunat.gob.pe",
            "tipoFuente": "Gubernamental",
            "confiabilidad": "Alta",
            "estado": "Activo",
            "fechaActualizacion": "2026-06-20T12:00:00Z"
          }
        ]
        ```
*   **Permissions:** `SOURCES:VIEW`

### 9.2 Create Source
*   **Endpoint:** `POST /api/admin/fuentes`
*   **Method:** `POST`
*   **Request Body:**
    ```json
    {
      "nombre": "VUCE Portal",
      "entidad": "MINCETUR",
      "url": "https://www.vuce.gob.pe",
      "tipoFuente": "Plataforma Nacional",
      "confiabilidad": "Alta",
      "estado": "Activo"
    }
    ```
*   **Response:**
    *   `201 Created`
        ```json
        { "id": "SRC-VUCE", "nombre": "VUCE Portal" }
        ```
*   **Permissions:** `SOURCES:CREATE`

### 9.3 Update Source
*   **Endpoint:** `PUT /api/admin/fuentes/{id}`
*   **Method:** `PUT`
*   **Request Body:**
    ```json
    {
      "url": "https://nuevaurl.vuce.gob.pe"
    }
    ```
*   **Response:**
    *   `200 OK`
        ```json
        { "id": "SRC-VUCE", "url": "https://nuevaurl.vuce.gob.pe" }
        ```
*   **Permissions:** `SOURCES:UPDATE`

---

## 📖 10. HS Codes & Catalogs Module (`Catálogos`)

### 10.1 List HS Codes
*   **Endpoint:** `GET /api/admin/catalogos`
*   **Method:** `GET`
*   **Description:** Retrieve arancelary custom HS codes.
*   **Response:**
    *   `200 OK`
        ```json
        [
          {
            "id": "8471.30.00.00",
            "codigo": "8471.30.00.00",
            "descripcion": "Máquinas automáticas para procesamiento de datos y sus unidades...",
            "igv": "18%",
            "adValorem": "5%",
            "ipm": "0%",
            "isc": "-",
            "tlc": "Perú",
            "estado": "Activo",
            "capitulo": "84 - Reactores, calderas, ...",
            "partidaCuatroDigitos": "8471",
            "unidadMedida": "u - Unidad",
            "notasInternas": "Uso interno. Información visible solo para usuarios."
          }
        ]
        ```
*   **Permissions:** `CATALOGS:VIEW`

### 10.2 Create HS Code
*   **Endpoint:** `POST /api/admin/catalogos`
*   **Method:** `POST`
*   **Request Body:**
    ```json
    {
      "codigo": "8471.41.00.00",
      "descripcion": "Máquinas automáticas para procesamiento de datos...",
      "igv": "18%",
      "adValorem": "5%",
      "ipm": "0%",
      "isc": "-",
      "tlc": "México",
      "estado": "Activo"
    }
    ```
*   **Response:**
    *   `201 Created`
        ```json
        { "codigo": "8471.41.00.00", "descripcion": "Máquinas automáticas..." }
        ```
*   **Permissions:** `CATALOGS:CREATE`

### 10.3 Update HS Code
*   **Endpoint:** `PUT /api/admin/catalogos/{id}`
*   **Method:** `PUT`
*   **Request Body:**
    ```json
    {
      "descripcion": "Descripción rectificada de la partida",
      "adValorem": "4%",
      "notasInternas": "Actualización arancelaria 2026"
    }
    ```
*   **Response:**
    *   `200 OK`
        ```json
        { "codigo": "8471.30.00.00", "adValorem": "4%" }
        ```
*   **Permissions:** `CATALOGS:UPDATE`

### 10.4 Import Catalogs CSV
*   **Endpoint:** `POST /api/admin/catalogos/importar`
*   **Method:** `POST`
*   **Description:** Uploads a CSV file to bulk import arancelary catalog data.
*   **Request Content-Type:** `multipart/form-data`
*   **Request Body:** Binary CSV file parameter `file`.
*   **Response:**
    *   `200 OK`
        ```json
        {
          "status": "success",
          "registrosImportados": 1284,
          "errores": []
        }
        ```
*   **Permissions:** `CATALOGS:IMPORT`
*   **Possible Errors:**
    *   `400 Bad Request`: Incorrect headers, or malformed CSV format.

### 10.5 Export Catalogs CSV
*   **Endpoint:** `GET /api/admin/catalogos/exportar`
*   **Method:** `GET`
*   **Description:** Stream download the full catalog database in CSV format.
*   **Response:** `200 OK` (text/csv file download)
*   **Permissions:** `CATALOGS:EXPORT`

---

## 🌐 11. Web Content Module (`Contenido`)

### 11.1 List Web Guides
*   **Endpoint:** `GET /api/admin/contenido/guias`
*   **Method:** `GET`
*   **Response:**
    *   `200 OK`
        ```json
        [
          {
            "id": "GD-001",
            "titulo": "¿Cómo iniciar una importación?",
            "categoria": "Primeros pasos",
            "estado": "Publicado",
            "autor": "María González",
            "actualizacion": "2025-05-19T10:24:00Z",
            "contenido": "# 1. Antes de comenzar..."
          }
        ]
        ```
*   **Permissions:** `CONTENT:VIEW`

### 11.2 Create Web Guide
*   **Endpoint:** `POST /api/admin/contenido/guias`
*   **Method:** `POST`
*   **Request Body:**
    ```json
    {
      "titulo": "Requisitos para importar",
      "categoria": "Requisitos",
      "estado": "Borrador",
      "contenido": "# Requisitos Obligatorios..."
    }
    ```
*   **Response:**
    *   `201 Created`
        ```json
        { "id": "GD-002", "titulo": "Requisitos para importar" }
        ```
*   **Permissions:** `CONTENT:CREATE`

### 11.3 Update Web Guide
*   **Endpoint:** `PUT /api/admin/contenido/guias/{id}`
*   **Method:** `PUT`
*   **Request Body:**
    ```json
    {
      "contenido": "# Requisitos Obligatorios Actualizados..."
    }
    ```
*   **Response:**
    *   `200 OK`
        ```json
        { "id": "GD-002", "contenido": "# Requisitos Obligatorios Actualizados..." }
        ```
*   **Permissions:** `CONTENT:CREATE`

### 11.4 Publish Web Guide Toggle
*   **Endpoint:** `PATCH /api/admin/contenido/guias/{id}/publicar`
*   **Method:** `PATCH`
*   **Request Body:**
    ```json
    {
      "publicado": true
    }
    ```
*   **Response:**
    *   `200 OK`
        ```json
        { "id": "GD-002", "estado": "Publicado" }
        ```
*   **Permissions:** `CONTENT:PUBLISH`

### 11.5 List FAQs
*   **Endpoint:** `GET /api/admin/contenido/faqs`
*   **Method:** `GET`
*   **Response:**
    *   `200 OK`
        ```json
        [
          {
            "id": "FAQ-001",
            "pregunta": "¿Qué es un HS Code?",
            "respuesta": "Un HS Code es la codificación arancelaria...",
            "categoria": "Aranceles",
            "estado": "Activo"
          }
        ]
        ```
*   **Permissions:** `CONTENT:VIEW`

### 11.6 Create FAQ
*   **Endpoint:** `POST /api/admin/contenido/faqs`
*   **Method:** `POST`
*   **Request Body:**
    ```json
    {
      "pregunta": "¿Qué es un Incoterm?",
      "respuesta": "Los incoterms son términos comerciales...",
      "categoria": "Conceptos",
      "estado": "Activo"
    }
    ```
*   **Response:**
    *   `201 Created`
        ```json
        { "id": "FAQ-002", "pregunta": "¿Qué es un Incoterm?" }
        ```
*   **Permissions:** `CONTENT:CREATE`

### 11.7 Update FAQ
*   **Endpoint:** `PUT /api/admin/contenido/faqs/{id}`
*   **Method:** `PUT`
*   **Request Body:**
    ```json
    {
      "respuesta": "Actualización sobre los Incoterms 2020."
    }
    ```
*   **Response:**
    *   `200 OK`
        ```json
        { "id": "FAQ-002", "respuesta": "Actualización sobre los Incoterms 2020." }
        ```
*   **Permissions:** `CONTENT:CREATE`

### 11.8 List Glossary Terms
*   **Endpoint:** `GET /api/admin/contenido/glosario`
*   **Method:** `GET`
*   **Response:**
    *   `200 OK`
        ```json
        [
          {
            "id": "GLO-001",
            "termino": "Ad Valorem",
            "definicion": "Impuesto general al valor de la mercancía.",
            "categoria": "Tributos"
          }
        ]
        ```
*   **Permissions:** `CONTENT:VIEW`

### 11.9 Create Glossary Term
*   **Endpoint:** `POST /api/admin/contenido/glosario`
*   **Method:** `POST`
*   **Request Body:**
    ```json
    {
      "termino": "FOB",
      "definicion": "Free on Board. Incoterm marítimo.",
      "categoria": "Incoterms"
    }
    ```
*   **Response:**
    *   `201 Created`
        ```json
        { "id": "GLO-002", "termino": "FOB" }
        ```
*   **Permissions:** `CONTENT:CREATE`

### 11.10 Update Glossary Term
*   **Endpoint:** `PUT /api/admin/contenido/glosario/{id}`
*   **Method:** `PUT`
*   **Request Body:**
    ```json
    {
      "definicion": "Free on Board. Modificado."
    }
    ```
*   **Response:**
    *   `200 OK`
        ```json
        { "id": "GLO-002", "definicion": "Free on Board. Modificado." }
        ```
*   **Permissions:** `CONTENT:CREATE`

---

## 📜 12. Auditing Logs Module (`Auditoría`)

### 12.1 List Audit Log Logs
*   **Endpoint:** `GET /api/admin/auditoria`
*   **Method:** `GET`
*   **Description:** Retrieve security audit logs of activities.
*   **Query Parameters:**
    *   `search` (Optional) - Query search term.
    *   `modulo` (Optional) - Filter by target module.
    *   `usuario` (Optional) - Filter by actor username.
    *   `nivel` (Optional) - Filter by log level (Info, Advertencia, Fallo).
*   **Response:**
    *   `200 OK`
        ```json
        [
          {
            "fecha": "2026-06-23T10:24:15Z",
            "modulo": "Importaciones",
            "evento": "Creado importación IMP-2025-0198",
            "usuario": "María González",
            "ip": "187.189.45.23",
            "resultado": "Éxito"
          }
        ]
        ```
*   **Permissions:** `AUDIT:VIEW`

### 12.2 Export Audit CSV
*   **Endpoint:** `GET /api/admin/auditoria/exportar`
*   **Method:** `GET`
*   **Description:** Stream download the filtered audit history in CSV format.
*   **Response:** `200 OK` (text/csv file download)
*   **Permissions:** `AUDIT:EXPORT`

---

## 📊 13. Reports Module (`Reportes`)

### 13.1 Export Report Data File
*   **Endpoint:** `GET /api/admin/reportes/exportar`
*   **Method:** `GET`
*   **Description:** Triggers generation and starts download of a compiled XLSX or PDF report file.
*   **Query Parameters:**
    *   `tipo` (Mandatory) - Report topic (usuarios, expedientes, documentos, restricciones, auditoria).
    *   `formato` (Mandatory) - Format type (PDF, CSV).
    *   `fechaInicio` (Optional) - YYYY-MM-DD.
    *   `fechaFin` (Optional) - YYYY-MM-DD.
*   **Response:** `200 OK` (binary application/octet-stream download)
*   **Permissions:** `REPORTS:EXPORT`
*   **Possible Errors:**
    *   `400 Bad Request`: Missing mandatory parameters.

---

## ⚙️ 14. Configuration Module (`Configuración`)

### 14.1 Get Server Settings
*   **Endpoint:** `GET /api/admin/configuracion`
*   **Method:** `GET`
*   **Description:** Returns operational server limits and connection timeout values.
*   **Response:**
    *   `200 OK`
        ```json
        {
          "appMode": "PROD",
          "apiBaseUrl": "http://localhost:8082/Importease",
          "sessionTimeoutMinutes": 15,
          "appVersion": "1.0.0"
        }
        ```
*   **Permissions:** `CONFIG:VIEW`

### 14.2 Save Server Settings
*   **Endpoint:** `PUT /api/admin/configuracion`
*   **Method:** `PUT`
*   **Description:** Applies server timeout limits and config variables.
*   **Request Body:**
    ```json
    {
      "sessionTimeoutMinutes": 30
    }
    ```
*   **Response:**
    *   `200 OK`
        ```json
        {
          "sessionTimeoutMinutes": 30
        }
        ```
*   **Permissions:** `CONFIG:UPDATE`
*   **Possible Errors:**
    *   `400 Bad Request`: Invalid parameter values.
