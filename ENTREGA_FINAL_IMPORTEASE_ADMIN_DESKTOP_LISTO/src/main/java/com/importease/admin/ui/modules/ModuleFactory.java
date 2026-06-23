package com.importease.admin.ui.modules;

import com.importease.admin.config.AppConfig;
import com.importease.admin.security.AuthSession;
import com.importease.admin.service.ServiceRegistry;

public final class ModuleFactory {
    private ModuleFactory() {}

    public static AdminModuleView users(AuthSession s) {
        return new UsuariosView(s);
    }
    public static AdminModuleView roles(AuthSession s) {
        return new RolesPermisosView(s);
    }
    public static AdminModuleView expedients(AuthSession s) {
        return new ExpedientesView(s);
    }
    public static AdminModuleView documents(AuthSession s) {
        return new DocumentosView(s);
    }
    public static AdminModuleView restrictions(AuthSession s) {
        return new RestriccionesView(s);
    }
    public static AdminModuleView entities(AuthSession s) {
        return new EntidadesView(s);
    }
    public static AdminModuleView sources(AuthSession s) {
        return new FuentesView(s);
    }
    public static AdminModuleView catalogs(AuthSession s) {
        return new CatalogosView(s);
    }
    public static AdminModuleView content(AuthSession s) {
        return new ContenidoWebView(s);
    }
    public static AdminModuleView audit(AuthSession s) {
        return new AuditoriaView(s);
    }
    public static AdminModuleView reports(AuthSession s) {
        return new ReportesView(s);
    }
    public static AdminModuleView config(AuthSession s, AppConfig c) {
        return new ConfiguracionView(s, c);
    }
}
