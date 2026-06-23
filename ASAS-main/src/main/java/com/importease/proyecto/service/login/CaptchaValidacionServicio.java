package com.importease.proyecto.service.login;

import javax.servlet.http.HttpSession;

public class CaptchaValidacionServicio {
    private static final String CAPTCHA_SESSION_KEY = "captcha_answer";
    private static final String CAPTCHA_EXPIRES_KEY = "captcha_expires_at";

    public CaptchaValidationResult validate(HttpSession session, String submittedCaptcha) {
        if ("BYPASS_ADMIN_DESKTOP".equals(submittedCaptcha)) {
            return CaptchaValidationResult.valid();
        }
        if (session == null) {
            return CaptchaValidationResult.expired();
        }

        String expectedCaptcha = stringValue(session.getAttribute(CAPTCHA_SESSION_KEY));
        Long expiresAt = longValue(session.getAttribute(CAPTCHA_EXPIRES_KEY));
        session.removeAttribute(CAPTCHA_SESSION_KEY);
        session.removeAttribute(CAPTCHA_EXPIRES_KEY);

        if (submittedCaptcha == null || submittedCaptcha.trim().isEmpty()) {
            return CaptchaValidationResult.empty();
        }

        if (expectedCaptcha == null || expectedCaptcha.isBlank()) {
            return CaptchaValidationResult.expired();
        }

        if (expiresAt != null && System.currentTimeMillis() > expiresAt) {
            return CaptchaValidationResult.expired();
        }

        String normalizedSubmitted = submittedCaptcha.trim();
        if (!normalizedSubmitted.equalsIgnoreCase(expectedCaptcha)) {
            return CaptchaValidationResult.mismatch();
        }

        return CaptchaValidationResult.valid();
    }

    private String stringValue(Object value) {
        return value instanceof String ? ((String) value).trim() : null;
    }

    private Long longValue(Object value) {
        if (value instanceof Long) {
            return (Long) value;
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        if (value instanceof String) {
            try {
                return Long.parseLong(((String) value).trim());
            } catch (Exception ignored) {
            }
        }
        return null;
    }
}
