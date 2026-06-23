package com.importease.admin.service;

public final class CaptchaInfo {
    private final String captchaId;
    private final String imageBase64;

    public CaptchaInfo(String captchaId, String imageBase64) {
        this.captchaId = captchaId;
        this.imageBase64 = imageBase64;
    }

    public String getCaptchaId() {
        return captchaId;
    }

    public String getImageBase64() {
        return imageBase64;
    }
}
