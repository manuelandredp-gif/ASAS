package com.importease.proyecto.controller.usuario;

import com.importease.proyecto.model.Usuario;
import com.importease.proyecto.service.UsuarioServicio;
import com.importease.proyecto.service.AuditoriaServicio;
import com.importease.proyecto.util.EmailMasker;
import com.importease.proyecto.util.JsonResponseWriter;
import com.importease.proyecto.util.RequestBodyParser;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

@WebServlet("/api/registro")
public class RegistroUsuarioControlador extends HttpServlet {
    private final RequestBodyParser bodyParser;
    private final JsonResponseWriter json;
    private final UsuarioServicio usuarioServicio;
    private final java.util.concurrent.ConcurrentHashMap<String, java.util.AbstractMap.SimpleEntry<Integer, Long>> registroAttempts = new java.util.concurrent.ConcurrentHashMap<>();
    private static final long RATE_WINDOW_MS = 15 * 60 * 1000;
    private static final int MAX_ATTEMPTS = 3;

    public RegistroUsuarioControlador() {
        this(new RequestBodyParser(), new JsonResponseWriter(), new UsuarioServicio());
        java.util.concurrent.Executors.newSingleThreadScheduledExecutor().scheduleAtFixedRate(() -> {
            long now = System.currentTimeMillis();
            registroAttempts.entrySet().removeIf(e -> now - e.getValue().getValue() > RATE_WINDOW_MS);
        }, 15, 15, java.util.concurrent.TimeUnit.MINUTES);
    }

    public RegistroUsuarioControlador(RequestBodyParser bodyParser, JsonResponseWriter json, UsuarioServicio usuarioServicio) {
        this.bodyParser = bodyParser;
        this.json = json;
        this.usuarioServicio = usuarioServicio;
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String ip = req.getRemoteAddr();
        java.util.AbstractMap.SimpleEntry<Integer, Long> record = registroAttempts.get(ip);
        if (record != null) {
            if (System.currentTimeMillis() - record.getValue() > RATE_WINDOW_MS) {
                registroAttempts.remove(ip);
            } else if (record.getKey() >= MAX_ATTEMPTS) {
                json.write(resp, 429, java.util.Map.of("error", "Demasiados intentos. Intenta en 15 minutos."));
                return;
            }
        }
        registroAttempts.merge(ip, new java.util.AbstractMap.SimpleEntry<>(1, System.currentTimeMillis()), (oldVal, newVal) -> {
            if (System.currentTimeMillis() - oldVal.getValue() > RATE_WINDOW_MS) {
                return new java.util.AbstractMap.SimpleEntry<>(1, System.currentTimeMillis());
            }
            return new java.util.AbstractMap.SimpleEntry<>(oldVal.getKey() + 1, oldVal.getValue());
        });

        Usuario newUser;
        try {
            newUser = bodyParser.read(req, Usuario.class);
        } catch (Exception e) {
            json.write(resp, 400, Map.of("success", false, "mensaje", "JSON invalido"));
            return;
        }

        if (newUser == null) {
            json.write(resp, 400, Map.of("success", false, "mensaje", "JSON invalido"));
            return;
        }

        String email = newUser.getEmail();
        String password = newUser.getPasswordHash();
        String ruc = newUser.getRuc();
        String razonSocial = newUser.getRazonSocial();

        if (email == null || !email.matches("^[\\w.\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$")) {
            json.write(resp, 400, Map.of("success", false, "mensaje", "Email invalido"));
            return;
        }
        if (password == null || password.length() < 8) {
            json.write(resp, 400, Map.of("success", false, "mensaje", "La contrasena debe tener al menos 8 caracteres"));
            return;
        }
        if (password.length() > 128) {
            json.write(resp, 400, Map.of("success", false, "mensaje", "La contrasena es demasiado larga"));
            return;
        }
        if (ruc == null || !ruc.matches("\\d{11}")) {
            json.write(resp, 400, Map.of("success", false, "mensaje", "RUC debe tener 11 digitos numericos"));
            return;
        }
        if (razonSocial == null || razonSocial.trim().isEmpty() || razonSocial.length() > 200) {
            json.write(resp, 400, Map.of("success", false, "mensaje", "Razon social invalida"));
            return;
        }

        newUser.setEmail(email);
        newUser.setPasswordHash(password);
        newUser.setRuc(ruc);
        newUser.setRazonSocial(razonSocial);

        StringBuilder outMensaje = new StringBuilder();
        boolean ok = usuarioServicio.registrarUsuario(newUser, outMensaje);
        if (ok) {
            Usuario u = usuarioServicio.obtenerPorEmail(newUser.getEmail());
            Integer uId = (u != null) ? u.getId() : null;
            AuditoriaServicio.registrar(uId, "REGISTRO_USUARIO", "seguridad", null,
                "Registro de nuevo usuario: " + EmailMasker.mask(newUser.getEmail()) + " con RUC " + newUser.getRuc() + " (" + newUser.getRazonSocial() + ")",
                req.getRemoteAddr(), req.getHeader("User-Agent"));
            registroAttempts.remove(ip);
            json.write(resp, 200, Map.of("success", true));
        } else {
            json.write(resp, 200, Map.of("success", false, "mensaje", outMensaje.toString()));
        }
    }
}
