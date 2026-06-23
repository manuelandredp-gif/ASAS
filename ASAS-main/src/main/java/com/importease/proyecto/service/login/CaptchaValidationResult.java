package com.importease.proyecto.service.login;

public final class CaptchaValidationResult {
    public enum Reason {
        VALID,
        EMPTY,
        EXPIRED,
        MISMATCH
    }

    private final boolean valid;
    private final Reason reason;

    private CaptchaValidationResult(boolean valid, Reason reason) {
        this.valid = valid;
        this.reason = reason;
    }

    public static CaptchaValidationResult valid() {
        return new CaptchaValidationResult(true, Reason.VALID);
    }

    public static CaptchaValidationResult empty() {
        return new CaptchaValidationResult(false, Reason.EMPTY);
    }

    public static CaptchaValidationResult expired() {
        return new CaptchaValidationResult(false, Reason.EXPIRED);
    }

    public static CaptchaValidationResult mismatch() {
        return new CaptchaValidationResult(false, Reason.MISMATCH);
    }

    public boolean isValid() {
        return valid;
    }

    public Reason getReason() {
        return reason;
    }
}
