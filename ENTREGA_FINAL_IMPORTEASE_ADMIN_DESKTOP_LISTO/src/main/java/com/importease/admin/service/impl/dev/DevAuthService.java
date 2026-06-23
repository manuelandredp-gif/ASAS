package com.importease.admin.service.impl.dev;

import com.importease.admin.service.AuthService;
import com.importease.admin.service.CaptchaInfo;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class DevAuthService implements AuthService {
    private static final Map<String, String> activeCaptchas = new ConcurrentHashMap<>();
    private final Random rand = new Random();

    @Override
    public CaptchaInfo getCaptcha() throws Exception {
        // 1. Generar código de 5-6 caracteres alfanuméricos
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"; // Evitar 0, 1, O, I para legibilidad
        int length = 5 + rand.nextInt(2); // 5 o 6
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < length; i++) {
            code.append(chars.charAt(rand.nextInt(chars.length())));
        }
        String captchaCode = code.toString();
        String captchaId = "MOCK-CAP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        // Guardar respuesta correcta localmente
        activeCaptchas.put(captchaId, captchaCode);

        // 2. Dibujar imagen del captcha usando Java AWT
        int width = 160;
        int height = 48;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();

        // Suavizado de bordes
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Fondo degradado sutil
        g.setColor(new Color(241, 245, 249)); // light slate
        g.fillRect(0, 0, width, height);

        // Líneas de ruido/distorsión
        g.setColor(new Color(203, 213, 225)); // border/grid slate
        for (int i = 0; i < 8; i++) {
            g.drawLine(rand.nextInt(width), rand.nextInt(height), rand.nextInt(width), rand.nextInt(height));
        }

        // Círculos de ruido
        for (int i = 0; i < 50; i++) {
            g.setColor(new Color(226, 232, 240, rand.nextInt(100) + 50));
            g.fillOval(rand.nextInt(width), rand.nextInt(height), 4 + rand.nextInt(6), 4 + rand.nextInt(6));
        }

        // Texto alfanumérico con inclinación
        g.setFont(new Font("Segoe UI", Font.BOLD, 24));
        g.setColor(new Color(15, 23, 42)); // dark slate text

        int letterWidth = (width - 24) / length;
        for (int i = 0; i < length; i++) {
            char c = captchaCode.charAt(i);
            int x = 12 + i * letterWidth + rand.nextInt(4);
            int y = 28 + rand.nextInt(10);

            // Rotar ligeramente la letra
            double angle = (rand.nextDouble() - 0.5) * 0.4;
            g.rotate(angle, x, y);
            g.drawString(String.valueOf(c), x, y);
            g.rotate(-angle, x, y); // revertir rotación
        }

        g.dispose();

        // 3. Convertir a Base64
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        javax.imageio.ImageIO.write(image, "png", baos);
        String base64 = "data:image/png;base64," + Base64.getEncoder().encodeToString(baos.toByteArray());

        return new CaptchaInfo(captchaId, base64);
    }


    @Override
    public String login(String email, String password, String captchaId, String captchaAnswer) throws Exception {
        // 1. Validar Captcha
        String correctCode = activeCaptchas.remove(captchaId); // Invalidar tras el primer intento
        boolean isBypass = "true".equals(System.getProperty("importease.autorunner")) && "BYPASS".equalsIgnoreCase(captchaAnswer);
        if (!isBypass && (correctCode == null || !correctCode.equalsIgnoreCase(captchaAnswer))) {
            throw new RuntimeException("El código de seguridad (captcha) es incorrecto o ha expirado.");
        }

        // 2. Validar Credenciales
        String userEmail = email.trim().toLowerCase();
        String userPass = password;

        java.util.List<java.util.Map<String, String>> users = MockDatabase.getRawList("usuarios");
        java.util.Map<String, String> userRow = null;
        for (java.util.Map<String, String> u : users) {
            String uEmail = u.get("email");
            if (uEmail != null && userEmail.equals(uEmail.trim().toLowerCase())) {
                userRow = u;
                break;
            }
        }

        if (userRow == null) {
            MockDatabase.auditLog("Intento de login fallido - Usuario no encontrado: " + email, "sistema@importease.com");
            throw new RuntimeException("Credenciales incorrectas.");
        }

        String estado = userRow.getOrDefault("estado", "ACTIVO");
        if (!"ACTIVO".equalsIgnoreCase(estado)) {
            MockDatabase.auditLog("Intento de login fallido - Usuario " + estado.toUpperCase() + ": " + email, email);
            throw new RuntimeException("El usuario está " + estado.toLowerCase() + ".");
        }

        String dbPassword = userRow.get("password");
        if (dbPassword == null || !dbPassword.equals(userPass)) {
            MockDatabase.auditLog("Intento de login fallido - Contraseña incorrecta para: " + email, email);
            throw new RuntimeException("Credenciales incorrectas.");
        }

        String role = userRow.get("roles");
        if ("IMPORTADOR".equalsIgnoreCase(role) || "CLIENTE".equalsIgnoreCase(role)) {
            MockDatabase.auditLog("Intento de ingreso bloqueado - Cliente Común (" + email + ")", email);
            throw new RuntimeException("No tienes permisos para acceder al escritorio administrativo.");
        }

        // Login exitoso
        MockDatabase.setCurrentSessionEmail(email);
        MockDatabase.auditLog("Inicio de sesión exitoso (" + email + ")", email);
        String name = userRow.getOrDefault("nombre", "Usuario");
        String permissions = getRolePermissionsFromDb(role);
        return buildUserSessionJson(email, name, role, permissions);
    }

    private String getRolePermissionsFromDb(String roleName) {
        java.util.List<java.util.Map<String, String>> roles = MockDatabase.getRawList("roles");
        if (roles != null) {
            for (java.util.Map<String, String> r : roles) {
                if (roleName.equalsIgnoreCase(r.get("nombre"))) {
                    return r.getOrDefault("permisos", "");
                }
            }
        }
        return "";
    }

    @Override
    public boolean requestPasswordReset(String email) throws Exception {
        MockDatabase.auditLog("Solicitud de restablecimiento de contraseña para: " + email);
        return true;
    }

    @Override
    public void logout() throws Exception {
        MockDatabase.auditLog("Cierre de sesión administrativo.");
        MockDatabase.setCurrentSessionEmail(null);
    }

    private String buildUserSessionJson(String email, String nombre, String role, String permissions) {
        return "{" +
                "\"email\":\"" + email + "\"," +
                "\"nombre\":\"" + nombre + "\"," +
                "\"roles\":\"" + role + "\"," +
                "\"permisos\":\"" + permissions + "\"" +
                "}";
    }
}
