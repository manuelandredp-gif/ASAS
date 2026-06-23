package com.importease.proyecto.service.importacion;

import com.importease.proyecto.dto.CotizacionRequestDTO;
import com.importease.proyecto.dto.CotizacionResponseDTO;
import com.importease.proyecto.dto.ValidationIssueDTO;
import com.importease.proyecto.model.EstadoImportacion;
import com.importease.proyecto.model.Importacion;
import com.importease.proyecto.service.ImportacionServicio;
import com.importease.proyecto.repository.BorradorRepositorio;
import com.importease.proyecto.repository.ImportacionRepositorio;
import com.importease.proyecto.service.AduanasServicio;
import com.importease.proyecto.service.ConexionDB;
import com.importease.proyecto.service.HtmlUtil;
import com.importease.proyecto.service.LoggerUtil;
import com.importease.proyecto.service.aduanas.RestrictionSeverity;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CotizacionServicio {
    private final ImportacionServicio importacionServicio;
    private final ImportacionRepositorio importacionRepositorio;
    private final BorradorRepositorio borradorRepositorio;
    private final AduanasServicio aduanasServicio;

    public CotizacionServicio() {
        this(new ImportacionServicio(), new ImportacionRepositorio(), new BorradorRepositorio(), new AduanasServicio());
    }

    CotizacionServicio(ImportacionServicio importacionServicio,
                       ImportacionRepositorio importacionRepositorio,
                       BorradorRepositorio borradorRepositorio,
                       AduanasServicio aduanasServicio) {
        this.importacionServicio = importacionServicio;
        this.importacionRepositorio = importacionRepositorio;
        this.borradorRepositorio = borradorRepositorio;
        this.aduanasServicio = aduanasServicio;
    }

    public CotizacionResponseDTO procesar(int usuarioId, CotizacionRequestDTO request) throws Exception {
        if (request == null) {
            throw new IllegalArgumentException("La solicitud de cotización no puede estar vacía.");
        }

        CotizacionResponseDTO responseDTO = new CotizacionResponseDTO();
        List<ValidationIssueDTO> issues = new ArrayList<>();
        boolean hasBlockingIssues = false;
        boolean calculationComplete = true;
        boolean realOperation = request.isRealOperation();

        String hsCode = trim(request.getHsCode());
        String fobStr = trim(request.getFob());
        String fleteStr = trim(request.getFlete());
        String seguroStr = trim(request.getSeguro());
        String tipo = request.getTipoRuta() != null ? request.getTipoRuta() : (request.getTipo() != null ? request.getTipo() : "COMERCIAL");
        String incoterm = request.getIncoterm() != null ? request.getIncoterm() : "FOB";
        String ruc = trim(request.getRuc());
        String productoDesc = HtmlUtil.escapeHtml(trim(request.getProductoDesc()));
        String paisOrigen = HtmlUtil.escapeHtml(trim(request.getPaisOrigen()));
        boolean usado = Boolean.parseBoolean(String.valueOf(request.getUsado()));

        BigDecimal fob = BigDecimal.ZERO;
        BigDecimal flete = BigDecimal.ZERO;
        BigDecimal seguro = BigDecimal.ZERO;
        List<String> assumptions = new ArrayList<>();

        if ("COMERCIAL".equalsIgnoreCase(tipo) && isBlank(ruc)) {
            addIssue(
                issues,
                "RUC_REQUIRED",
                "opRuc",
                realOperation ? "RED" : "AMBER",
                "Necesitas un número de RUC para una importación comercial.",
                "Registro de importador",
                "Ingresa el RUC de tu empresa. Si solo estás simulando, puedes dejarlo pendiente.",
                "El RUC valida la condición formal del importador ante SUNAT.",
                "Ley General de Aduanas",
                "SUNAT",
                realOperation,
                true
            );
            if (realOperation) hasBlockingIssues = true;
        }

        if (isBlank(fobStr)) {
            calculationComplete = false;
            addIssue(
                issues,
                "FOB_REQUIRED",
                "logFob",
                realOperation ? "RED" : "AMBER",
                "Falta el valor FOB de compra.",
                "Costos de importación",
                "Ingresa el monto de tu factura o proforma. Si solo estás simulando, puedes dejarlo pendiente.",
                "El valor FOB es la base principal para el cálculo de tributos aduaneros.",
                "Valoración Aduanera",
                "Aduanas",
                realOperation,
                true
            );
            if (realOperation) hasBlockingIssues = true;
        } else {
            try {
                fob = new BigDecimal(fobStr.replace(",", "."));
                if (fob.compareTo(BigDecimal.ZERO) <= 0) {
                    calculationComplete = false;
                    addIssue(
                        issues,
                        "FOB_INVALID",
                        "logFob",
                        realOperation ? "RED" : "AMBER",
                        "El valor del producto debe ser mayor a cero.",
                        "Costos de importación",
                        "Verifica el monto ingresado.",
                        "Toda mercancía de importación tiene un valor aduanero superior a cero.",
                        "Valoración Aduanera",
                        "Aduanas",
                        realOperation,
                        true
                    );
                    if (realOperation) hasBlockingIssues = true;
                }
            } catch (NumberFormatException ex) {
                calculationComplete = false;
                addIssue(
                    issues,
                    "FOB_FORMAT_ERROR",
                    "logFob",
                    "RED",
                    "El formato del valor FOB no es válido.",
                    "Costos de importación",
                    "Asegúrate de ingresar solo números (ej. 1500.50).",
                    "Los valores monetarios deben ser numéricos.",
                    "Validación",
                    "Sistema",
                    realOperation,
                    true
                );
                if (realOperation) hasBlockingIssues = true;
            }
        }

        if (calculationComplete && fob.compareTo(BigDecimal.ZERO) > 0 && !"CIF".equalsIgnoreCase(incoterm)) {
            if (isBlank(fleteStr)) {
                flete = estimarFlete(fob, tipo);
                assumptions.add("Flete estimado referencial porque no fue declarado por el usuario.");
            }
            if (isBlank(seguroStr)) {
                seguro = estimarSeguro(fob, flete);
                assumptions.add("Seguro estimado al 1% sobre FOB + flete, con mínimo referencial.");
            }
        }

        if (!isBlank(fleteStr)) {
            try {
                flete = new BigDecimal(fleteStr.replace(",", "."));
            } catch (NumberFormatException ex) {
                calculationComplete = false;
                addIssue(
                    issues,
                    "FLETE_FORMAT_ERROR",
                    "logFlete",
                    "RED",
                    "Formato de flete no válido.",
                    "Costos",
                    "Usa solo números.",
                    "Validación",
                    "Sistema",
                    "Sistema",
                    realOperation,
                    true
                );
                if (realOperation) hasBlockingIssues = true;
            }
        }

        if (!isBlank(seguroStr)) {
            try {
                seguro = new BigDecimal(seguroStr.replace(",", "."));
            } catch (NumberFormatException ex) {
                calculationComplete = false;
                addIssue(
                    issues,
                    "SEGURO_FORMAT_ERROR",
                    "logSeguro",
                    "RED",
                    "Formato de seguro no válido.",
                    "Costos",
                    "Usa solo números.",
                    "Validación",
                    "Sistema",
                    "Sistema",
                    realOperation,
                    true
                );
                if (realOperation) hasBlockingIssues = true;
            }
        }

        if (isBlank(hsCode) || hsCode.length() < 4) {
            calculationComplete = false;
            addIssue(
                issues,
                "HS_REQUIRED",
                "selectedHS",
                realOperation ? "RED" : "AMBER",
                "Aún no has seleccionado un Código Arancelario (HS Code).",
                "Clasificación Arancelaria",
                "Vuelve al Paso 3 y selecciona la partida que más se ajuste a tu producto.",
                "El HS Code determina el porcentaje exacto de impuestos a pagar.",
                "Arancel de Aduanas",
                "Aduanas",
                realOperation,
                true
            );
            if (realOperation) hasBlockingIssues = true;
        } else {
            if (evaluarRestricciones(hsCode, issues, realOperation)) {
                hasBlockingIssues = true;
            }
        }

        if (isBlank(incoterm)) {
            addIssue(
                issues,
                "INCOTERM_REQUIRED",
                "opIncoterm",
                realOperation ? "RED" : "AMBER",
                "Falta definir el Incoterm.",
                "Términos de envío",
                "Selecciona cómo se acordó el envío de la mercancía.",
                "El incoterm determina si el flete internacional y seguro ya están incluidos en el pago al proveedor.",
                "Incoterms 2020",
                "CCI",
                realOperation,
                true
            );
            if (realOperation) hasBlockingIssues = true;
        }

        responseDTO.setValidationIssues(issues);
        responseDTO.setCanSimulate(true);
        responseDTO.setCanConfirm(!hasBlockingIssues);
        responseDTO.setHasBlockingIssues(hasBlockingIssues);
        responseDTO.setCalculationComplete(calculationComplete);
        responseDTO.setCalculationStatus(calculationComplete ? "COMPLETE" : "INCOMPLETE");

        if (realOperation && hasBlockingIssues) {
            return responseDTO;
        }

        if (!realOperation && (isBlank(hsCode) || hsCode.length() < 4)) {
            Map<String, Object> partialBreakdown = new ImportacionFlujoServicio()
                .calcularCostosReferenciales(hsCode, tipo, fobStr, fleteStr, seguroStr, incoterm);
            responseDTO.setImportacion(null);
            responseDTO.setCostBreakdown(partialBreakdown);
            return responseDTO;
        }

        Importacion importacion = realOperation
            ? importacionServicio.generarOperacion(usuarioId, hsCode, fob, flete, seguro, tipo, productoDesc, paisOrigen, incoterm, usado)
            : importacionServicio.simularOperacion(usuarioId, hsCode, fob, flete, seguro, tipo, productoDesc, paisOrigen, incoterm, usado);

        if (realOperation) {
            registrarConfirmacion(usuarioId, importacion);
            borrarBorrador(usuarioId);
        }

        responseDTO.setImportacion(importacion);
        responseDTO.setCostBreakdown(construirDesgloseCostos(importacion, assumptions, calculationComplete, hsCode));
        return responseDTO;
    }

    private boolean evaluarRestricciones(String hsCode, List<ValidationIssueDTO> issues, boolean realOperation) {
        try (Connection con = ConexionDB.obtenerConexion()) {
            Map<String, Object> resDetalles = aduanasServicio.obtenerDetallesRestriccion(con, hsCode);
            if (resDetalles == null || resDetalles.isEmpty()) {
                return false;
            }

            RestrictionSeverity severity = RestrictionSeverity.fromString((String) resDetalles.get("severidadRestriccion"));
            boolean restringida = Boolean.TRUE.equals(resDetalles.get("restringida"));
            boolean requierePermiso = Boolean.TRUE.equals(resDetalles.get("requierePermiso"));
            if (!restringida && !requierePermiso) {
                return false;
            }

            String entidad = firstNonBlank(
                (String) resDetalles.get("entidadesControl"),
                (String) resDetalles.get("entidadControl"),
                "Aduanas"
            );
            String baseLegal = firstNonBlank(
                (String) resDetalles.get("baseLegal"),
                (String) resDetalles.get("leyAduanera"),
                "Arancel de Aduanas"
            );

            if (severity == RestrictionSeverity.CRITICAL) {
                addIssue(
                    issues,
                    "HS_PROHIBITED",
                    "selectedHS",
                    "RED",
                    "Este producto aparece como prohibido o de ingreso no permitido. Puedes revisar esta simulación para aprender el motivo, pero no podrás confirmarla como operación real.",
                    "Permisos",
                    "Revisa la restricción detectada, cambia el producto o consulta una alternativa permitida antes de preparar una importación real.",
                    "Está legalmente prohibida su nacionalización.",
                    baseLegal,
                    entidad,
                    realOperation,
                    true
                );
                return realOperation;
            }

            if (severity == RestrictionSeverity.PERMISSION_REQUIRED) {
                addIssue(
                    issues,
                    "HS_RESTRICTED",
                    "selectedHS",
                    realOperation ? "RED" : "AMBER",
                    "Este producto requiere permisos especiales de " + entidad + ".",
                    "Permisos",
                    "Si confirmas esta operación, asegúrate de gestionar el permiso (SUCE) en la VUCE. En simulación, puedes ignorarlo.",
                    "Para ingresar al país, el Estado requiere que " + entidad + " valide la mercancía.",
                    baseLegal,
                    entidad,
                    realOperation,
                    true
                );
                return realOperation;
            }

            addIssue(
                issues,
                "HS_REVIEW",
                "selectedHS",
                "AMBER",
                "Este producto requiere revisión adicional antes de confirmarse.",
                "Permisos",
                firstNonBlank((String) resDetalles.get("accionRecomendada"), "Revisa el trámite referencial antes de continuar."),
                firstNonBlank((String) resDetalles.get("restriccionesTexto"), "Se detectó una observación referencial."),
                baseLegal,
                entidad,
                false,
                true
            );
            return false;
        } catch (Exception e) {
            LoggerUtil.warn("No se pudo evaluar la restricción del HS Code " + hsCode + ": " + e.getMessage());
            return false;
        }
    }

    private void registrarConfirmacion(int usuarioId, Importacion importacion) {
        try (Connection con = ConexionDB.obtenerConexion()) {
            importacionRepositorio.registrarHistorialEstado(
                con,
                importacion.getId(),
                EstadoImportacion.COTIZACION.name(),
                "CREACION_EXPEDIENTE",
                "Operación confirmada desde el asistente (Wizard).",
                usuarioId
            );
        } catch (Exception e) {
            LoggerUtil.error("No se pudo registrar el historial de creación del expediente", e);
        }
    }

    private void borrarBorrador(int usuarioId) {
        try {
            borradorRepositorio.eliminarBorrador(usuarioId);
        } catch (Exception e) {
            LoggerUtil.error("No se pudo eliminar el borrador tras confirmar la operación", e);
        }
    }

    private void addIssue(List<ValidationIssueDTO> issues,
                          String code,
                          String field,
                          String severity,
                          String userMessage,
                          String location,
                          String suggestedAction,
                          String technicalDetail,
                          String legalBasis,
                          String authority,
                          boolean blocking,
                          boolean simulationAllowed) {
        issues.add(new ValidationIssueDTO(code, field, severity, userMessage, location, suggestedAction, technicalDetail, legalBasis, authority, blocking, simulationAllowed));
    }

    private BigDecimal estimarFlete(BigDecimal fob, String tipo) {
        BigDecimal rate = "COMERCIAL".equalsIgnoreCase(tipo) ? new BigDecimal("0.12") : new BigDecimal("0.18");
        BigDecimal min = "COMERCIAL".equalsIgnoreCase(tipo) ? new BigDecimal("80") : new BigDecimal("15");
        return fob.multiply(rate).max(min).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal estimarSeguro(BigDecimal fob, BigDecimal flete) {
        return fob.add(flete).multiply(new BigDecimal("0.01")).max(new BigDecimal("1")).setScale(2, RoundingMode.HALF_UP);
    }

    private Map<String, Object> construirDesgloseCostos(Importacion imp, List<String> assumptions, boolean complete, String hsCode) {
        Map<String, Object> data = new LinkedHashMap<>();
        if (imp == null) {
            data.put("calculationStatus", "PARTIAL");
            data.put("assumptions", assumptions);
            return data;
        }
        BigDecimal tc = safe(imp.getTipoCambioBD());
        if (tc.compareTo(BigDecimal.ZERO) <= 0) {
            tc = new BigDecimal("3.75");
        }
        BigDecimal fob = safe(imp.getValorFobBD());
        BigDecimal flete = safe(imp.getFleteBD());
        BigDecimal seguro = safe(imp.getSeguroBD());
        BigDecimal cif = safe(imp.getValorCifBD());
        BigDecimal adValorem = safe(imp.getMontoAdValoremBD());
        BigDecimal igv = safe(imp.getMontoIgvBD());
        BigDecimal ipm = safe(imp.getMontoIpmBD());
        BigDecimal percepcion = safe(imp.getMontoPercepcionBD());
        BigDecimal tributos = safe(imp.getTotalImpuestosBD());
        BigDecimal gastos = estimarGastosOperativos(fob);
        BigDecimal totalUsd = cif.add(tributos).add(gastos);

        data.put("currency", "USD");
        data.put("displayCurrency", "PEN");
        data.put("tipoCambio", tc);
        data.put("fobUsd", fob);
        data.put("fleteUsd", flete);
        data.put("seguroUsd", seguro);
        data.put("cifUsd", cif);
        data.put("adValoremUsd", adValorem);
        data.put("igvUsd", igv);
        data.put("ipmUsd", ipm);
        data.put("percepcionUsd", percepcion);
        data.put("tributosUsd", tributos);
        data.put("gastosOperativosUsd", gastos);
        data.put("totalUsd", totalUsd);
        BigDecimal totalPen = totalUsd.multiply(tc).setScale(2, RoundingMode.HALF_UP);
        data.put("totalPen", totalPen);
        data.put("calculationStatus", complete ? "COMPLETE" : "PARTIAL");
        data.put("classificationStatus", isBlank(hsCode) ? "PENDING" : "CONFIRMED_OR_SUGGESTED");
        if (fob.compareTo(BigDecimal.ZERO) > 0 && totalPen.compareTo(new BigDecimal("1")) < 0) {
            assumptions.add("El monto total queda muy bajo por la escala reducida de la operación; revisa FOB, flete y tributos aplicables.");
        }
        data.put("assumptions", assumptions);
        return data;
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

    private static String trim(String value) {
        return value == null ? null : value.trim();
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static String firstNonBlank(String primary, String secondary, String fallback) {
        if (!isBlank(primary)) return primary;
        if (!isBlank(secondary)) return secondary;
        return fallback;
    }

    private static String firstNonBlank(String primary, String fallback) {
        if (!isBlank(primary)) return primary;
        return fallback;
    }
}
