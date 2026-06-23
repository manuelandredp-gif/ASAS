package com.importease.proyecto.service.importacion;

import com.importease.proyecto.dto.DocumentoOperacionResultadoDTO;
import com.importease.proyecto.model.Borrador;
import com.importease.proyecto.model.EstadoImportacion;
import com.importease.proyecto.model.HsCode;
import com.importease.proyecto.model.Importacion;
import com.importease.proyecto.repository.BorradorRepositorio;
import com.importease.proyecto.repository.HsCodeRepositorio;
import com.importease.proyecto.repository.ImportacionRepositorio;
import com.importease.proyecto.service.AduanasServicio;
import com.importease.proyecto.service.AuditoriaServicio;
import com.importease.proyecto.service.CalculadoraTributaria;
import com.importease.proyecto.service.ConexionDB;
import com.importease.proyecto.service.LoggerUtil;
import com.importease.proyecto.service.ImportacionServicio;
import com.importease.proyecto.service.TipoCambioServicio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ImportacionFlujoServicio {
    private final ImportacionRepositorio importacionRepositorio;
    private final BorradorRepositorio borradorRepositorio;
    private final ImportacionServicio importacionServicio;
    private final AduanasServicio aduanasServicio;
    private final HsCodeRepositorio hsCodeRepositorio = new HsCodeRepositorio();
    private final TipoCambioServicio tipoCambioServicio = new TipoCambioServicio();

    public ImportacionFlujoServicio() {
        this(new ImportacionRepositorio(), new BorradorRepositorio(), new ImportacionServicio(), new AduanasServicio());
    }

    ImportacionFlujoServicio(ImportacionRepositorio importacionRepositorio,
                             BorradorRepositorio borradorRepositorio,
                             ImportacionServicio importacionServicio,
                             AduanasServicio aduanasServicio) {
        this.importacionRepositorio = importacionRepositorio;
        this.borradorRepositorio = borradorRepositorio;
        this.importacionServicio = importacionServicio;
        this.aduanasServicio = aduanasServicio;
    }

    public void avanzarAListaDespacho(int usuarioId, int importacionId, String sessionId, String remoteAddr, String userAgent) throws Exception {
        Importacion importacion = requireOwnedImportacion(usuarioId, importacionId);
        String estadoActual = importacion.getEstado();
        if (!"DOCS_PENDIENTES".equals(estadoActual)) {
            throw new IllegalArgumentException("Solo se puede avanzar a Lista para Despacho desde Documentos Pendientes. Estado actual: " + estadoActual);
        }

        if (!importacionServicio.cambiarEstado(importacionId, EstadoImportacion.LISTA_DESPACHO.name())) {
            throw new IllegalStateException("Faltan documentos obligatorios o error en el servidor.");
        }

        AuditoriaServicio.registrar(
            usuarioId,
            "CAMBIO_ESTADO",
            "operaciones",
            importacionId,
            "Operacion #" + importacionId + " avanzada a LISTA_DESPACHO (documentos verificados exitosamente).",
            remoteAddr,
            userAgent
        );

        try {
            aduanasServicio.generarExpediente(
                usuarioId,
                sessionId,
                Map.of("operacionId", String.valueOf(importacionId)),
                remoteAddr,
                userAgent
            );
        } catch (Exception e) {
            LoggerUtil.warn("Error al recalcular DTA tras avance: " + e.getMessage());
        }
    }

    public void cambiarEstado(int usuarioId, int importacionId, String nuevoEstado, String sessionId, String remoteAddr, String userAgent) throws Exception {
        if (nuevoEstado == null || nuevoEstado.isBlank()) {
            throw new IllegalArgumentException("nuevoEstado es requerido");
        }

        Importacion importacion = requireOwnedImportacion(usuarioId, importacionId);
        String estadoActual = importacion.getEstado();
        ImportacionStateMachine stateMachine = new ImportacionStateMachine();
        if (!stateMachine.permite(estadoActual, nuevoEstado)) {
            throw new IllegalArgumentException("Transicion de estado no permitida. De " + estadoActual + " solo se permite: " + stateMachine.describirPermitidos(estadoActual));
        }

        if (!importacionServicio.cambiarEstado(importacionId, nuevoEstado)) {
            throw new IllegalStateException("No se pudo actualizar el estado");
        }

        AuditoriaServicio.registrar(
            usuarioId,
            "CAMBIO_ESTADO",
            "operaciones",
            importacionId,
            "Operacion #" + importacionId + " cambio de estado a " + nuevoEstado,
            remoteAddr,
            userAgent
        );

        if ("NACIONALIZADA".equals(nuevoEstado)) {
            try {
                aduanasServicio.generarExpediente(
                    usuarioId,
                    sessionId,
                    Map.of("operacionId", String.valueOf(importacionId)),
                    remoteAddr,
                    userAgent
                );
            } catch (Exception e) {
                LoggerUtil.warn("Error al actualizar expediente tras nacionalizacion: " + e.getMessage());
            }
        }
    }

    public DocumentoOperacionResultadoDTO registrarDocumentoOperacion(int usuarioId, int importacionId, String tipo) throws Exception {
        if (tipo == null || (!"FACTURA_COMERCIAL".equals(tipo) && !"BILL_OF_LADING".equals(tipo) && !"CERTIFICADO_ORIGEN".equals(tipo))) {
            throw new IllegalArgumentException("Tipo de documento no valido o no autorizado");
        }

        requireOwnedImportacion(usuarioId, importacionId);

        try (Connection con = ConexionDB.obtenerConexion()) {
            boolean success = importacionRepositorio.marcarDocumentoSubido(con, importacionId, tipo);
            boolean tieneArchivos = importacionRepositorio.tieneArchivoDocumento(con, importacionId, tipo);
            String warning = success && !tieneArchivos ? "Documento marcado pero sin archivo adjunto" : null;
            return new DocumentoOperacionResultadoDTO(success, warning, tieneArchivos);
        }
    }

    public boolean guardarBorrador(int usuarioId, int pasoActual, String jsonBorrador) {
        return borradorRepositorio.guardarBorrador(usuarioId, pasoActual, jsonBorrador);
    }

    public Borrador obtenerBorrador(int usuarioId) {
        return borradorRepositorio.obtenerBorrador(usuarioId);
    }

    public boolean eliminarBorrador(int usuarioId) {
        return borradorRepositorio.eliminarBorrador(usuarioId);
    }

    public Map<String, Object> calcularCostosReferenciales(String hsCodeRaw, String tipoRaw, String fobRaw, String fleteRaw, String seguroRaw, String incotermRaw) {
        BigDecimal fob = parseDecimal(fobRaw);
        BigDecimal flete = parseDecimal(fleteRaw);
        BigDecimal seguro = parseDecimal(seguroRaw);
        String incoterm = incotermRaw == null || incotermRaw.isBlank() ? "FOB" : incotermRaw.trim().toUpperCase();
        List<String> assumptions = new ArrayList<>();

        if (fob.compareTo(BigDecimal.ZERO) > 0 && !"CIF".equals(incoterm)) {
            if (flete.compareTo(BigDecimal.ZERO) <= 0) {
                flete = estimarFlete(fob, tipoRaw);
                assumptions.add("Flete estimado referencial porque no fue declarado.");
            }
            if (seguro.compareTo(BigDecimal.ZERO) <= 0) {
                seguro = estimarSeguro(fob, flete);
                assumptions.add("Seguro estimado al 1% sobre FOB + flete, con minimo referencial.");
            }
        }

        BigDecimal tc = tipoCambioServicio.obtenerTipoCambio();
        if (tc == null || tc.compareTo(BigDecimal.ZERO) <= 0) {
            tc = new BigDecimal("3.75");
            assumptions.add("Tipo de cambio fallback usado por indisponibilidad temporal de fuente.");
        }

        String hsCode = hsCodeRaw == null ? "" : hsCodeRaw.replaceAll("[^0-9]", "");
        HsCode hs = hsCode.isBlank() ? null : hsCodeRepositorio.obtenerPorCodigo(hsCode);
        BigDecimal cif = "CIF".equals(incoterm) ? fob : fob.add(flete).add(seguro);
        BigDecimal adValorem = BigDecimal.ZERO;
        BigDecimal igv = BigDecimal.ZERO;
        BigDecimal ipm = BigDecimal.ZERO;
        BigDecimal percepcion = BigDecimal.ZERO;
        BigDecimal tributos = BigDecimal.ZERO;

        if (hs != null) {
            CalculadoraTributaria.ResultadoTributario res = CalculadoraTributaria.calcularImpuestos(
                hs,
                null,
                fob,
                flete,
                seguro,
                "CHINA",
                tc,
                incoterm,
                false
            );
            cif = safe(res.getCif());
            adValorem = safe(res.getArancel());
            igv = safe(res.getIgv());
            ipm = safe(res.getIpm());
            percepcion = safe(res.getPercepcion());
            tributos = safe(res.getTotalImpuestos());
        } else {
            assumptions.add("Estimacion parcial: falta confirmar partida arancelaria para calcular tributos exactos.");
        }

        BigDecimal gastos = estimarGastosOperativos(fob);
        BigDecimal totalUsd = cif.add(tributos).add(gastos);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("currency", "USD");
        result.put("displayCurrency", "PEN");
        result.put("tipoCambio", tc);
        result.put("fobUsd", fob);
        result.put("fleteUsd", flete);
        result.put("seguroUsd", seguro);
        result.put("cifUsd", cif);
        result.put("adValoremUsd", adValorem);
        result.put("igvUsd", igv);
        result.put("ipmUsd", ipm);
        result.put("percepcionUsd", percepcion);
        result.put("tributosUsd", tributos);
        result.put("gastosOperativosUsd", gastos);
        result.put("totalUsd", totalUsd);
        BigDecimal totalPen = totalUsd.multiply(tc).setScale(2, RoundingMode.HALF_UP);
        result.put("totalPen", totalPen);
        result.put("calculationStatus", hs == null ? "PARTIAL" : "COMPLETE");
        result.put("classificationStatus", hs == null ? "PENDING" : "CONFIRMED_OR_SUGGESTED");
        if (fob.compareTo(BigDecimal.ZERO) > 0 && totalPen.compareTo(new BigDecimal("1")) < 0) {
            assumptions.add("El monto total queda muy bajo por la escala reducida de la operación; revisa FOB, flete y tributos aplicables.");
        }
        result.put("assumptions", assumptions);
        result.put("source", "ImportacionFlujoServicio");
        return result;
    }

    public Map<String, Object> calcularCronograma(String hsCodeRaw, String tipoRaw, String fobRaw, String riesgoRaw, String documentosRaw, String permisosRaw, String clasificacionRaw, String cantidadRaw) {
        BigDecimal fob = parseDecimal(fobRaw);
        BigDecimal cantidad = parseDecimal(cantidadRaw);
        int riesgo = parseInt(riesgoRaw);
        String hsCode = hsCodeRaw == null ? "" : hsCodeRaw.replaceAll("[^0-9]", "");
        String tipo = tipoRaw == null ? "PERSONAL" : tipoRaw.trim().toUpperCase();
        boolean documentosPendientes = parseBoolean(documentosRaw);
        boolean permisos = parseBoolean(permisosRaw) || requiereControlSectorial(hsCode);
        boolean clasificacionPendiente = parseBoolean(clasificacionRaw) || hsCode.isBlank();

        int embarqueMin = 3;
        int embarqueMax = fob.compareTo(new BigDecimal("2000")) > 0 || "COMERCIAL".equals(tipo) ? 6 : 5;
        int llegadaMin = 1;
        int llegadaMax = 1;
        int aduanaMin = 4;
        int aduanaMax = 7;
        int internoMin = 2;
        int internoMax = 3;
        int entregaMin = 2;
        int entregaMax = 2;

        if (riesgo > 60) {
            aduanaMin += 3;
            aduanaMax += 5;
        } else if (riesgo > 25) {
            aduanaMin += 1;
            aduanaMax += 2;
        }
        if (permisos) {
            aduanaMin += 2;
            aduanaMax += 4;
        }
        if (cantidad.compareTo(new BigDecimal("50")) > 0 || "COMERCIAL".equals(tipo)) {
            aduanaMax += 2;
            internoMax += 1;
        }

        List<Map<String, Object>> etapas = new ArrayList<>();
        List<String> advertencias = new ArrayList<>();
        if (clasificacionPendiente) {
            etapas.add(etapa("Confirmacion de partida arancelaria", "Validar subtipo y subpartida antes de comprar", 1, 3, "amber", "!", "Clasificacion incompleta"));
            advertencias.add("La clasificacion no esta confirmada; el cronograma puede variar.");
        }
        if (documentosPendientes) {
            etapas.add(etapa("Preparacion documental", "Reunir factura, packing list y documento de transporte", 1, 2, "blue", "D", "Documentos obligatorios pendientes"));
        }
        if (permisos) {
            etapas.add(etapa("Gestion de permiso sectorial", "Revisar autorizacion o certificado en entidad competente", 3, 7, "amber", "P", "Permiso o revision sectorial detectada"));
            advertencias.add("Hay permisos o revisiones sectoriales que pueden ampliar el plazo.");
        }
        etapas.add(etapa("Embarque y transporte", "Salida desde proveedor", embarqueMin, embarqueMax, "blue", ">"));
        etapas.add(etapa("Llegada al puerto del Callao", "Arribo al Peru", llegadaMin, llegadaMax, "blue", "o"));
        etapas.add(etapa("Nacionalizacion aduanera", "Revision documental y canal probable", aduanaMin, aduanaMax, "green", "v"));
        etapas.add(etapa("Transporte interno", "Traslado a destino", internoMin, internoMax, "amber", ">"));
        etapas.add(etapa("Entrega final", "Cierre de la operacion", entregaMin, entregaMax, "amber", "□"));

        int totalMin = 0;
        int totalMax = 0;
        for (Map<String, Object> etapa : etapas) {
            totalMin += ((Number) etapa.get("diasMin")).intValue();
            totalMax += ((Number) etapa.get("diasMax")).intValue();
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalMinDias", totalMin);
        result.put("totalMaxDias", totalMax);
        result.put("totalMin", totalMin);
        result.put("totalMax", totalMax);
        result.put("totalLabel", totalMin + " a " + totalMax + " días hábiles");
        result.put("etapas", etapas);
        result.put("advertencias", advertencias);
        result.put("clasificacionPendiente", clasificacionPendiente);
        result.put("documentosPendientes", documentosPendientes);
        result.put("permisos", permisos);
        result.put("riesgo", riesgo);
        result.put("source", "ImportacionFlujoServicio");
        return result;
    }

    public Map<String, Object> calcularCronograma(String hsCodeRaw, String tipoRaw, String fobRaw, String riesgoRaw) {
        BigDecimal fob = parseDecimal(fobRaw);
        int riesgo = parseInt(riesgoRaw);
        String hsCode = hsCodeRaw == null ? "" : hsCodeRaw.replaceAll("[^0-9]", "");
        String tipo = tipoRaw == null ? "PERSONAL" : tipoRaw.trim().toUpperCase();

        int embarqueMin = 3;
        int embarqueMax = fob.compareTo(new BigDecimal("2000")) > 0 || "COMERCIAL".equals(tipo) ? 6 : 5;
        int llegadaMin = 1;
        int llegadaMax = 1;
        int aduanaMin = 4;
        int aduanaMax = 7;
        int internoMin = 2;
        int internoMax = 3;
        int entregaMin = 2;
        int entregaMax = 2;

        if (riesgo > 60) {
            aduanaMin += 3;
            aduanaMax += 5;
        } else if (riesgo > 25) {
            aduanaMin += 1;
            aduanaMax += 2;
        }

        if (requiereControlSectorial(hsCode)) {
            aduanaMin += 2;
            aduanaMax += 4;
        }

        List<Map<String, Object>> etapas = new ArrayList<>();
        etapas.add(etapa("Embarque y transporte", "Salida desde proveedor", embarqueMin, embarqueMax, "blue", "↗"));
        etapas.add(etapa("Llegada al puerto del Callao", "Arribo al Perú", llegadaMin, llegadaMax, "blue", "◉"));
        etapas.add(etapa("Nacionalización aduanera", "Revisión documental", aduanaMin, aduanaMax, "green", "✓"));
        etapas.add(etapa("Transporte interno", "Traslado a destino", internoMin, internoMax, "amber", "↗"));
        etapas.add(etapa("Entrega final", "Cierre de la operación", entregaMin, entregaMax, "amber", "□"));

        int totalMin = embarqueMin + llegadaMin + aduanaMin + internoMin + entregaMin;
        int totalMax = embarqueMax + llegadaMax + aduanaMax + internoMax + entregaMax;

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalMin", totalMin);
        result.put("totalMax", totalMax);
        result.put("totalLabel", totalMin + " a " + totalMax + " días hábiles");
        result.put("etapas", etapas);
        result.put("source", "ImportacionFlujoServicio");
        return result;
    }

    public boolean eliminarImportacion(int usuarioId, int importacionId) throws SQLException {
        Importacion importacion = requireOwnedImportacion(usuarioId, importacionId);
        if (importacion == null) {
            return false;
        }

        try (Connection con = ConexionDB.obtenerConexion()) {
            con.setAutoCommit(false);
            try {
                boolean deleted = importacionRepositorio.eliminarPorId(con, importacionId, usuarioId);
                if (!deleted) {
                    con.rollback();
                    return false;
                }
                con.commit();
                return true;
            } catch (SQLException e) {
                try {
                    con.rollback();
                } catch (SQLException ignored) {
                    // rollback best-effort
                }
                throw e;
            }
        }
    }

    private Importacion requireOwnedImportacion(int usuarioId, int importacionId) throws SQLException {
        if (usuarioId <= 0) {
            throw new IllegalArgumentException("usuarioId requerido");
        }
        if (importacionId <= 0) {
            throw new IllegalArgumentException("ID de operacion invalido");
        }

        try (Connection con = ConexionDB.obtenerConexion()) {
            Importacion importacion = importacionRepositorio.buscarPorId(con, importacionId);
            if (importacion == null || importacion.getUsuarioId() != usuarioId) {
                throw new SecurityException("No autorizado para modificar este recurso");
            }
            return importacion;
        }
    }

    private Map<String, Object> etapa(String titulo, String subtitulo, int min, int max, String tono, String icono) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("titulo", titulo);
        item.put("subtitulo", subtitulo);
        item.put("diasMin", min);
        item.put("diasMax", max);
        item.put("duracion", min == max ? min + " día" + (min == 1 ? "" : "s") : min + " a " + max + " días");
        item.put("tono", tono);
        item.put("icono", icono);
        return item;
    }

    private Map<String, Object> etapa(String titulo, String subtitulo, int min, int max, String tono, String icono, String motivo) {
        Map<String, Object> item = etapa(titulo, subtitulo, min, max, tono, icono);
        item.put("nombre", titulo);
        item.put("descripcion", subtitulo);
        item.put("motivo", motivo);
        item.put("minDias", min);
        item.put("maxDias", max);
        item.put("duracionTexto", min == max ? min + " día" + (min == 1 ? "" : "s") : min + " a " + max + " días");
        return item;
    }

    private boolean requiereControlSectorial(String hsCode) {
        if (hsCode == null || hsCode.length() < 2) {
            return false;
        }
        return hsCode.startsWith("30") ||
            hsCode.startsWith("33") ||
            hsCode.startsWith("851713") ||
            hsCode.startsWith("8525") ||
            hsCode.startsWith("8526") ||
            hsCode.startsWith("8528") ||
            hsCode.startsWith("01") ||
            hsCode.startsWith("02") ||
            hsCode.startsWith("03") ||
            hsCode.startsWith("04") ||
            hsCode.startsWith("05") ||
            hsCode.startsWith("06") ||
            hsCode.startsWith("07") ||
            hsCode.startsWith("08") ||
            hsCode.startsWith("09") ||
            hsCode.startsWith("10") ||
            hsCode.startsWith("11") ||
            hsCode.startsWith("12") ||
            hsCode.startsWith("13") ||
            hsCode.startsWith("14");
    }

    private BigDecimal parseDecimal(String value) {
        if (value == null || value.isBlank()) {
            return BigDecimal.ZERO;
        }
        try {
            return new BigDecimal(value.replace(",", ".").replaceAll("[^0-9.-]", ""));
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    private int parseInt(String value) {
        if (value == null || value.isBlank()) {
            return 0;
        }
        try {
            return Integer.parseInt(value.replaceAll("[^0-9-]", ""));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private BigDecimal estimarFlete(BigDecimal fob, String tipo) {
        BigDecimal rate = "COMERCIAL".equalsIgnoreCase(tipo) ? new BigDecimal("0.12") : new BigDecimal("0.18");
        BigDecimal min = "COMERCIAL".equalsIgnoreCase(tipo) ? new BigDecimal("80") : new BigDecimal("15");
        return fob.multiply(rate).max(min).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal estimarSeguro(BigDecimal fob, BigDecimal flete) {
        return fob.add(flete).multiply(new BigDecimal("0.01")).max(new BigDecimal("1")).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal estimarGastosOperativos(BigDecimal fob) {
        if (fob.compareTo(new BigDecimal("2000")) > 0) {
            return new BigDecimal("180.00");
        }
        if (fob.compareTo(new BigDecimal("200")) > 0) {
            return new BigDecimal("60.00");
        }
        return new BigDecimal("25.00");
    }

    private BigDecimal safe(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    private boolean parseBoolean(String value) {
        if (value == null) {
            return false;
        }
        String text = value.trim().toLowerCase();
        return "true".equals(text) || "1".equals(text) || "si".equals(text) || "yes".equals(text);
    }
}
