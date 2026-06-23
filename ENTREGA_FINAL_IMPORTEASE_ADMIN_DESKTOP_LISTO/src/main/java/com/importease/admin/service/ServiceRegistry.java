package com.importease.admin.service;

import com.importease.admin.api.ApiClient;
import com.importease.admin.config.AppConfig;
import com.importease.admin.service.impl.api.*;
import com.importease.admin.service.impl.dev.*;

public final class ServiceRegistry {
    private static String mode;
    private static AuthService authService;
    private static DashboardService dashboardService;
    private static UsuarioService usuarioService;
    private static RolPermisoService rolPermisoService;
    private static ExpedienteService expedienteService;
    private static DocumentoService documentoService;
    private static RestriccionService restriccionService;
    private static EntidadService entidadService;
    private static FuenteService fuenteService;
    private static CatalogoService catalogoService;
    private static ContenidoWebService contenidoWebService;
    private static AuditoriaService auditoriaService;
    private static ReporteService reporteService;
    private static ConfiguracionService configuracionService;

    private ServiceRegistry() {}

    public static void initialize(AppConfig config) {
        mode = config.getAppMode();
        System.out.println("🔧 [ServiceRegistry] Inicializando en modo: " + mode);

        if ("DEV".equals(mode)) {
            // Inicializar base de datos en memoria para el modo DEV
            MockDatabase.initialize();

            authService = new DevAuthService();
            dashboardService = new DevDashboardService();
            usuarioService = new DevUsuarioService();
            rolPermisoService = new DevRolPermisoService();
            expedienteService = new DevExpedienteService();
            documentoService = new DevDocumentoService();
            restriccionService = new DevRestriccionService();
            entidadService = new DevEntidadService();
            fuenteService = new DevFuenteService();
            catalogoService = new DevCatalogoService();
            contenidoWebService = new DevContenidoWebService();
            auditoriaService = new DevAuditoriaService();
            reporteService = new DevReporteService();
            configuracionService = new DevConfiguracionService(config);
        } else {
            ApiClient api = new ApiClient(config.getApiBaseUrl());

            authService = new ApiAuthService(api);
            dashboardService = new ApiDashboardService(api);
            usuarioService = new ApiUsuarioService(api);
            rolPermisoService = new ApiRolPermisoService(api);
            expedienteService = new ApiExpedienteService(api);
            documentoService = new ApiDocumentoService(api);
            restriccionService = new ApiRestriccionService(api);
            entidadService = new ApiEntidadService(api);
            fuenteService = new ApiFuenteService(api);
            catalogoService = new ApiCatalogoService(api);
            contenidoWebService = new ApiContenidoWebService(api);
            auditoriaService = new ApiAuditoriaService(api);
            reporteService = new ApiReporteService(api);
            configuracionService = new ApiConfiguracionService(api, config);
        }
    }

    public static String getMode() { return mode; }
    public static AuthService getAuthService() { return authService; }
    public static DashboardService getDashboardStats() { return dashboardService; } // or getDashboardService()
    public static DashboardService getDashboardService() { return dashboardService; }
    public static UsuarioService getUsuarioService() { return usuarioService; }
    public static RolPermisoService getRolPermisoService() { return rolPermisoService; }
    public static ExpedienteService getExpedienteService() { return expedienteService; }
    public static DocumentoService getDocumentoService() { return documentoService; }
    public static RestriccionService getRestriccionService() { return restriccionService; }
    public static EntidadService getEntidadService() { return entidadService; }
    public static FuenteService getFuenteService() { return fuenteService; }
    public static CatalogoService getCatalogoService() { return catalogoService; }
    public static ContenidoWebService getContenidoWebService() { return contenidoWebService; }
    public static AuditoriaService getAuditoriaService() { return auditoriaService; }
    public static ReporteService getReporteService() { return reporteService; }
    public static ConfiguracionService getConfiguracionService() { return configuracionService; }
}
