package com.importease.proyecto.service.inicio;

import com.importease.proyecto.dto.SeguimientoDTO;
import com.importease.proyecto.dto.SiguienteAccionDTO;
import com.importease.proyecto.model.Borrador;
import com.importease.proyecto.model.Importacion;
import com.importease.proyecto.service.ImportacionServicio;
import com.importease.proyecto.service.NotificacionServicio;
import com.importease.proyecto.service.SeguimientoServicio;
import com.importease.proyecto.service.SiguienteAccionServicio;
import com.importease.proyecto.service.documentos.DocumentoFlujoServicio;
import com.importease.proyecto.service.importacion.ImportacionFlujoServicio;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Arma el modelo visual del nuevo Inicio de ImportEase.
 * Reutiliza servicios existentes y evita lógica de presentación en el JSP.
 */
public class DashboardInicioServicio {

    private static final List<String> DOCUMENTOS_REQUERIDOS = java.util.Arrays.asList(
        "FACTURA_COMERCIAL",
        "BILL_OF_LADING",
        "CERTIFICADO_ORIGEN"
    );

    private final SeguimientoServicio seguimientoServicio;
    private final SiguienteAccionServicio siguienteAccionServicio;
    private final ImportacionServicio importacionServicio;
    private final DocumentoFlujoServicio documentoFlujoServicio;
    private final ImportacionFlujoServicio importacionFlujoServicio;

    public DashboardInicioServicio() {
        this.seguimientoServicio = new SeguimientoServicio();
        this.siguienteAccionServicio = new SiguienteAccionServicio();
        this.importacionServicio = new ImportacionServicio();
        this.documentoFlujoServicio = new DocumentoFlujoServicio();
        this.importacionFlujoServicio = new ImportacionFlujoServicio();
    }

    public Map<String, Object> construir(int usuarioId) {
        Map<String, Object> vm = new LinkedHashMap<>();

        SeguimientoDTO seguimiento = safeSeguimiento(usuarioId);
        Borrador borrador = safeBorrador(usuarioId);
        boolean hayBorrador = borrador != null;
        SiguienteAccionDTO siguienteAccion = safeSiguienteAccion(seguimiento);
        List<Importacion> importaciones = importacionServicio.listarPorUsuario(usuarioId);

        int activas = 0;
        int finalizadas = 0;
        int documentosPendientes = 0;

        List<Map<String, String>> eventos = new ArrayList<>();
        List<Map<String, String>> documentos = new ArrayList<>();

        for (Importacion imp : importaciones) {
            String estado = normalize(imp.getEstado());
            boolean finalizada = "NACIONALIZADA".equals(estado);
            boolean cancelada = "CANCELADA".equals(estado);
            boolean activa = !finalizada && !cancelada;

            if (activa) {
                activas++;
                if (!tieneDocumentosCompletos(usuarioId, imp.getId())) {
                    documentosPendientes++;
                }
            } else if (finalizada) {
                finalizadas++;
            }

            if (eventos.size() < 3) {
                eventos.add(buildEventoImportacion(imp));
            }

            if (documentos.size() < 3) {
                for (Map<String, String> docItem : buildDocumentosImportacion(usuarioId, imp)) {
                    if (documentos.size() >= 3) {
                        break;
                    }
                    documentos.add(docItem);
                }
            }
        }

        if (hayBorrador) {
            activas += 1;
        }

        List<Map<String, Object>> notificaciones = safeNotificaciones(usuarioId);
        int alertasCriticas = 0;
        List<Map<String, String>> cambios = new ArrayList<>();

        if (seguimiento != null && !seguimiento.isSinImportacion()) {
            cambios.add(buildCambioSeguimiento(seguimiento, hayBorrador));
        }

        if (siguienteAccion != null) {
            cambios.add(buildCambioSiguienteAccion(siguienteAccion, seguimiento));
        }

        for (Map<String, Object> alerta : notificaciones) {
            String tipo = normalize(extract(alerta.get("tipo")));
            if ("INFO".equals(tipo)) {
                continue;
            }
            alertasCriticas++;
            if (cambios.size() < 3) {
                cambios.add(buildCambioAlerta(alerta));
            }
        }

        if (eventos.isEmpty()) {
            eventos.add(buildVacio("Sin eventos recientes", "Tu actividad aparecerá aquí cuando crees tu primera importación.", "•", "slate", "seguimiento.jsp"));
        }

        if (documentos.isEmpty()) {
            documentos.add(buildVacio("Sin documentos recientes", "Los últimos archivos cargados se mostrarán aquí.", "DOC", "blue", "evaluacion.jsp?entry=new&step=1"));
        }

        if (cambios.isEmpty()) {
            cambios.add(buildVacio("Sin cambios pendientes", "Cuando avances el asistente verás aquí el paso actual y la próxima acción.", "→", "violet", "evaluacion.jsp?entry=new&step=1"));
        }

        vm.put("seguimiento", seguimiento);
        vm.put("siguienteAccion", siguienteAccion);
        vm.put("hayBorrador", hayBorrador);
        vm.put("activas", activas);
        vm.put("finalizadas", finalizadas);
        vm.put("documentosPendientes", documentosPendientes);
        vm.put("alertas", alertasCriticas);
        vm.put("resumenes", buildResumenes(activas, finalizadas, documentosPendientes, alertasCriticas));
        vm.put("eventos", eventos);
        vm.put("documentos", documentos);
        vm.put("cambios", cambios);
        vm.put("accesosRapidos", buildAccesosRapidos());
        return vm;
    }

