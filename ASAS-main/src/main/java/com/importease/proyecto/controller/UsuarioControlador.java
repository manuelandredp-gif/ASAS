package com.importease.proyecto.controller;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import com.importease.proyecto.controller.login.LoginManejadorPeticion;
import com.importease.proyecto.dto.ActividadCuentaDTO;
import com.importease.proyecto.model.Usuario;
import com.importease.proyecto.model.UsuarioDTO;
import com.importease.proyecto.model.UsuarioSesion;
import com.importease.proyecto.repository.BorradorRepositorio;
import com.importease.proyecto.service.ContribuyenteServicio;
import com.importease.proyecto.service.ImportacionServicio;
import com.importease.proyecto.service.LoggerUtil;
import com.importease.proyecto.service.UsuarioServicio;
import com.importease.proyecto.service.login.PasswordResetServicio;
import com.importease.proyecto.service.login.SesionServicio;
import com.importease.proyecto.service.onboarding.OnboardingServicio;
import com.importease.proyecto.util.CsrfUtil;
import com.importease.proyecto.util.EmailMasker;
import com.importease.proyecto.util.JsonResponseWriter;
import com.importease.proyecto.util.RequestBodyParser;
import com.importease.proyecto.util.ServletRequestSupport;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.lang.reflect.Type;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@WebServlet("/api/usuario/*")
public class UsuarioControlador extends HttpServlet {
    private final UsuarioServicio usuarioServicio = new UsuarioServicio();
    private final ImportacionServicio importacionServicio = new ImportacionServicio();
    private final BorradorRepositorio borradorRepositorio = new BorradorRepositorio();
    private final OnboardingServicio onboardingServicio = new OnboardingServicio();
    private final ContribuyenteServicio contribuyenteServicio = new ContribuyenteServicio();
    private final Gson gson = new Gson();
    private final JsonResponseWriter jsonResponseWriter = new JsonResponseWriter(gson);
    private final RequestBodyParser requestBodyParser = new RequestBodyParser(gson);
    private final LoginManejadorPeticion loginManejadorPeticion = new LoginManejadorPeticion();
    private final PasswordResetServicio passwordResetService = new PasswordResetServicio();
    private final SesionServicio sesionServicio = new SesionServicio();

    private static String buildPublicBaseUrl(HttpServletRequest req) {
        String configured = firstNonEmpty(System.getenv("APP_PUBLIC_URL"), loadAppPublicUrl());
        if (configured != null) {
            return trimTrailingSlash(configured);
        }

        String host = req.getServerName();
        int port = req.getServerPort();
        String scheme = req.getScheme();
        boolean standardHttp = "http".equalsIgnoreCase(scheme) && port == 80;
        boolean standardHttps = "https".equalsIgnoreCase(scheme) && port == 443;
        String hostPort = standardHttp || standardHttps ? host : host + ":" + port;
        return scheme + "://" + hostPort;
    }

    private static String loadAppPublicUrl() {
        try (java.io.InputStream is = UsuarioControlador.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (is == null) return null;
            java.util.Properties p = new java.util.Properties();
            p.load(is);
            return sanitizeConfigured(p.getProperty("app.public.url"));
        } catch (Exception e) {
            return null;
        }
    }

    private static String sanitizeConfigured(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        if (trimmed.isEmpty() || trimmed.contains("${")) return null;
        return trimmed;
    }

    private static String firstNonEmpty(String a, String b) {
        String sa = sanitizeConfigured(a);
        if (sa != null) return sa;
        return sanitizeConfigured(b);
    }

    private static String trimTrailingSlash(String value) {
        if (value == null) return null;
        String out = value.trim();
        while (out.endsWith("/")) out = out.substring(0, out.length() - 1);
        return out;
    }

