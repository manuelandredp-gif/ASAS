package com.importease.admin.api;

import java.io.IOException;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.Objects;
import java.util.StringJoiner;

public final class ApiClient {
    private final String baseUrl;
    private final HttpClient client;
    private volatile String csrfToken;

    public ApiClient(String baseUrl) {
        this.baseUrl = Objects.requireNonNull(baseUrl).endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        CookieManager cookieManager = new CookieManager(null, CookiePolicy.ACCEPT_ALL);
        this.client = HttpClient.newBuilder()
                .cookieHandler(cookieManager)
                .connectTimeout(Duration.ofSeconds(8))
                .build();
    }

    public String getBaseUrl() { return baseUrl; }
    public String getCsrfToken() { return csrfToken; }
    public void setCsrfToken(String csrfToken) { this.csrfToken = csrfToken; }

    public ApiResponse get(String path) { return send("GET", path, null, false); }
    public ApiResponse delete(String path) { return send("DELETE", path, "{}", true); }
    public ApiResponse post(String path, String json) { return send("POST", path, json, true); }
    public ApiResponse put(String path, String json) { return send("PUT", path, json, true); }
    public ApiResponse patch(String path, String json) { return send("PATCH", path, json, true); }

    public ApiResponse send(String method, String path, String body, boolean mutative) {
        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + normalize(path)))
                    .timeout(Duration.ofSeconds(18))
                    .header("Accept", "application/json, text/plain, */*")
                    .header("Accept-Charset", "UTF-8");
            if (mutative) {
                builder.header("Content-Type", "application/json; charset=UTF-8");
                if (csrfToken != null && !csrfToken.isBlank()) {
                    builder.header("X-CSRF-TOKEN", csrfToken);
                }
            }
            HttpRequest.BodyPublisher publisher = body == null
                    ? HttpRequest.BodyPublishers.noBody()
                    : HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8);
            builder.method(method, publisher);
            HttpResponse<String> response = client.send(builder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            return new ApiResponse(response.statusCode(), response.body(), response.headers());
        } catch (IOException e) {
            throw new ApiException(0, "No se pudo conectar con el servidor administrativo. Verifica que el backend esté levantado.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException(0, "La solicitud fue interrumpida.");
        } catch (IllegalArgumentException e) {
            throw new ApiException(0, "URL de API inválida: " + baseUrl);
        }
    }

    public String query(Map<String, String> params) {
        if (params == null || params.isEmpty()) return "";
        StringJoiner sj = new StringJoiner("&", "?", "");
        params.forEach((k, v) -> sj.add(enc(k) + "=" + enc(v == null ? "" : v)));
        return sj.toString();
    }

    public void refreshCsrf() {
        ApiResponse res = get(EndpointRegistry.AUTH_CSRF);
        if (res.ok()) {
            String token = com.importease.admin.util.JsonUtil.value(res.body(), "csrfToken");
            if (token == null || token.isBlank()) token = com.importease.admin.util.JsonUtil.value(res.body(), "token");
            if (token != null && !token.isBlank()) csrfToken = token;
        }
    }

    public static String json(Map<String, ?> values) {
        StringJoiner sj = new StringJoiner(",", "{", "}");
        values.forEach((k, v) -> sj.add("\"" + escape(k) + "\":" + toJsonValue(v)));
        return sj.toString();
    }

    private static String toJsonValue(Object v) {
        if (v == null) return "null";
        if (v instanceof Number || v instanceof Boolean) return String.valueOf(v);
        return "\"" + escape(String.valueOf(v)) + "\"";
    }

    public static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }

    public static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    private static String normalize(String path) { return path.startsWith("/") ? path : "/" + path; }
}
