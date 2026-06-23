package com.importease.proyecto.service.login;

import com.importease.proyecto.dto.login.SolicitudLoginDTO;
import com.importease.proyecto.model.Usuario;
import com.importease.proyecto.repository.UsuarioRepositorio;
import com.importease.proyecto.service.LoggerUtil;
import com.importease.proyecto.util.EmailMasker;

import javax.servlet.http.HttpSession;

/**
 * Servicio encargado de la autenticación de usuarios (en español).
 */
public class AutenticacionServicio {
    private final UsuarioRepositorio usuarioRepositorio;
    private final HashContrasenaServicio hashContrasenaServicio;
    private final LoginIntentoServicio attemptService;
    private final CaptchaValidacionServicio captchaValidacionServicio;

    public AutenticacionServicio() {
        this(
                new UsuarioRepositorio(),
                new HashContrasenaServicio(),
                new LoginIntentoServicio(),
                new CaptchaValidacionServicio()
        );
    }

    public AutenticacionServicio(
            UsuarioRepositorio usuarioRepositorio,
            HashContrasenaServicio hashContrasenaServicio,
            LoginIntentoServicio attemptService,
            CaptchaValidacionServicio captchaValidacionServicio
    ) {
        this.usuarioRepositorio = usuarioRepositorio;
        this.hashContrasenaServicio = hashContrasenaServicio;
        this.attemptService = attemptService;
        this.captchaValidacionServicio = captchaValidacionServicio;
    }

    public ResultadoAutenticacion authenticate(SolicitudLoginDTO request, String clientIp, HttpSession session) {
        LoggerUtil.info("AutenticacionServicio.authenticate: Iniciando proceso para IP: " + clientIp);

        if (attemptService.isBlocked(clientIp)) {
            LoggerUtil.warn("AutenticacionServicio.authenticate: IP bloqueada temporalmente: " + clientIp);
            return ResultadoAutenticacion.blocked(attemptService.getRemainingMinutes(clientIp));
        }

        if (request == null || isBlank(request.getEmail())) {
            attemptService.recordFailedAttempt(clientIp);
            LoggerUtil.warn("AutenticacionServicio.authenticate: Correo vacio o solicitud nula.");
            return ResultadoAutenticacion.failed("Ingresa tu correo electrónico.");
        }

        if (isBlank(request.getPassword())) {
            attemptService.recordFailedAttempt(clientIp);
            LoggerUtil.warn("AutenticacionServicio.authenticate: Contraseña vacia para " + request.getEmail());
            return ResultadoAutenticacion.failed("Ingresa tu contraseña.");
        }

        String email = request.getEmail().trim().toLowerCase();

        CaptchaValidationResult captchaResult = captchaValidacionServicio.validate(session, request.getCaptcha());
        if (!captchaResult.isValid()) {
            attemptService.recordFailedAttempt(clientIp);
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
            LoggerUtil.warn("AutenticacionServicio.authenticate: Fallo de CAPTCHA para " + EmailMasker.mask(email) + ". Motivo: " + captchaResult.getReason());
            return ResultadoAutenticacion.failed(captchaMessage);
        }

        LoggerUtil.info("AutenticacionServicio.authenticate: Intento de login para: " + email);
        Usuario usuario = usuarioRepositorio.buscarPorEmail(email);

        if (usuario == null) {
            LoggerUtil.warn("AutenticacionServicio.authenticate: Usuario no encontrado para: " + EmailMasker.mask(email));
            attemptService.recordFailedAttempt(clientIp);
            return ResultadoAutenticacion.failed("Credenciales incorrectas.");
        }

        boolean passwordMatches = hashContrasenaServicio.matches(request.getPassword(), usuario.getPasswordHash());
        LoggerUtil.info("AutenticacionServicio.authenticate: Comparando password. matches: " + passwordMatches);

        if (!passwordMatches) {
            LoggerUtil.warn("AutenticacionServicio.authenticate: Contraseña incorrecta para: " + EmailMasker.mask(email));
            attemptService.recordFailedAttempt(clientIp);
            return ResultadoAutenticacion.failed("Credenciales incorrectas.");
        }

        attemptService.clearAttempts(clientIp);
        LoggerUtil.info("AutenticacionServicio.authenticate: Login exitoso para: " + email);
        return ResultadoAutenticacion.success(usuario);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
