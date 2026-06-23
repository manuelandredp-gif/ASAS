package com.importease.admin.service.impl.api;

import com.importease.admin.api.ApiClient;
import com.importease.admin.api.ApiResponse;
import com.importease.admin.api.EndpointRegistry;
import com.importease.admin.service.AuthService;
import com.importease.admin.service.CaptchaInfo;
import com.importease.admin.util.JsonUtil;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class ApiAuthService implements AuthService {
    private final ApiClient api;

    public ApiAuthService(ApiClient api) {
        this.api = api;
    }

    @Override
    public CaptchaInfo getCaptcha() throws Exception {
        ApiResponse res = api.get(EndpointRegistry.AUTH_CAPTCHA);
        if (!res.ok()) {
            throw new RuntimeException("Error al cargar captcha de API: HTTP " + res.statusCode());
        }
        String id = Optional.ofNullable(JsonUtil.value(res.body(), "captchaId"))
                            .orElse(JsonUtil.value(res.body(), "id"));
        String image = Optional.ofNullable(JsonUtil.value(res.body(), "imageBase64"))
                               .orElse(JsonUtil.value(res.body(), "captchaImage"));
        if (id == null || image == null) {
            throw new RuntimeException("Respuesta de captcha malformada desde la API.");
        }
        return new CaptchaInfo(id, image);
    }

    @Override
    public String login(String email, String password, String captchaId, String captchaAnswer) throws Exception {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("email", email);
        payload.put("password", password);
        payload.put("captchaId", captchaId);
        payload.put("captchaAnswer", captchaAnswer);

        ApiResponse res = api.post(EndpointRegistry.AUTH_LOGIN, ApiClient.json(payload));
        if (!res.ok()) {
            throw new RuntimeException(extractError(res));
        }
        return res.body();
    }

    @Override
    public boolean requestPasswordReset(String email) throws Exception {
        ApiResponse res = api.post(EndpointRegistry.AUTH_RESET, ApiClient.json(Map.of("email", email)));
        if (!res.ok()) {
            throw new RuntimeException(extractError(res));
        }
        return true;
    }

    @Override
    public void logout() throws Exception {
        api.post(EndpointRegistry.AUTH_LOGOUT, "{}");
    }

    private String extractError(ApiResponse res) {
        String body = res.body();
        String be = JsonUtil.value(body, "message");
        if (be == null || be.isBlank()) be = JsonUtil.value(body, "error");
        if (be != null && !be.isBlank()) return be;
        return switch (res.statusCode()) {
            case 400 -> "Completa correctamente los datos y el captcha.";
            case 401 -> "Correo o contraseña incorrectos.";
            case 403 -> "No tienes permisos para acceder al escritorio administrativo.";
            case 429 -> "Demasiados intentos. Tu cuenta está bloqueada temporalmente.";
            case 500 -> "Error interno del servidor.";
            default -> "No se pudo completar la operación. Código HTTP " + res.statusCode();
        };
    }
}