    private static String maskEmail(String email) {
        return EmailMasker.mask(email);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo();
        if (path == null) path = "";

        try {
            if ("/perfil".equals(path)) {
                Integer usuarioId = ServletRequestSupport.requireAuthenticatedUserId(req, resp, jsonResponseWriter);
                if (usuarioId != null) {
                    Usuario u = usuarioServicio.obtenerPorId(usuarioId);
                    if (u != null) {
                        jsonResponseWriter.write(resp, 200, new UsuarioDTO(u));
                    } else {
                        jsonResponseWriter.write(resp, 404, Map.of("error", "Usuario no encontrado"));
                    }
                }
            } else if ("/sesiones".equals(path)) {
                Integer usuarioId = ServletRequestSupport.requireAuthenticatedUserId(req, resp, jsonResponseWriter);
                if (usuarioId != null) {
                    HttpSession session = req.getSession(false);
                    String currentSessionId = session != null ? session.getId() : null;
                    List<UsuarioSesion> sesiones = sesionServicio.listarSesionesRecientes(usuarioId, currentSessionId);
                    jsonResponseWriter.write(resp, 200, Map.of("sesiones", sesiones));
                }
            } else if ("/onboarding/estado".equals(path)) {
                Integer usuarioId = ServletRequestSupport.requireAuthenticatedUserId(req, resp, jsonResponseWriter);
                if (usuarioId != null) {
                    Usuario usuario = usuarioServicio.obtenerPorId(usuarioId);
                    boolean onboardingVisto = usuario != null && usuario.isOnboardingVisto();
                    int totalImportaciones = importacionServicio.contarImportacionesPorUsuario(usuarioId);
                    boolean tieneImportaciones = totalImportaciones > 0;
                    boolean tieneImportacionActiva = importacionServicio.obtenerImportacionActiva(usuarioId) != null;
                    boolean tieneBorrador = borradorRepositorio.obtenerBorrador(usuarioId) != null;

                    Map<String, Object> estado = new LinkedHashMap<>();
                    estado.put("success", true);
                    estado.put("onboardingVisto", onboardingVisto);
                    estado.put("mostrarOnboarding", usuarioServicio.debeMostrarOnboarding(usuarioId));
                    estado.put("totalImportaciones", totalImportaciones);
                    estado.put("tieneImportaciones", tieneImportaciones);
                    estado.put("tieneImportacionActiva", tieneImportacionActiva);
                    estado.put("tieneBorrador", tieneBorrador);
                    estado.put("redirectUrl", req.getContextPath() + (onboardingVisto || tieneImportaciones || tieneImportacionActiva || tieneBorrador ? "/dashboard.jsp" : "/onboarding.jsp"));
                    jsonResponseWriter.write(resp, 200, estado);
                }
            } else if ("/onboarding/analizar".equals(path)) {
                Integer usuarioId = ServletRequestSupport.requireAuthenticatedUserId(req, resp, jsonResponseWriter);
                if (usuarioId != null) {
                    Map<String, Object> resultado = onboardingServicio.analizarProducto(usuarioId, req.getParameter("producto"));
                    jsonResponseWriter.write(resp, 200, resultado);
                }
            } else if ("/validarRuc".equals(path)) {
                String ruc = req.getParameter("ruc");
                if (ruc == null || ruc.isBlank()) {
                    jsonResponseWriter.write(resp, 400, Map.of("error", "RUC requerido"));
                    return;
                }
                Usuario usuario = contribuyenteServicio.validarRuc(ruc);
                if (usuario != null) {
                    jsonResponseWriter.write(resp, 200, usuario);
                } else {
                    jsonResponseWriter.write(resp, 404, Map.of("error", "RUC no encontrado"));
                }
            } else {
                jsonResponseWriter.write(resp, 404, Map.of("error", "Endpoint no encontrado"));
            }
        } catch (Exception e) {
            LoggerUtil.error("Error en doGet de UsuarioControlador", e);
            jsonResponseWriter.write(resp, 500, Map.of("error", "Error interno al procesar la solicitud."));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo();
        boolean isPublic = "/login".equals(path) || "/registro".equals(path) || "/recuperar".equals(path) || "/resetear".equals(path);
        if (!isPublic && !CsrfUtil.validateRequest(req, resp)) {
            return;
        }

        try {
            if ("/login".equals(path)) {
                loginManejadorPeticion.handle(req, resp);
                return;
            }

            if ("/logout".equals(path)) {
                sesionServicio.cerrarSesionActual(req, "LOGOUT");

                javax.servlet.http.Cookie cookieJSession = new javax.servlet.http.Cookie("JSESSIONID", "");
                cookieJSession.setPath(req.getContextPath() + "/");
                cookieJSession.setMaxAge(0);
                cookieJSession.setHttpOnly(true);
                resp.addCookie(cookieJSession);

                javax.servlet.http.Cookie cookieCsrf = new javax.servlet.http.Cookie("csrf_token", "");
                cookieCsrf.setPath(req.getContextPath() + "/");
                cookieCsrf.setMaxAge(0);
                resp.addCookie(cookieCsrf);

                resp.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
                resp.setHeader("Pragma", "no-cache");
                resp.setDateHeader("Expires", 0);

                jsonResponseWriter.write(resp, 200, Map.of("success", true));
                return;
            }

            if ("/onboarding/marcar-visto".equals(path)) {
                Integer usuarioId = ServletRequestSupport.requireAuthenticatedUserId(req, resp, jsonResponseWriter);
                if (usuarioId == null) {
                    return;
                }

                boolean ok = usuarioServicio.marcarOnboardingVisto(usuarioId);
                if (ok) {
                    HttpSession session = req.getSession(false);
                    if (session != null) {
                        session.setAttribute("usuarioOnboardingVisto", true);
                    }
                    com.importease.proyecto.service.AuditoriaServicio.registrar(usuarioId, "ONBOARDING_VISTO", "cuenta", usuarioId,
                            "Usuario marco el onboarding inicial como visto", req.getRemoteAddr(), req.getHeader("User-Agent"));
                }

                jsonResponseWriter.write(resp, 200, Map.of(
                        "success", ok,
                        "redirectUrl", req.getContextPath() + "/dashboard.jsp"
                ));
                return;
            }

            if ("/registro".equals(path)) {
                Usuario newUser;
                try {
                    newUser = requestBodyParser.read(req, Usuario.class);
                } catch (Exception parseError) {
                    jsonResponseWriter.write(resp, 400, Map.of("success", false, "mensaje", "JSON inválido para registro."));
                    return;
                }
                if (newUser == null) {
                    jsonResponseWriter.write(resp, 400, Map.of("success", false, "mensaje", "JSON inválido para registro."));
                    return;
                }
                if (newUser.getEmail() != null) {
                    newUser.setEmail(newUser.getEmail().trim().toLowerCase(Locale.ROOT));
                }
                newUser.setPerfil("IMPORTADOR_ESTANDAR");
                newUser.setBuenContribuyente(false);
                newUser.setRucValidado(false);
                newUser.setRucConfianza(0.0);

                StringBuilder outMensaje = new StringBuilder();
                boolean ok = usuarioServicio.registrarUsuario(newUser, outMensaje);
                if (ok) {
                    Usuario u = usuarioServicio.obtenerPorEmail(newUser.getEmail());
                    Integer uId = (u != null) ? u.getId() : null;
                    com.importease.proyecto.service.AuditoriaServicio.registrar(uId, "REGISTRO_USUARIO", "seguridad", null,
                            "Registro de nuevo usuario: " + maskEmail(newUser.getEmail()) + " con RUC " + newUser.getRuc() + " (" + newUser.getRazonSocial() + ")",
                            req.getRemoteAddr(), req.getHeader("User-Agent"));
                    jsonResponseWriter.write(resp, 200, Map.of("success", true));
                } else {
                    jsonResponseWriter.write(resp, 200, Map.of("success", false, "mensaje", outMensaje.toString()));
                }
                return;
            }

            if ("/recuperar".equals(path)) {
                Map<String, String> data;
                try {
                    data = readStringBody(req);
                } catch (IllegalArgumentException parseError) {
                    jsonResponseWriter.write(resp, 400, Map.of("success", false, "mensaje", "JSON inválido para recuperacion."));
                    return;
                }
                String email = data != null ? data.get("email") : null;

                try {
                    PasswordResetServicio.RecoveryRequestResult result = passwordResetService.requestRecovery(
                            email,
                            buildPublicBaseUrl(req),
                            req.getContextPath(),
                            req.getRemoteAddr(),
                            req.getHeader("User-Agent")
                    );
                    java.util.Map<String, Object> responseMap = new java.util.HashMap<>();
                    responseMap.put("success", result.isSuccess());
                    responseMap.put("mensaje", result.getMensaje());
                    jsonResponseWriter.write(resp, result.isRateLimited() ? 429 : 200, responseMap);
                } catch (Exception recoveryError) {
                    LoggerUtil.error("Fallo interno en solicitud de recuperacion", recoveryError);
                    jsonResponseWriter.write(resp, 200, Map.of(
                            "success", true,
                            "mensaje", "Si el correo existe, recibiras un enlace de recuperacion."
                    ));
                }
                return;
            }

            if ("/resetear".equals(path)) {
                Map<String, String> data;
                try {
                    data = readStringBody(req);
                } catch (IllegalArgumentException parseError) {
                    jsonResponseWriter.write(resp, 400, Map.of("success", false, "mensaje", "JSON inválido para restablecer la contrasena."));
                    return;
                }
                String email = data != null ? data.get("email") : null;
                String token = data != null ? data.get("token") : null;
                String newPassword = data != null ? data.get("password") : null;

                PasswordResetServicio.ResetResult result = passwordResetService.resetPassword(
                        email,
                        token,
                        newPassword,
                        req.getRemoteAddr(),
                        req.getHeader("User-Agent")
                );

                if (result.isSuccess() && result.getUsuarioId() != null) {
                    com.importease.proyecto.service.AuditoriaServicio.registrar(result.getUsuarioId(), "RESTABLECER_PASSWORD", "seguridad", null,
                            "Contrasena restablecida correctamente",
                            req.getRemoteAddr(), req.getHeader("User-Agent"));
                }

                jsonResponseWriter.write(resp, 200, Map.of(
                        "success", result.isSuccess(),
                        "mensaje", result.getMensaje()
                ));
                return;
            }

            if ("/perfil".equals(path)) {
                Integer usuarioId = ServletRequestSupport.requireAuthenticatedUserId(req, resp, jsonResponseWriter);
                if (usuarioId == null) {
                    return;
                }

                Map<String, Object> data;
                try {
                    data = readObjectBody(req);
                } catch (IllegalArgumentException parseError) {
                    jsonResponseWriter.write(resp, 400, Map.of("success", false, "mensaje", "JSON inválido para actualizar perfil."));
                    return;
                }

                String nombre = readString(data, "nombre");
                String correo = readString(data, "correo");
                String passwordActual = firstNonBlank(readString(data, "passwordActual"), readString(data, "contrasenaActual"));
                StringBuilder outMensaje = new StringBuilder();
                boolean ok = usuarioServicio.actualizarPerfilBasico(usuarioId, nombre, correo, passwordActual, outMensaje);
                if (ok) {
                    Usuario actualizado = usuarioServicio.obtenerPorId(usuarioId);
                    HttpSession session = req.getSession(false);
                    if (session != null && actualizado != null) {
                        session.setAttribute("usuarioNombre", actualizado.getRazonSocial());
                        session.setAttribute("usuarioEmail", actualizado.getEmail());
                        session.setAttribute("usuario", actualizado.getEmail());
                    }
                    com.importease.proyecto.service.AuditoriaServicio.registrar(usuarioId, "ACTUALIZAR_PERFIL", "cuenta", usuarioId,
                            "Actualizacion de perfil personal", req.getRemoteAddr(), req.getHeader("User-Agent"));
                    Map<String, Object> response = new LinkedHashMap<>();
                    response.put("success", true);
                    if (actualizado != null) {
                        response.put("usuario", new UsuarioDTO(actualizado));
                    }
                    jsonResponseWriter.write(resp, 200, response);
                } else {
                    jsonResponseWriter.write(resp, 200, Map.of("success", false, "mensaje", outMensaje.toString()));
                }
                return;
            }

            if ("/contrasena".equals(path)) {
                Integer usuarioId = ServletRequestSupport.requireAuthenticatedUserId(req, resp, jsonResponseWriter);
                if (usuarioId == null) {
                    return;
                }

                Map<String, Object> data;
                try {
                    data = readObjectBody(req);
                } catch (IllegalArgumentException parseError) {
                    jsonResponseWriter.write(resp, 400, Map.of("success", false, "mensaje", "JSON inválido para cambiar la contraseña."));
                    return;
                }

                String actual = firstNonBlank(readString(data, "actual"), readString(data, "passwordActual"), readString(data, "contrasenaActual"));
                String nueva = firstNonBlank(readString(data, "nueva"), readString(data, "nuevaContrasena"), readString(data, "passwordNueva"));
                String confirmar = firstNonBlank(readString(data, "confirmar"), readString(data, "confirmarContrasena"), readString(data, "passwordConfirmacion"));

                if (isBlank(nueva) || isBlank(confirmar) || !nueva.equals(confirmar)) {
                    jsonResponseWriter.write(resp, 400, Map.of("success", false, "mensaje", "La nueva contraseña y su confirmación no coinciden."));
                    return;
                }

                StringBuilder outMensaje = new StringBuilder();
                boolean ok = usuarioServicio.cambiarPassword(usuarioId, actual, nueva, outMensaje);
                if (ok) {
                    sesionServicio.cerrarOtrasSesiones(req, "PASSWORD_CAMBIADO");
                    com.importease.proyecto.service.AuditoriaServicio.registrar(usuarioId, "CAMBIAR_PASSWORD", "seguridad", usuarioId,
                            "Cambio de contraseña realizado correctamente",
                            req.getRemoteAddr(), req.getHeader("User-Agent"));
                    jsonResponseWriter.write(resp, 200, Map.of("success", true, "mensaje", "Contraseña actualizada correctamente."));
                } else {
                    jsonResponseWriter.write(resp, 200, Map.of("success", false, "mensaje", outMensaje.toString()));
                }
                return;
            }

            if ("/preferencias".equals(path)) {
                Integer usuarioId = ServletRequestSupport.requireAuthenticatedUserId(req, resp, jsonResponseWriter);
                if (usuarioId == null) {
                    return;
                }

                Map<String, Object> data;
                try {
                    data = readObjectBody(req);
                } catch (IllegalArgumentException parseError) {
                    jsonResponseWriter.write(resp, 400, Map.of("success", false, "mensaje", "JSON inválido para preferencias."));
                    return;
                }

                Usuario usuarioActual = usuarioServicio.obtenerPorId(usuarioId);
                if (usuarioActual == null) {
                    jsonResponseWriter.write(resp, 404, Map.of("success", false, "mensaje", "Usuario no encontrado."));
                    return;
                }

                String nivel = firstNonBlank(readString(data, "nivelExperiencia"), usuarioActual.getNivelExperiencia());
                String preferencias = construirPreferencias(data, usuarioActual.getPreferencias());
                boolean ok = usuarioServicio.actualizarExperienciaYPreferencias(usuarioId, nivel, preferencias);
                if (ok) {
                    HttpSession session = req.getSession(false);
                    if (session != null) {
                        session.setAttribute("usuarioNivelExperiencia", nivel);
                        session.setAttribute("usuarioPreferencias", preferencias);
                    }
                    jsonResponseWriter.write(resp, 200, Map.of("success", true));
                } else {
                    jsonResponseWriter.write(resp, 200, Map.of("success", false, "mensaje", "No se pudo actualizar las preferencias."));
                }
                return;
            }

            if ("/sesiones/cerrar-otras".equals(path)) {
                Integer usuarioId = ServletRequestSupport.requireAuthenticatedUserId(req, resp, jsonResponseWriter);
                if (usuarioId == null) {
                    return;
                }
                boolean ok = sesionServicio.cerrarOtrasSesiones(req, "CIERRE_MANUAL");
                jsonResponseWriter.write(resp, 200, Map.of(
                        "success", ok,
                        "mensaje", ok ? "Las demás sesiones fueron cerradas correctamente." : "No se pudieron cerrar otras sesiones."
                ));
                return;
            }

            jsonResponseWriter.write(resp, 404, Map.of("error", "Endpoint no encontrado"));
        } catch (IllegalArgumentException e) {
            jsonResponseWriter.write(resp, 400, Map.of("success", false, "mensaje", e.getMessage() != null ? e.getMessage() : "Solicitud inválida"));
        } catch (Exception e) {
            LoggerUtil.error("Error en doPost de UsuarioControlador", e);
            jsonResponseWriter.write(resp, 500, Map.of("success", false, "mensaje", "Error interno del servidor al procesar la solicitud."));
        }
    }

    private Map<String, String> readStringBody(HttpServletRequest req) throws IOException {
        try {
            return requestBodyParser.read(req, new TypeToken<Map<String, String>>() {}.getType());
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("JSON inválido", e);
        }
    }

    private Map<String, Object> readObjectBody(HttpServletRequest req) throws IOException {
        try {
            Type type = new TypeToken<Map<String, Object>>() {}.getType();
            return requestBodyParser.read(req, type);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("JSON inválido", e);
        }
    }

    private String readString(Map<String, Object> data, String key) {
        if (data == null || key == null) {
            return null;
        }
        Object value = data.get(key);
        if (value == null) {
            return null;
        }
        if (value instanceof String) {
            String text = ((String) value).trim();
            return text.isEmpty() ? null : text;
        }
        return String.valueOf(value);
    }

    private String firstNonBlank(String... values) {
        if (values == null) {
            return null;
        }
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        return null;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private String construirPreferencias(Map<String, Object> data, String preferenciasActuales) {
        JsonObject prefs = parseJsonObject(preferenciasActuales);
        if (prefs == null) {
            prefs = new JsonObject();
        }

        if (data != null) {
            mergeBoolean(prefs, data, "notificaciones", true);
            mergeBoolean(prefs, data, "recordatorios", true);
            mergeBoolean(prefs, data, "vistaCompacta", false);
            mergeBoolean(prefs, data, "consentimientoDatos", true);

            if (data.containsKey("mostrarConsejos")) {
                boolean mostrarConsejos = readBoolean(data.get("mostrarConsejos"), true);
                prefs.addProperty("ocultarConsejos", !mostrarConsejos);
            } else if (data.containsKey("ocultarConsejos")) {
                prefs.addProperty("ocultarConsejos", readBoolean(data.get("ocultarConsejos"), false));
            } else if (!prefs.has("ocultarConsejos")) {
                prefs.addProperty("ocultarConsejos", false);
            }

            if (data.containsKey("tema")) {
                String tema = readString(data, "tema");
                if (!isBlank(tema)) {
                    prefs.addProperty("tema", tema.trim());
                }
            }

            if (data.containsKey("preferencias")) {
                String raw = readString(data, "preferencias");
                JsonObject rawObject = parseJsonObject(raw);
                if (rawObject != null) {
                    for (Map.Entry<String, JsonElement> entry : rawObject.entrySet()) {
                        prefs.add(entry.getKey(), entry.getValue());
                    }
                }
            }
        }

        if (!prefs.has("notificaciones")) prefs.addProperty("notificaciones", true);
        if (!prefs.has("recordatorios")) prefs.addProperty("recordatorios", true);
        if (!prefs.has("vistaCompacta")) prefs.addProperty("vistaCompacta", false);
        if (!prefs.has("consentimientoDatos")) prefs.addProperty("consentimientoDatos", true);
        if (!prefs.has("ocultarConsejos")) prefs.addProperty("ocultarConsejos", false);
        return gson.toJson(prefs);
    }

    private void mergeBoolean(JsonObject prefs, Map<String, Object> data, String key, boolean defaultValue) {
        if (data != null && data.containsKey(key)) {
            prefs.addProperty(key, readBoolean(data.get(key), defaultValue));
        } else if (!prefs.has(key)) {
            prefs.addProperty(key, defaultValue);
        }
    }

    private boolean readBoolean(Object value, boolean defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue() != 0;
        }
        String text = String.valueOf(value).trim().toLowerCase(Locale.ROOT);
        if (text.isEmpty()) {
            return defaultValue;
        }
        return "true".equals(text) || "1".equals(text) || "si".equals(text) || "sí".equals(text) || "on".equals(text);
    }

    private JsonObject parseJsonObject(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            JsonElement element = JsonParser.parseString(raw);
            return element != null && element.isJsonObject() ? element.getAsJsonObject() : null;
        } catch (Exception ignored) {
            return null;
        }
    }
}
