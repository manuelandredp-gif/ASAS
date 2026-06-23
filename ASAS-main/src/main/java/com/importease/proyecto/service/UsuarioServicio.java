package com.importease.proyecto.service;

import com.importease.proyecto.model.Usuario;
import com.importease.proyecto.repository.BorradorRepositorio;
import com.importease.proyecto.repository.UsuarioRepositorio;
import com.importease.proyecto.service.login.HashContrasenaServicio;
import com.importease.proyecto.validator.UsuarioValidador;

import java.sql.Timestamp;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Servicio encargado de la lógica de negocio de los usuarios.
 * Orquesta la validación, enriquecimiento de datos de SUNAT, hashing de contraseñas y persistencia.
 */
public class UsuarioServicio {

    private static final String NIVEL_EXPERIENCIA_DEFECTO = "NUNCA";
    private static final String PREFERENCIAS_DEFECTO = "{\"ocultarConsejos\":false}";
    private static final Set<String> NIVELES_EXPERIENCIA_VALIDOS = Set.of("NUNCA", "POCO", "FRECUENTE");

    private final UsuarioRepositorio usuarioRepositorio;
    private final ContribuyenteServicio contribuyenteServicio;
    private final HashContrasenaServicio hashContrasenaServicio;
    private final ImportacionServicio importacionServicio;
    private final BorradorRepositorio borradorRepositorio;

    public UsuarioServicio() {
        this(new UsuarioRepositorio(), new ContribuyenteServicio(), new HashContrasenaServicio(), new ImportacionServicio(), new BorradorRepositorio());
    }

    public UsuarioServicio(UsuarioRepositorio usuarioRepositorio, ContribuyenteServicio contribuyenteServicio, HashContrasenaServicio hashContrasenaServicio) {
        this(usuarioRepositorio, contribuyenteServicio, hashContrasenaServicio, new ImportacionServicio(), new BorradorRepositorio());
    }

    public UsuarioServicio(UsuarioRepositorio usuarioRepositorio,
                           ContribuyenteServicio contribuyenteServicio,
                           HashContrasenaServicio hashContrasenaServicio,
                           ImportacionServicio importacionServicio,
                           BorradorRepositorio borradorRepositorio) {
        this.usuarioRepositorio = usuarioRepositorio;
        this.contribuyenteServicio = contribuyenteServicio;
        this.hashContrasenaServicio = hashContrasenaServicio;
        this.importacionServicio = importacionServicio;
        this.borradorRepositorio = borradorRepositorio;
    }

    public boolean registrarUsuario(Usuario newUser, StringBuilder outMensaje) {
        if (newUser == null) {
            outMensaje.append("Datos de usuario nulos.");
            return false;
        }
        if (newUser.getEmail() != null) {
            newUser.setEmail(newUser.getEmail().trim().toLowerCase());
        }
        if (newUser.getRazonSocial() != null) {
            newUser.setRazonSocial(newUser.getRazonSocial().trim());
        }
        if (!UsuarioValidador.esEmailValido(newUser.getEmail())) {
            outMensaje.append("Formato de correo electrónico inválido.");
            return false;
        }
        if (!UsuarioValidador.esRucValido(newUser.getRuc())) {
            outMensaje.append("Número de RUC inválido.");
            return false;
        }
        if (newUser.getRazonSocial() == null || newUser.getRazonSocial().trim().isEmpty() || newUser.getRazonSocial().length() > 200) {
            outMensaje.append("Razon social invalida.");
            return false;
        }
        String pwError = UsuarioValidador.validarPassword(newUser.getPasswordHash());
        if (pwError != null) {
            outMensaje.append(pwError);
            return false;
        }

        if (usuarioRepositorio.buscarPorEmail(newUser.getEmail()) != null) {
            outMensaje.append("Este email ya está registrado.");
            return false;
        }
        if (usuarioRepositorio.buscarPorRuc(newUser.getRuc()) != null) {
            outMensaje.append("Este RUC ya está registrado.");
            return false;
        }

        Usuario validatedRuc = contribuyenteServicio.validarRuc(newUser.getRuc());
        if (validatedRuc != null) {
            newUser.setRucValidado(validatedRuc.isRucValidado());
            newUser.setFuenteRuc(validatedRuc.getFuenteRuc());
            newUser.setEstadoRuc(validatedRuc.getEstadoRuc());
            newUser.setCondicionRuc(validatedRuc.getCondicionRuc());
            newUser.setRucConfianza(validatedRuc.getRucConfianza());
            newUser.setFechaValidacionRuc(new Timestamp(System.currentTimeMillis()));
            newUser.setPerfil(validatedRuc.getPerfil() != null ? validatedRuc.getPerfil() : "IMPORTADOR_ESTANDAR");
            if (validatedRuc.isBuenContribuyente()) {
                newUser.setBuenContribuyente(true);
            }
        } else {
            newUser.setRucValidado(false);
            newUser.setRucConfianza(0.0);
            newUser.setPerfil("IMPORTADOR_ESTANDAR");
        }

        newUser.setNivelExperiencia(normalizarNivelExperiencia(newUser.getNivelExperiencia()));
        if (newUser.getPreferencias() == null || newUser.getPreferencias().trim().isEmpty()) {
            newUser.setPreferencias(PREFERENCIAS_DEFECTO);
        }
        newUser.setEstadoCuenta("ACTIVA");
        newUser.setUltimaActualizacionPassword(new Timestamp(System.currentTimeMillis()));
        newUser.setOnboardingVisto(false);
        newUser.setFechaOnboardingVisto(null);

        String rawPassword = newUser.getPasswordHash();
        String hashedPassword = hashContrasenaServicio.hash(rawPassword);
        newUser.setPasswordHash(hashedPassword);

        return usuarioRepositorio.crearUsuario(newUser);
    }