    private SeguimientoDTO safeSeguimiento(int usuarioId) {
        try {
            return seguimientoServicio.construir(usuarioId, null);
        } catch (Exception e) {
            SeguimientoDTO dto = new SeguimientoDTO();
            dto.setSinImportacion(true);
            dto.setEstadoLabel("Sin importaciones");
            dto.setHeroBannerTitulo("Bienvenido a ImportEase");
            dto.setSiguientePasoTitulo("Nueva Importación");
            dto.setSiguientePasoDesc("Te ayudamos a importar paso a paso.");
            dto.setSiguientePasoUrl("evaluacion.jsp?entry=new&step=1");
            return dto;
        }
    }

    private Borrador safeBorrador(int usuarioId) {
        try {
            return importacionFlujoServicio.obtenerBorrador(usuarioId);
        } catch (Exception ignored) {
            return null;
        }
    }

    private SiguienteAccionDTO safeSiguienteAccion(SeguimientoDTO seguimiento) {
        if (seguimiento == null || seguimiento.isSinImportacion() || seguimiento.getNumeroOperacion() <= 0) {
            return null;
        }
        try {
            return siguienteAccionServicio.calcularSiguienteAccion(seguimiento.getNumeroOperacion());
        } catch (Exception ignored) {
            return null;
        }
    }

    private List<Map<String, Object>> safeNotificaciones(int usuarioId) {
        try {
            return NotificacionServicio.obtenerNotificacionesCriticas(usuarioId);
        } catch (Exception ignored) {
            return Collections.emptyList();
        }
    }

    private boolean tieneDocumentosCompletos(int usuarioId, int importacionId) {
        try {
            List<Map<String, Object>> documentos = documentoFlujoServicio.listarDocumentos(usuarioId, String.valueOf(importacionId));
            if (documentos == null || documentos.isEmpty()) {
                return false;
            }
            java.util.Set<String> encontrados = new java.util.HashSet<>();
            for (Map<String, Object> doc : documentos) {
                String tipo = normalize(String.valueOf(doc.get("tipo_documento")));
                if (!tipo.isEmpty()) {
                    encontrados.add(tipo);
                }
            }
            return encontrados.containsAll(DOCUMENTOS_REQUERIDOS);
        } catch (Exception ignored) {
            return false;
        }
    }

    private List<Map<String, String>> buildDocumentosImportacion(int usuarioId, Importacion imp) {
        List<Map<String, String>> items = new ArrayList<>();
        try {
            List<Map<String, Object>> docs = documentoFlujoServicio.listarDocumentos(usuarioId, String.valueOf(imp.getId()));
            if (docs == null || docs.isEmpty()) {
                return items;
            }
            for (Map<String, Object> doc : docs) {
                if (items.size() >= 3) {
                    break;
                }
                String tipo = normalize(String.valueOf(doc.get("tipo_documento")));
                String label = friendlyDocumentType(tipo);
                String fecha = extract(doc.get("fecha_subida"));
                items.add(feedItem(
                    "DOC",
                    label,
                    safe(imp.getProductoDesc(), "Importación #" + imp.getId()),
                    fecha.isBlank() ? "Cargado recientemente" : fecha,
                    "blue",
                    "seguimiento.jsp?operacionId=" + imp.getId()
                ));
            }
        } catch (Exception ignored) {
            // Se degrada silenciosamente en la vista.
        }
        return items;
    }

