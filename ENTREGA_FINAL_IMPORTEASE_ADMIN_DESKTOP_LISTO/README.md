# ImportEase Admin Desktop

ImportEase Admin Desktop es la aplicación de escritorio administrativa desarrollada en JavaFX para gestionar el flujo de importaciones, revisión documental, configuración de entidades, restricciones aduaneras y auditoría.

---

## 📋 1. Requisitos del Sistema

*   **Java Development Kit (JDK):** Versión 17 o superior.
*   **Apache Maven:** Versión 3.8 o superior.
*   **Sistema Operativo:** Windows, macOS o Linux.

---

## 🛠️ 2. Estructura del Proyecto

El proyecto sigue una arquitectura limpia para separar la UI de la lógica de negocio y del cliente API REST:

```text
src/main/java/com/importease/admin/
├── App.java                   # Punto de entrada de la aplicación JavaFX
├── config/
│   └── AppConfig.java         # Cargador de propiedades y entorno
├── api/
│   ├── ApiClient.java         # Conector HTTP/REST centralizado
│   ├── ApiException.java      # Manejador de excepciones HTTP
│   └── ApiResponse.java       # Formateador de respuestas JSON
├── security/
│   └── AuthSession.java       # Manejo de la sesión y los permisos de usuario logueado
├── service/                   # Servicios lógicos (Interfaces e Implementaciones)
│   ├── ServiceRegistry.java   # Registrador dinámico según el modo DEV/PROD
│   └── impl/
│       ├── dev/               # Implementaciones locales en memoria y JSON (Modo DEV)
│       └── api/               # Implementaciones que consumen la API REST (Modo PROD)
├── ui/                        # Capa gráfica (Views y Componentes)
│   ├── LoginView.java         # Vista del Login con Captcha
│   ├── MainShell.java         # Contenedor principal con sidebar
│   ├── Ui.java                # Factoría de componentes reutilizables
│   └── modules/               # Controladores de cada módulo
└── util/
    ├── FxTasks.java           # Ejecución de tareas asíncronas
    └── JsonUtil.java          # Analizador JSON
```

> **Nota de Arquitectura:** La capa de UI (dentro de `ui/`) nunca accede directamente a `MockDatabase` ni a `ApiClient`. Toda comunicación se realiza a través de las abstracciones registradas en `ServiceRegistry`, asegurando un desacople total.

---

## ⚙️ 3. Configuración de Modos (DEV / PROD)

La aplicación puede ejecutarse en dos modos configurables en el archivo `src/main/resources/application.properties`:

```properties
app.mode=DEV
api.baseUrl=http://localhost:8082/Importease
app.name=ImportEase Admin Desktop
app.version=1.0.0
```

### Modo `DEV` (Desarrollo Local/Offline)
*   **Comportamiento:** No requiere conexión al backend web.
*   **Almacenamiento:** Utiliza `MockDatabase` local en memoria para todas las operaciones (CRUD de usuarios, documentos, expedientes, etc.).
*   **Seguridad:** Valida las credenciales y el captcha renderizado en tiempo real.

### Modo `PROD` (Producción)
*   **Comportamiento:** Se conecta a la API REST del backend `Importease_Aduanero_Final` usando `ApiClient`.

---

## 🔐 4. Credenciales de Acceso

| Correo | Contraseña | Rol Asignado | Permisos / Capacidad |
| :--- | :--- | :--- | :--- |
| **admin@importease.com** | `Admin123456*` | `SUPER_ADMIN` | Control total, todos los módulos y permisos habilitados. |
| **administrador@importease.com** | `Admin123456*` | `ADMIN` | Administración operativa general de recursos. |
| **auditor@importease.com** | `Auditor123456*` | `AUDITOR` | Visualización del Dashboard, módulo de Auditoría y Reportes. |
| **contenido@importease.com** | `Contenido123456*` | `GESTOR_CONTENIDO` | Edición y publicación en el módulo de Contenido Web. |
| **documentos@importease.com** | `Documentos123456*` | `REVISOR_DOCUMENTAL` | Aprobación, observación y rechazo de documentos. |
| **catalogos@importease.com** | `Catalogos123456*` | `GESTOR_CATALOGOS` | Gestión de HS Codes e importación de catálogos arancelarios. |
| **operador@importease.com** | `Operador123456*` | `OPERADOR_ADUANERO` | Gestión y cambio de estados de expedientes de importación. |

*(Nota: un usuario con rol `CLIENTE` no tiene permisos para acceder al sistema administrativo).*

---

## 🚀 5. Compilación y Ejecución

La aplicación requiere la presencia de JavaFX y Maven para ejecutarse correctamente. Ejecuta los siguientes comandos desde la terminal:

### Compilar y Empaquetar
```bash
mvn clean compile package
```
Esto generará el artefacto compilado en la carpeta `target/`.

### Ejecutar la Aplicación
```bash
mvn javafx:run
```
*(También puedes usar el script `run-dev.cmd` en entornos Windows).*

---

## 📂 6. Reportes y Auditoría
Los reportes exportados en formato CSV se almacenan físicamente en el directorio local `./reports/`. El módulo de Auditoría rastrea cada evento generado por el usuario autenticado.