    public boolean actualizarPassword(String email, String newPassword, StringBuilder outMensaje) {
        String normalizedEmail = (email != null) ? email.trim().toLowerCase() : null;
        String pwError = UsuarioValidador.validarPassword(newPassword);
        if (pwError != null) {
            outMensaje.append(pwError);
            return false;
        }
        String hashedPassword = hashContrasenaServicio.hash(newPassword);
        return usuarioRepositorio.actualizarPassword(normalizedEmail, hashedPassword);
    }

    public Usuario obtenerPorId(int id) {
        return usuarioRepositorio.buscarPorId(id);
    }

    public Usuario obtenerPorEmail(String email) {
        String normalizedEmail = (email != null) ? email.trim().toLowerCase() : null;
        return usuarioRepositorio.buscarPorEmail(normalizedEmail);
    }

    public Usuario obtenerPorRuc(String ruc) {
        return usuarioRepositorio.buscarPorRuc(ruc);
    }

    public List<Usuario> listarTodos() {
        return usuarioRepositorio.listarUsuarios();
    }

    public boolean actualizarExperienciaYPreferencias(int id, String nivel, String preferencias) {
        return usuarioRepositorio.actualizarExperienciaYPreferencias(id, nivel, preferencias);
    }

    public boolean actualizarPerfilBasico(int id, String nuevoNombre, String nuevoEmail, String passwordActual, StringBuilder outMensaje) {
        Usuario usuarioActual = usuarioRepositorio.buscarPorId(id);
        if (usuarioActual == null) {
            outMensaje.append("Usuario no encontrado.");
            return false;
        }

        String nombreNormalizado = nuevoNombre != null ? nuevoNombre.trim() : "";
        String emailNormalizado = nuevoEmail != null ? nuevoEmail.trim().toLowerCase(Locale.ROOT) : "";
        if (nombreNormalizado.isEmpty() || nombreNormalizado.length() > 200) {
            outMensaje.append("El nombre de la cuenta no es válido.");
            return false;
        }
        if (!UsuarioValidador.esEmailValido(emailNormalizado)) {
            outMensaje.append("Formato de correo electrónico inválido.");
            return false;
        }
        if (passwordActual == null || passwordActual.isBlank()) {
            outMensaje.append("Debes confirmar tu contraseña actual.");
            return false;
        }
        if (!hashContrasenaServicio.matches(passwordActual, usuarioActual.getPasswordHash())) {
            outMensaje.append("La contraseña actual no es correcta.");
            return false;
        }

        Usuario otroUsuario = usuarioRepositorio.buscarPorEmail(emailNormalizado);
        if (otroUsuario != null && otroUsuario.getId() != id) {
            outMensaje.append("Ese correo ya está registrado por otra cuenta.");
            return false;
        }

        return usuarioRepositorio.actualizarPerfilBasico(id, nombreNormalizado, emailNormalizado);
    }

    public boolean cambiarPassword(int usuarioId, String passwordActual, String nuevaPassword, StringBuilder outMensaje) {
        Usuario usuarioActual = usuarioRepositorio.buscarPorId(usuarioId);
        if (usuarioActual == null) {
            outMensaje.append("Usuario no encontrado.");
            return false;
        }
        if (passwordActual == null || passwordActual.isBlank()) {
            outMensaje.append("Debes ingresar tu contraseña actual.");
            return false;
        }
        if (!hashContrasenaServicio.matches(passwordActual, usuarioActual.getPasswordHash())) {
            outMensaje.append("La contraseña actual no es correcta.");
            return false;
        }

        String pwError = UsuarioValidador.validarPassword(nuevaPassword);
        if (pwError != null) {
            outMensaje.append(pwError);
            return false;
        }
        if (nuevaPassword != null && nuevaPassword.equals(passwordActual)) {
            outMensaje.append("La nueva contraseña debe ser distinta a la actual.");
            return false;
        }

        String hashedPassword = hashContrasenaServicio.hash(nuevaPassword);
        return usuarioRepositorio.actualizarPasswordPorId(usuarioId, hashedPassword);
    }

    public boolean actualizarUltimoAcceso(int usuarioId, Timestamp timestamp) {
        return usuarioRepositorio.actualizarUltimoAcceso(usuarioId, timestamp);
    }

    public boolean debeMostrarOnboarding(int usuarioId) {
        if (usuarioId <= 0) {
            return false;
        }
        if (usuarioRepositorio.obtenerOnboardingVisto(usuarioId)) {
            return false;
        }
        if (importacionServicio.contarImportacionesPorUsuario(usuarioId) > 0) {
            return false;
        }
        if (importacionServicio.obtenerImportacionActiva(usuarioId) != null) {
            return false;
        }
        try {
            return borradorRepositorio.obtenerBorrador(usuarioId) == null;
        } catch (Exception e) {
            LoggerUtil.warn("No se pudo verificar borrador para onboarding; se mostrara solo si no hay importaciones: " + e.getMessage());
            return true;
        }
    }

    public boolean marcarOnboardingVisto(int usuarioId) {
        if (usuarioId <= 0) {
            return false;
        }
        return usuarioRepositorio.actualizarOnboardingVisto(usuarioId, true, new Timestamp(System.currentTimeMillis()));
    }

    private String normalizarNivelExperiencia(String nivel) {
        if (nivel == null) {
            return NIVEL_EXPERIENCIA_DEFECTO;
        }

        String normalized = nivel.trim().toUpperCase(Locale.ROOT);
        return NIVELES_EXPERIENCIA_VALIDOS.contains(normalized) ? normalized : NIVEL_EXPERIENCIA_DEFECTO;
    }
}