    private Map<String, String> buildEventoImportacion(Importacion imp) {
        String estado = normalize(imp.getEstado());
        boolean finalizada = "NACIONALIZADA".equals(estado);
        boolean cancelada = "CANCELADA".equals(estado);
        String tone = finalizada ? "green" : cancelada ? "rose" : "blue";
        String symbol = finalizada ? "✓" : cancelada ? "!" : "↗";
        String subtitle = friendlyState(estado);
        String meta = formatDate(imp.getFechaCreacion());
        if (meta.isBlank()) {
            meta = "Actividad reciente";
        }
        return feedItem(
            symbol,
            safe(imp.getProductoDesc(), "Importación sin nombre"),
            subtitle,
            meta,
            tone,
            "seguimiento.jsp?operacionId=" + imp.getId()
        );
    }

    private Map<String, String> buildCambioSeguimiento(SeguimientoDTO seguimiento, boolean hayBorrador) {
        String title = hayBorrador ? "Borrador reanudable" : ("Paso " + seguimiento.getPasoActualNumero() + " de 8");
        String subtitle = hayBorrador
            ? safe(seguimiento.getSiguientePasoTitulo(), "Tu cotización está lista para continuar.")
            : safe(seguimiento.getSiguientePasoDesc(), "Sigue avanzando en tu importación.");
        String meta = hayBorrador
            ? safe(seguimiento.getEstadoLabel(), "Borrador activo")
            : seguimiento.getProgresoTexto();
        String href = safe(seguimiento.getSiguientePasoUrl(), "evaluacion.jsp?entry=new&step=1");
        return feedItem("→", title, subtitle, meta, toneFromBadge(safe(seguimiento.getEstadoBadgeColor(), "blue")), href);
    }

    private Map<String, String> buildCambioSiguienteAccion(SiguienteAccionDTO accion, SeguimientoDTO seguimiento) {
        String subtitle = safe(accion.getMotivo(), "Sigue completando tu importación.");
        String meta = "Paso " + accion.getPaso() + " · " + safe(accion.getPrioridad(), "MEDIA");
        String href = seguimiento != null && !safe(seguimiento.getSiguientePasoUrl(), "").isBlank()
            ? seguimiento.getSiguientePasoUrl()
            : "evaluacion.jsp?step=" + accion.getPaso();
        return feedItem("✦", safe(accion.getAccion(), "Próxima acción"), subtitle, meta, toneFromPriority(accion.getPrioridad()), href);
    }

    private Map<String, String> buildCambioAlerta(Map<String, Object> alerta) {
        String titulo = safe(extract(alerta.get("titulo")), "Alerta crítica");
        String mensaje = safe(extract(alerta.get("mensaje")), "Revisa tus documentos y permisos.");
        String operacion = extract(alerta.get("operacionId"));
        String meta = "Sistema";
        if (!"null".equals(operacion) && !"0".equals(operacion)) {
            meta = "Operación #" + operacion;
        }
        return feedItem("!", titulo, mensaje, meta, "rose", "seguimiento.jsp");
    }

    private Map<String, String> buildVacio(String titulo, String subtitulo, String symbol, String tone, String href) {
        return feedItem(symbol, titulo, subtitulo, "", tone, href);
    }

    private List<Map<String, String>> buildResumenes(int activas, int finalizadas, int documentosPendientes, int alertasCriticas) {
        List<Map<String, String>> resumenes = new ArrayList<>();
        resumenes.add(summaryCard("Importaciones activas", String.valueOf(activas), "Procesos en curso", "blue", "+"));
        resumenes.add(summaryCard("Importaciones finalizadas", String.valueOf(finalizadas), "Listas para seguimiento", "green", "✓"));
        resumenes.add(summaryCard("Documentos pendientes", String.valueOf(documentosPendientes), "Aún faltan archivos", "amber", "DOC"));
        resumenes.add(summaryCard("Alertas", String.valueOf(alertasCriticas), "Revisión sugerida", "rose", "!"));
        return resumenes;
    }

