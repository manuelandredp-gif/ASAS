package com.importease.admin.api;

public final class EndpointRegistry {
    private EndpointRegistry() {}

    public static final String AUTH_LOGIN = "/api/admin/auth/login";
    public static final String AUTH_LOGOUT = "/api/admin/auth/logout";
    public static final String AUTH_ME = "/api/admin/auth/me";
    public static final String AUTH_CSRF = "/api/admin/auth/csrf";
    public static final String AUTH_CAPTCHA = "/api/admin/auth/captcha";
    public static final String AUTH_RESET = "/api/admin/auth/password-reset/request";
    public static final String DASHBOARD = "/api/admin/dashboard";
    public static final String HEALTH = "/api/admin/sistema/health";
    public static final String PING = "/api/admin/sistema/ping";
    public static final String USERS = "/api/admin/usuarios";
    public static final String ROLES = "/api/admin/roles";
    public static final String EXPEDIENTS = "/api/admin/expedientes";
    public static final String DOCUMENTS = "/api/admin/documentos";
    public static final String RESTRICTIONS = "/api/admin/restricciones";
    public static final String ENTITIES = "/api/admin/entidades";
    public static final String SOURCES = "/api/admin/fuentes";
    public static final String CATALOGS = "/api/admin/catalogos";
    public static final String CONTENT_GUIDES = "/api/admin/contenido/guias";
    public static final String CONTENT_FAQS = "/api/admin/contenido/faqs";
    public static final String CONTENT_GLOSSARY = "/api/admin/contenido/glosario";
    public static final String CONTENT_AVISOS = "/api/admin/contenido/avisos";
    public static final String AUDIT = "/api/admin/auditoria";
    public static final String AUDIT_EXPORT = "/api/admin/auditoria/exportar";
    public static final String REPORTS_EXPORT = "/api/admin/reportes/exportar";
    public static final String REPORTS_DATA = "/api/admin/reportes/datos";
    public static final String REPORTS_GENERATE = "/api/admin/reportes/generar";
    public static final String CONFIG = "/api/admin/configuracion";
}
