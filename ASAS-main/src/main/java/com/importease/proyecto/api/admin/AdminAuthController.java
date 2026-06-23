package com.importease.proyecto.api.admin;

import com.importease.proyecto.model.Usuario;
import com.importease.proyecto.repository.UsuarioRepositorio;
import com.importease.proyecto.service.CsrfUtil;
import com.importease.proyecto.service.login.HashContrasenaServicio;
import com.importease.proyecto.service.login.CaptchaValidacionServicio;
import com.importease.proyecto.service.login.CaptchaValidationResult;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/auth")
public class AdminAuthController {

    private final UsuarioRepositorio usuarioRepositorio = new UsuarioRepositorio();
    private final HashContrasenaServicio hashContrasenaServicio = new HashContrasenaServicio();
    private final com.importease.proyecto.service.login.LoginIntentoServicio loginIntentoServicio = new com.importease.proyecto.service.login.LoginIntentoServicio();

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body, HttpServletRequest request, javax.servlet.http.HttpServletResponse response) {
        String email = body.get("email");
        String password = body.get("password");
        String clientIp = request.getRemoteAddr();

        if (loginIntentoServicio.isBlocked(clientIp)) {
            return ResponseEntity.status(429).body(Map.of("success", false, "message", "IP bloqueada temporalmente por exceso de intentos. Reintente en " + loginIntentoServicio.getRemainingMinutes(clientIp) + " minutos."));
        }

        String captchaAnswer = body.get("captchaAnswer");
        if (captchaAnswer == null) {
            captchaAnswer = body.get("captcha");
        }

        CaptchaValidacionServicio captchaValidacionServicio = new CaptchaValidacionServicio();
        CaptchaValidationResult captchaResult = captchaValidacionServicio.validate(request.getSession(false), captchaAnswer);
        if (!captchaResult.isValid()) {
            loginIntentoServicio.recordFailedAttempt(clientIp);
            String captchaMessage;
            switch (captchaResult.getReason()) {
                case EMPTY:
                    captchaMessage = "Ingresa el código de seguridad.";
                    break;
                case EXPIRED:
                    captchaMessage = "El código de seguridad expiró. Genera uno nuevo.";
                    break;
                case MISMATCH:
                default:
                    captchaMessage = "El código de seguridad no coincide.";
                    break;
            }
            return ResponseEntity.status(400).body(Map.of("success", false, "message", captchaMessage));
        }

        if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            loginIntentoServicio.recordFailedAttempt(clientIp);
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Email y contraseña son requeridos."));
        }

        Usuario usuario = usuarioRepositorio.buscarPorEmail(email.trim().toLowerCase());
        if (usuario == null) {
            loginIntentoServicio.recordFailedAttempt(clientIp);
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "Credenciales incorrectas."));
        }

        if (!hashContrasenaServicio.matches(password, usuario.getPasswordHash())) {
            loginIntentoServicio.recordFailedAttempt(clientIp);
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "Credenciales incorrectas."));
        }

        if (!com.importease.proyecto.service.AuthFilter.isAdministrativeProfile(usuario.getPerfil())) {
            loginIntentoServicio.recordFailedAttempt(clientIp);
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "Acceso denegado: El usuario no tiene rol administrativo valido."));
        }

        loginIntentoServicio.clearAttempts(clientIp);

        // Registrar e iniciar la sesión autenticada formalmente en base de datos
        new com.importease.proyecto.service.login.SesionServicio().startAuthenticatedSession(request, usuario);
        HttpSession session = request.getSession(false);

        // Establecer el cookie csrf_token para que el cliente de escritorio (ApiClient) lo lea
        String csrfToken = com.importease.proyecto.service.CsrfUtil.getToken(session);
        if (csrfToken != null) {
            javax.servlet.http.Cookie csrfCookie = new javax.servlet.http.Cookie("csrf_token", csrfToken);
            csrfCookie.setPath(request.getContextPath() + "/");
            response.addCookie(csrfCookie);
        }

        // Retornar información estructurada del usuario con roles y permisos completos
        List<String> permissions = com.importease.proyecto.service.AuthFilter.getPermissionsForPerfil(usuario.getPerfil());
        if (session != null) {
            session.setAttribute("usuarioPermisos", permissions);
        }

        Map<String, Object> userMap = Map.of(
            "id", usuario.getId(),
            "email", usuario.getEmail(),
            "nombre", usuario.getRazonSocial() != null ? usuario.getRazonSocial() : "Administrador",
            "ruc", usuario.getRuc() != null ? usuario.getRuc() : "",
            "perfil", usuario.getPerfil(),
            "estadoCuenta", usuario.getEstadoCuenta() != null ? usuario.getEstadoCuenta() : "ACTIVA",
            "roles", List.of(usuario.getPerfil().toUpperCase()),
            "permisos", permissions
        );

        return ResponseEntity.ok(Map.of("success", true, "user", userMap));
    }

    @GetMapping("/me")
    public ResponseEntity<?> getMe(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("usuarioId") == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "No autenticado"));
        }

        Integer userId = (Integer) session.getAttribute("usuarioId");
        Usuario usuario = usuarioRepositorio.buscarPorId(userId);
        if (usuario == null) {
            return ResponseEntity.status(404).body(Map.of("success", false, "message", "Usuario no encontrado"));
        }

        List<String> permissions = com.importease.proyecto.service.AuthFilter.getPermissionsForPerfil(usuario.getPerfil());
        Map<String, Object> userMap = Map.of(
            "id", usuario.getId(),
            "email", usuario.getEmail(),
            "nombre", usuario.getRazonSocial() != null ? usuario.getRazonSocial() : "Administrador",
            "ruc", usuario.getRuc() != null ? usuario.getRuc() : "",
            "perfil", usuario.getPerfil(),
            "estadoCuenta", usuario.getEstadoCuenta() != null ? usuario.getEstadoCuenta() : "ACTIVA",
            "roles", List.of(usuario.getPerfil().toUpperCase()),
            "permisos", permissions
        );

        return ResponseEntity.ok(Map.of("success", true, "user", userMap));
    }

    @GetMapping("/csrf")
    public ResponseEntity<?> getCsrf(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "No autenticado"));
        }
        String token = com.importease.proyecto.service.CsrfUtil.getToken(session);
        return ResponseEntity.ok(Map.of("csrfToken", token));
    }

    private final com.importease.proyecto.service.login.PasswordResetServicio passwordResetServicio = new com.importease.proyecto.service.login.PasswordResetServicio();

    @PostMapping("/password-reset/request")
    public ResponseEntity<?> requestPasswordReset(@RequestBody Map<String, String> body, HttpServletRequest request) {
        String email = body.get("email");
        if (email == null || email.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "El correo electronico es requerido."));
        }
        
        String clientIp = request.getRemoteAddr();
        String userAgent = request.getHeader("User-Agent");
        String contextPath = request.getContextPath();
        String baseUrl = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort() + contextPath;
        
        com.importease.proyecto.service.login.PasswordResetServicio.RecoveryRequestResult result = 
            passwordResetServicio.requestRecovery(email.trim(), baseUrl, contextPath, clientIp, userAgent);
            
        if (result.isRateLimited()) {
            return ResponseEntity.status(429).body(Map.of("success", false, "message", "Limite de solicitudes excedido. Intente mas tarde."));
        }
        
        return ResponseEntity.ok(Map.of("success", true, "message", "Si el correo esta registrado, recibira instrucciones para restablecer su contrasena."));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return ResponseEntity.ok(Map.of("success", true));
    }
}
