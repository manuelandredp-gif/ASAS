package com.importease.admin.service;

public interface AuthService {
    CaptchaInfo getCaptcha() throws Exception;
    String login(String email, String password, String captchaId, String captchaAnswer) throws Exception;
    boolean requestPasswordReset(String email) throws Exception;
    void logout() throws Exception;
}