    private List<Map<String, String>> buildAccesosRapidos() {
        List<Map<String, String>> accesos = new ArrayList<>();
        accesos.add(quickLink("+", "Nueva Importación", "Abre el asistente guiado", "evaluacion.jsp?entry=new&step=1", "blue"));
        accesos.add(quickLink("≡", "Mis Importaciones", "Revisa tu historial y progreso", "seguimiento.jsp", "violet"));
        accesos.add(quickLink("✦", "Aprender", "Explora cursos y guías", "aprender.jsp", "teal"));
        accesos.add(quickLink("?", "Ayuda", "Resuelve dudas rápidamente", "ayuda.jsp", "amber"));
        return accesos;
    }

    private Map<String, String> summaryCard(String title, String value, String caption, String tone, String symbol) {
        Map<String, String> card = new LinkedHashMap<>();
        card.put("title", title);
        card.put("value", value);
        card.put("caption", caption);
        card.put("tone", tone);
        card.put("symbol", symbol);
        return card;
    }

    private Map<String, String> quickLink(String symbol, String title, String subtitle, String href, String tone) {
        Map<String, String> link = new LinkedHashMap<>();
        link.put("symbol", symbol);
        link.put("title", title);
        link.put("subtitle", subtitle);
        link.put("href", href);
        link.put("tone", tone);
        return link;
    }

    private Map<String, String> feedItem(String symbol, String title, String subtitle, String meta, String tone, String href) {
        Map<String, String> item = new LinkedHashMap<>();
        item.put("symbol", symbol);
        item.put("title", title);
        item.put("subtitle", subtitle);
        item.put("meta", meta);
        item.put("tone", tone);
        item.put("href", href);
        return item;
    }

    private String friendlyDocumentType(String type) {
        if ("FACTURA_COMERCIAL".equals(type)) {
            return "Factura comercial";
        }
        if ("BILL_OF_LADING".equals(type)) {
            return "Bill of Lading / AWB";
        }
        if ("CERTIFICADO_ORIGEN".equals(type)) {
            return "Certificado de origen";
        }
        if (type == null || type.isBlank()) {
            return "Documento";
        }
        return type.replace('_', ' ');
    }

    private String friendlyState(String state) {
        if (state == null || state.isBlank()) {
            return "Borrador";
        }
        switch (state) {
            case "BORRADOR":
            case "COTIZACION":
                return "Borrador";
            case "PENDIENTE_DOCS":
                return "Documentos pendientes";
            case "LISTA_DESPACHO":
                return "Lista para despacho";
            case "NACIONALIZADA":
                return "Finalizada";
            case "CANCELADA":
                return "Cancelada";
            default:
                return state.replace('_', ' ');
        }
    }

    private String toneFromBadge(String badge) {
        if (badge == null) {
            return "blue";
        }
        switch (badge.toLowerCase(Locale.ROOT)) {
            case "green":
                return "green";
            case "orange":
            case "amber":
                return "amber";
            case "red":
            case "rose":
                return "rose";
            case "purple":
            case "violet":
                return "violet";
            case "gray":
            case "slate":
                return "slate";
            default:
                return "blue";
        }
    }

    private String toneFromPriority(String priority) {
        if (priority == null) {
            return "amber";
        }
        switch (priority.toUpperCase(Locale.ROOT)) {
            case "LOW":
                return "green";
            case "HIGH":
                return "rose";
            default:
                return "amber";
        }
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toUpperCase(Locale.ROOT);
    }

    private String safe(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }

    private String extract(Object value) {
        if (value == null) {
            return "";
        }
        String text = String.valueOf(value).trim();
        return "null".equalsIgnoreCase(text) ? "" : text;
    }

    private String formatDate(Timestamp timestamp) {
        if (timestamp == null) {
            return "";
        }
        return new SimpleDateFormat("dd/MM/yyyy", new Locale("es", "PE")).format(new Date(timestamp.getTime()));
    }
}
