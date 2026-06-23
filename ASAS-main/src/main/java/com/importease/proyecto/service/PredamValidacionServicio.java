package com.importease.proyecto.service;

import com.importease.proyecto.model.Importacion;
import com.importease.proyecto.repository.PredamValidacionRepositorio;
import com.google.gson.Gson;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class PredamValidacionServicio {

    private static final PredamValidacionRepositorio repositorio = new PredamValidacionRepositorio();

    public static void validate(Connection con, Importacion imp) throws PredamValidacionException {
        List<String> missingFields = new ArrayList<>();
        List<ValidationErrorDetail> validationErrors = new ArrayList<>();

        checkImporterIdentity(con, imp, missingFields, validationErrors);
        checkCoreOperationFields(imp, missingFields, validationErrors);

        if (imp.getValorFob() < 1.0) {
            missingFields.add("Valor FOB invalido (Debe ser mayor o igual a 1 USD)");
            validationErrors.add(new ValidationErrorDetail(
                "valorFob", "BLOCKING",
                "El valor de compra antes de envío y seguro (FOB) debe ser mayor o igual a 1 USD.",
                "Valor FOB menor a 1.0 USD.",
                "Reglamento de Valoración Aduanera.",
                "SUNAT",
                "Modifica el valor de compra (FOB) del producto para que represente una transacción real.",
                true, "REGULATORY_RULE", "2026-06-14"
            ));
        }
        // QA-006: FOB maximum validation
        if (imp.getValorFob() > 10_000_000) {
            missingFields.add("Valor FOB excede el maximo permitido (10,000,000 USD)");
            validationErrors.add(new ValidationErrorDetail(
                "valorFob", "BLOCKING",
                "El valor de compra antes de envío y seguro (FOB) excede el máximo permitido para simulación automática.",
                "Valor FOB excede el límite de 10,000,000 USD.",
                "Directivas de control de montos y operaciones excepcionales SUNAT.",
                "SUNAT",
                "Si tu operación supera los 10 millones de dólares, puede requerir validación documental y asesoría personalizada con un agente de aduanas.",
                true, "SYSTEM_RULE", "2026-06-14"
            ));
        }
        if (imp.getHsCode() == null || !imp.getHsCode().trim().matches("\\d{6,10}")) {
            missingFields.add("HS Code (Subpartida arancelaria) invalido (Debe tener entre 6 y 10 digitos)");
            validationErrors.add(new ValidationErrorDetail(
                "hsCode", "BLOCKING",
                "El código arancelario del producto (HS Code) no es válido (debe tener entre 6 y 10 dígitos numéricos).",
                "HS Code no cumple el formato esperado.",
                "Arancel de Aduanas del Perú y nomenclatura arancelaria SUNAT.",
                "SUNAT",
                "Busca tu código arancelario (HS Code) en el buscador o selecciona uno de las sugerencias automáticas.",
                true, "REGULATORY_RULE", "2026-06-14"
            ));
        }
        if (imp.getBlMasterId() == null) {
            missingFields.add("Documento de transporte no vinculado a la operacion");
            validationErrors.add(new ValidationErrorDetail(
                "blMasterId", "BLOCKING",
                "Falta asociar el documento de transporte a la operación.",
                "El ID del documento de transporte maestro es nulo.",
                "Ley General de Aduanas, Artículo 143.",
                "SUNAT",
                "Ingresa a la sección de documentos y vincula tu documento de transporte (BL o AWB).",
                true, "REGULATORY_RULE", "2026-06-14"
            ));
        }

        try {
            boolean hasManifiesto = repositorio.existeManifiesto(con, imp.getId());
            if (!hasManifiesto) {
                missingFields.add("Manifiesto de carga no registrado");
                validationErrors.add(new ValidationErrorDetail(
                    "manifiestoId", "BLOCKING",
                    "El manifiesto de carga no se encuentra registrado.",
                    "Manifiesto de carga ausente en base de datos.",
                    "Ley General de Aduanas, Artículos 103 y 104.",
                    "SUNAT",
                    "Verifica que los datos del manifiesto provistos por la naviera estén registrados en el expediente.",
                    true, "REGULATORY_RULE", "2026-06-14"
                ));
            }
        } catch (SQLException e) {
            LoggerUtil.warn("Error al verificar manifiesto de carga: " + e.getMessage());
        }

        boolean requiresPermit = NormalizadorUtil.looksRestricted(imp.getHsCode());
        checkMinimumDocuments(con, imp.getId(), requiresPermit, missingFields, validationErrors);

        // QA-004: Validación CITES para Especies Protegidas (SERFOR) — expandida
        String descLower = imp.getProductoDesc() != null ? imp.getProductoDesc().toLowerCase(Locale.ROOT) : "";
        String code = imp.getHsCode() != null ? imp.getHsCode().trim() : "";
        boolean isWood4407 = code.startsWith("4407");
        boolean citesDescription = descLower.contains("caoba") || descLower.contains("cedro")
                || descLower.contains("swietenia") || descLower.contains("cedrela")
                || descLower.contains("mahogany") || descLower.contains("ipé") || descLower.contains("ipe")
                || descLower.contains("palo rosa") || descLower.contains("rosewood")
                || descLower.contains("ébano") || descLower.contains("ebony")
                || descLower.contains("palissandre") || descLower.contains("cites");
        if (isWood4407 || citesDescription) {
            missingFields.add("⚠️ ALERTA CITES (SERFOR): El producto forestal (HS 4407) podría contener especies protegidas (Caoba/Swietenia, Cedro/Cedrela, Ipé, Palo Rosa, Ébano). Puede requerir presentar Certificado CITES de exportación oficial del país de origen.");
            validationErrors.add(new ValidationErrorDetail(
                "hsCode", "WARNING",
                "El producto de madera seleccionado podría requerir una validación forestal adicional.",
                "El producto forestal (HS 4407) puede estar afecto a regulación de flora silvestre (SERFOR).",
                "Reglamento de la Ley Forestal y de Fauna Silvestre Nro. 29763.",
                "SERFOR",
                "Revisa si cuentas con el Certificado CITES de exportación oficial del país de origen.",
                false, "REGULATORY_RULE", "2026-06-14"
            ));
        }

        // Error 21: Alerta cruzada MTC + DIGEMID para Equipos Médicos con Wi-Fi/Bluetooth
        if (code.startsWith("9018") || descLower.contains("medico") || descLower.contains("ecografo") || descLower.contains("clinico")) {
            boolean tieneInalambrico = descLower.contains("wifi") || descLower.contains("wi-fi") 
                    || descLower.contains("bluetooth") || descLower.contains("wireless") || descLower.contains("inalambrico");
            if (tieneInalambrico) {
                missingFields.add("⚠️ ALERTA CRUZADA (MTC + DIGEMID): Se ha detectado un dispositivo medico con antena Wi-Fi/Bluetooth. Puede requerir Homologacion de Equipos de Telecomunicaciones (MTC) ademas del Registro Sanitario (DIGEMID) según evaluación de la autoridad.");
                validationErrors.add(new ValidationErrorDetail(
                    "hsCode", "WARNING",
                    "Este dispositivo médico inalámbrico podría requerir una homologación adicional.",
                    "Equipo médico con antena inalámbrica puede requerir validación conjunta de MTC y DIGEMID.",
                    "Ley de Telecomunicaciones y Reglamento de DIGEMID.",
                    "MTC y DIGEMID",
                    "Verifica si el equipo cuenta con el certificado de homologación del MTC y registro sanitario.",
                    false, "REGULATORY_RULE", "2026-06-14"
                ));
            }
        }

        // QA-SEC-002: Verificar si los datos provienen de fuente simulada con baja confianza
        checkSimulatedDataWarning(con, imp);

        // QA-053: Verificar estado actual de la DAM en SUNAT si ya tiene número asignado
        checkDamStatusAtSunat(imp, missingFields, validationErrors);

        if (!missingFields.isEmpty()) {
            Map<String, Object> errorMap = new LinkedHashMap<>();
            errorMap.put("success", false);
            errorMap.put("errorCode", "PREDAM_VALIDATION_FAILED");
            errorMap.put("title", "Rechazo de Control de Precondiciones (PRE-DAM)");
            errorMap.put("message", "El expediente aduanero no cumple con las precondiciones normativas minimas para iniciar el despacho.");
            errorMap.put("missingFields", missingFields);
            errorMap.put("validationErrors", validationErrors);
            errorMap.put("severity", "BLOCKING");
            errorMap.put("sourceType", FuenteMetadataBuilder.TYPE_SYSTEM_RULE);
            errorMap.put("confidence", 1.0);

            try {
                String errorsJson = new Gson().toJson(validationErrors);
                ExpedienteAuditoriaServicio.registrarValidacion(
                        con,
                        imp.getId(),
                        "PREDAM_MINIMOS",
                        "RECHAZADO",
                        "BLOCKING",
                        missingFields,
                        errorsJson
                );
            } catch (Exception e) {
                LoggerUtil.warn("Error al registrar auditoria: " + e.getMessage());
            }
            throw new PredamValidacionException(errorMap);
        } else {
            try {
                ExpedienteAuditoriaServicio.registrarValidacion(
                        con,
                        imp.getId(),
                        "PREDAM_MINIMOS",
                        "APROBADO",
                        "INFO",
                        null,
                        "Validacion de precondiciones aprobada."
                );
            } catch (Exception e) {
                LoggerUtil.warn("Error al registrar auditoria: " + e.getMessage());
            }
        }
    }

    private static void checkImporterIdentity(Connection con, Importacion imp, List<String> missingFields, List<ValidationErrorDetail> validationErrors) {
        if (imp.getUsuarioId() <= 0) {
            missingFields.add("Importador o consignatario no identificado");
            validationErrors.add(new ValidationErrorDetail(
                "usuarioId", "BLOCKING",
                "No se ha podido identificar al importador de la operación.",
                "ID de usuario nulo o no válido para la operación.",
                "Ley General de Aduanas, Artículo 20 (Obligación de identificación del declarante).",
                "SUNAT",
                "Por favor, inicia sesión nuevamente o asocia un usuario válido a tu operación.",
                true, "SYSTEM_RULE", "2026-06-14"
            ));
            return;
        }

        try {
            Map<String, Object> userData = repositorio.obtenerDatosUsuario(con, imp.getUsuarioId());
            if (userData == null) {
                missingFields.add("Importador no registrado");
                validationErrors.add(new ValidationErrorDetail(
                    "usuarioId", "BLOCKING",
                    "El importador seleccionado no se encuentra registrado en el sistema.",
                    "No existe registro de usuario para el ID provisto.",
                    "Ley General de Aduanas, Artículo 20.",
                    "SUNAT",
                    "Por favor, regístrate o contacta a soporte si tu cuenta no existe.",
                    true, "SYSTEM_RULE", "2026-06-14"
                ));
                return;
            }

            String ruc = asString(userData.get("ruc"));
            boolean rucValidado = asBoolean(userData.get("ruc_validado"));
            String estadoRuc = asString(userData.get("estado_ruc"));
            String condicionRuc = asString(userData.get("condicion_ruc"));

            if (ruc == null || ruc.isBlank()) {
                missingFields.add("RUC del importador no registrado");
                validationErrors.add(new ValidationErrorDetail(
                    "ruc", "BLOCKING",
                    "Tu RUC no está registrado en tu perfil de usuario.",
                    "RUC ausente o vacío en el registro del importador.",
                    "Decreto Legislativo N° 943 (Ley del RUC) y Art. 143 de la LGA.",
                    "SUNAT",
                    "Ve a la configuración de tu cuenta y agrega tu número de RUC activo de 11 dígitos.",
                    true, "REGULATORY_RULE", "2026-06-14"
                ));
            }
            if (!isRucOperative(estadoRuc, condicionRuc, rucValidado)) {
                missingFields.add("RUC activo y habido requerido para generar PRE-DAM");
                validationErrors.add(new ValidationErrorDetail(
                    "ruc", "BLOCKING",
                    "El RUC registrado no se encuentra en estado Activo y Habido ante la SUNAT.",
                    "RUC inactivo o condición no habido en la base de datos de SUNAT.",
                    "Decreto Legislativo N° 943 y Reglamento de la Ley General de Aduanas.",
                    "SUNAT",
                    "Verifica el estado de tu RUC en el portal de SUNAT y asegúrate de regularizar tu condición de domicilio fiscal.",
                    true, "REGULATORY_RULE", "2026-06-14"
                ));
            }
        } catch (SQLException e) {
            LoggerUtil.warn("Error al verificar identidad del importador: " + e.getMessage());
            missingFields.add("Error interno al verificar identidad del importador (BD temporalmente no disponible)");
            validationErrors.add(new ValidationErrorDetail(
                "usuarioId", "BLOCKING",
                "Ocurrió un error interno al intentar verificar tu identidad con la base de datos.",
                "SQLException al verificar RUC: " + e.getMessage(),
                "Código de Procedimientos Administrativos.",
                "SISTEMA",
                "Intenta de nuevo en unos minutos. Si el problema persiste, contacta a soporte.",
                true, "SYSTEM_RULE", "2026-06-14"
            ));
        }

        try {
            Boolean existeDT = repositorio.existeDocumentoTransporteVinculado(con, imp.getId());
            if (existeDT != null && !existeDT) {
                missingFields.add("No hay documento de transporte vinculado al manifiesto de carga");
                validationErrors.add(new ValidationErrorDetail(
                    "documentoTransporte", "BLOCKING",
                    "No encontramos un documento de transporte asociado a la carga.",
                    "No existe documento de transporte vinculado al manifiesto.",
                    "Ley General de Aduanas, Artículo 103 (Manifiesto de carga y documentos que sustentan el ingreso).",
                    "SUNAT",
                    "Asocia un documento de transporte (BL o AWB) a tu operación en la sección de manifiestos.",
                    true, "REGULATORY_RULE", "2026-06-14"
                ));
            }
        } catch (SQLException e) {
            LoggerUtil.warn("Error al verificar documento de transporte: " + e.getMessage());
        }
    }

    private static void checkCoreOperationFields(Importacion imp, List<String> missingFields, List<ValidationErrorDetail> validationErrors) {
        if (imp.getProductoDesc() == null || imp.getProductoDesc().trim().isBlank()) {
            missingFields.add("Descripcion comercial del producto obligatoria");
            validationErrors.add(new ValidationErrorDetail(
                "productoDesc", "BLOCKING",
                "Falta escribir la descripción comercial del producto que vas a comprar.",
                "Descripción comercial del producto obligatoria.",
                "Reglamento de la Ley General de Aduanas, Artículo 115 (Datos indispensables).",
                "SUNAT",
                "Ingresa una descripción comercial clara del producto, indicando qué es y para qué sirve.",
                true, "REGULATORY_RULE", "2026-06-14"
            ));
        }
        if (imp.getPaisOrigen() == null || imp.getPaisOrigen().trim().isBlank()) {
            missingFields.add("Pais de origen o procedencia obligatorio");
            validationErrors.add(new ValidationErrorDetail(
                "paisOrigen", "BLOCKING",
                "Falta seleccionar el país donde se fabricó o desde donde se envía tu producto.",
                "País de origen o procedencia obligatorio.",
                "Reglamento de la Ley General de Aduanas, Artículo 115.",
                "SUNAT",
                "Selecciona el país de origen de la mercancía en el formulario.",
                true, "REGULATORY_RULE", "2026-06-14"
            ));
        }
        if (imp.getIncoterm() == null || imp.getIncoterm().trim().isBlank()) {
            missingFields.add("Incoterm obligatorio");
            validationErrors.add(new ValidationErrorDetail(
                "incoterm", "BLOCKING",
                "Condición de entrega internacional (Incoterm) requerida.",
                "Incoterm de entrega obligatorio.",
                "Reglas Incoterms 2020 de la Cámara de Comercio Internacional y valoración aduanera SUNAT.",
                "ICC / SUNAT",
                "Selecciona una condición de entrega internacional en las opciones de envío (ej. FOB, CIF).",
                true, "REGULATORY_RULE", "2026-06-14"
            ));
        }
        if (imp.getValorCif() <= 0) {
            missingFields.add("Valor CIF invalido (Debe ser mayor a 0)");
            validationErrors.add(new ValidationErrorDetail(
                "valorCif", "BLOCKING",
                "La base de cálculo de impuestos (CIF) no es válida.",
                "Valor CIF menor o igual a cero.",
                "Acuerdo del Valor de la OMC (Valoración aduanera) y Ley General de Aduanas.",
                "SUNAT",
                "Revisa los costos ingresados de producto, envío y seguro para que se pueda calcular la base CIF.",
                true, "REGULATORY_RULE", "2026-06-14"
            ));
        }
        if (imp.getTipoCambio() <= 0) {
            missingFields.add("Tipo de cambio invalido (Debe ser mayor a 0)");
            validationErrors.add(new ValidationErrorDetail(
                "tipoCambio", "BLOCKING",
                "El tipo de cambio de la moneda no es válido.",
                "Tipo de cambio diario de BCRP menor o igual a cero.",
                "Reglamento de la Ley General de Aduanas, Artículo 118 (Aplicación del tipo de cambio oficial).",
                "BCRP / SUNAT",
                "Espera unos segundos o ingresa un tipo de cambio referencial manual válido mayor a cero.",
                true, "SYSTEM_RULE", "2026-06-14"
            ));
        }
    }

    private static void checkMinimumDocuments(Connection con, int operacionId, boolean requiresPermit, List<String> missingFields, List<ValidationErrorDetail> validationErrors) {
        try {
            Map<String, Object> docs = repositorio.obtenerDocumentosMinimosOperacion(con, operacionId);
            if (docs != null) {
                boolean hasFactura = asBoolean(docs.get("documento_factura"));
                boolean hasBL = asBoolean(docs.get("documento_bl"));
                boolean hasPermit = asBoolean(docs.get("permiso_vuce_obtenido"));

                if (!hasFactura) {
                    missingFields.add("Factura Comercial obligatoria (no cargada)");
                    validationErrors.add(new ValidationErrorDetail(
                        "factura", "BLOCKING",
                        "No se ha encontrado la factura de compra de tu proveedor.",
                        "Factura comercial ausente en el expediente.",
                        "Reglamento de la Ley General de Aduanas, Artículo 115.",
                        "SUNAT",
                        "Sube el archivo PDF de la factura emitida por tu proveedor en la sección de Documentos.",
                        true, "REGULATORY_RULE", "2026-06-14"
                    ));
                }
                if (!hasBL) {
                    missingFields.add("Documento de Transporte (BL/AWB) obligatorio (no cargado)");
                    validationErrors.add(new ValidationErrorDetail(
                        "bl", "BLOCKING",
                        "Falta cargar el documento de transporte (BL o AWB) emitido por la naviera.",
                        "Documento de transporte principal no adjuntado.",
                        "Reglamento de la Ley General de Aduanas, Artículo 115.",
                        "SUNAT",
                        "Sube la copia del documento de transporte en la sección de Documentos.",
                        true, "REGULATORY_RULE", "2026-06-14"
                    ));
                }
                if (requiresPermit && !hasPermit) {
                    missingFields.add("Permiso de Internamiento Sectorial (VUCE) obligatorio para mercaderia restringida");
                    validationErrors.add(new ValidationErrorDetail(
                        "permisoVuce", "BLOCKING",
                        "El producto seleccionado requiere validación documental o un permiso sectorial.",
                        "No se adjuntó el documento de permiso sectorial obligatorio para mercancía restringida.",
                        "Reglamento de Mercancías Restringidas y Prohibidas de SUNAT y VUCE.",
                        "SUNAT / VUCE",
                        "Verifica si cuentas con el permiso sectorial de la entidad correspondiente y súbelo a la sección de Documentos.",
                        true, "REGULATORY_RULE", "2026-06-14"
                    ));
                }
            }
        } catch (SQLException e) {
            LoggerUtil.warn("Error al verificar documentos minimos en base de datos: " + e.getMessage());
        }

        if (requiresPermit) {
            try {
                Boolean existePermiso = repositorio.existePermisoSectorial(con, operacionId);
                if (!Boolean.TRUE.equals(existePermiso)) {
                    missingFields.add("Documento PERMISO_SECTORIAL no encontrado en documentos_importacion para mercaderia restringida");
                    validationErrors.add(new ValidationErrorDetail(
                        "permisoVuce", "BLOCKING",
                        "El producto de importación requiere un permiso sectorial específico.",
                        "Falta archivo PERMISO_SECTORIAL en documentos_importacion.",
                        "Reglamento de Mercancías Restringidas y Prohibidas de SUNAT y VUCE.",
                        "SUNAT / VUCE",
                        "Ve a la sección de documentos y sube el archivo correspondiente clasificado como PERMISO_SECTORIAL.",
                        true, "REGULATORY_RULE", "2026-06-14"
                    ));
                }
            } catch (SQLException e) {
                LoggerUtil.warn("Error al verificar permiso sectorial en documentos_importacion: " + e.getMessage());
            }
        }
    }

    private static void checkDamStatusAtSunat(Importacion imp, List<String> missingFields, List<ValidationErrorDetail> validationErrors) {
        String damNumber = imp.getNumeroDam();
        if (damNumber == null || damNumber.isBlank()) return;

        try {
            SunatDamScraperServicio scraper = new SunatDamScraperServicio();
            Map<String, Object> result = scraper.consultarEstadoDam(damNumber);
            Object estado = result.get("estado");
            if (estado != null) {
                String estadoStr = estado.toString();
                if ("OBSERVADO".equals(estadoStr) || "ANULADO".equals(estadoStr) || "RECHAZADO".equals(estadoStr)) {
                    missingFields.add("La DAM " + damNumber + " se encuentra " + estadoStr + " en SUNAT. Se requiere atender las observaciones antes de generar PRE-DAM.");
                    validationErrors.add(new ValidationErrorDetail(
                        "numeroDam", "BLOCKING",
                        "La declaración (DAM) " + damNumber + " registra observaciones en SUNAT. Requiere validación documental.",
                        "La DAM se encuentra en estado " + estadoStr + " según consulta externa SUNAT.",
                        "Procedimiento de Despacho General SUNAT DESPA-PG.01.",
                        "SUNAT",
                        "Revisa y atiende las observaciones ingresando al portal oficial de SUNAT o consulta con tu agente de aduanas.",
                        true, "REGULATORY_RULE", "2026-06-14"
                    ));
                } else if ("ERROR_CONSULTA".equals(estadoStr) || "TIMEOUT".equals(estadoStr)) {
                    LoggerUtil.warn("No se pudo verificar DAM " + damNumber + " en SUNAT: " + result.get("error"));
                }
            }
        } catch (Exception e) {
            LoggerUtil.warn("Error al consultar DAM " + damNumber + " en SUNAT: " + e.getMessage());
        }
    }

    private static void checkSimulatedDataWarning(Connection con, Importacion imp) {
        try {
            Map<String, Object> damData = repositorio.obtenerOrigenYConfianzaDam(con, imp.getId());
            if (damData != null) {
                String sourceType = asString(damData.get("source_type"));
                Double confidenceValue = asDouble(damData.get("confidence"));
                double confidence = confidenceValue != null ? confidenceValue : 1.0d;
                boolean isSimulated = "SIMULADO".equalsIgnoreCase(sourceType != null ? sourceType.trim() : "");
                boolean lowConfidence = confidenceValue != null && confidence < 0.30;
                if (isSimulated || lowConfidence) {
                    String warningMsg = isSimulated
                        ? "Datos simulados detectados (sourceType=SIMULADO). Los resultados son referenciales."
                        : "Datos con baja confianza detectados (confidence=" + String.format(Locale.ROOT, "%.2f", confidence) + "). Los resultados son referenciales.";
                    List<String> warnings = new ArrayList<>();
                    warnings.add(warningMsg);
                    ExpedienteAuditoriaServicio.registrarValidacion(
                        con,
                        imp.getId(),
                        "PREDAM_SIMULATED_DATA",
                        "APROBADO",
                        "WARNING",
                        warnings,
                        warningMsg
                    );
                    LoggerUtil.warn("Validacion PRE-DAM: " + warningMsg);
                }
            }
        } catch (Exception e) {
            LoggerUtil.warn("No se pudo verificar origen simulado de datos: " + e.getMessage());
        }
    }

    public static Map<String, Object> validateFuentesAuditables(Connection con, int expedienteId) {
        Map<String, Object> resultado = new LinkedHashMap<>();
        List<String> advertencias = new ArrayList<>();
        boolean tieneSimulado = false;

        try {
            List<Map<String, Object>> fuentes = repositorio.obtenerFuentesResumen(con, expedienteId);
            for (Map<String, Object> f : fuentes) {
                String sourceType = asString(f.get("source_type"));
                String fuente = asString(f.get("fuente"));
                int total = asInt(f.get("total"));
                if (sourceType != null && (sourceType.equals(FuenteMetadataBuilder.TYPE_SIMULATED)
                        || sourceType.equals(FuenteMetadataBuilder.TYPE_UNKNOWN))) {
                    tieneSimulado = true;
                    advertencias.add("Fuente '" + (fuente != null ? fuente : "N/A")
                            + "' con sourceType=" + sourceType
                            + " (" + total + " registro(s))");
                }
            }
        } catch (SQLException e) {
            LoggerUtil.warn("Error al verificar fuentes auditables: " + e.getMessage());
            advertencias.add("Error interno al verificar fuentes de datos");
        }

        if (tieneSimulado) {
            resultado.put("success", true);
            resultado.put("expedienteId", expedienteId);
            resultado.put("severidad", "WARNING");
            resultado.put("codigo", "FUENTES_SIMULADAS");
            resultado.put("mensaje", "El expediente contiene datos de origen SIMULADO o NO IDENTIFICADO. "
                    + "La PRE-DAM generada se basa en datos referenciales, no oficiales.");
            resultado.put("advertencias", advertencias);
            resultado.put("auditable", false);

            try {
                ExpedienteAuditoriaServicio.registrarValidacion(
                        con,
                        expedienteId,
                        "FUENTES_SIMULADAS",
                        "ADVERTENCIA",
                        "WARNING",
                        advertencias,
                        "PRE-DAM basada en datos simulados - evidencia no auditable"
                );
            } catch (Exception e) {
                LoggerUtil.warn("Error al registrar auditoria: " + e.getMessage());
            }
        } else {
            resultado.put("success", true);
            resultado.put("expedienteId", expedienteId);
            resultado.put("severidad", "INFO");
            resultado.put("codigo", "FUENTES_AUDITABLES");
            resultado.put("mensaje", "Todas las fuentes del expediente son auditables u oficiales.");
            resultado.put("advertencias", advertencias);
            resultado.put("auditable", true);

            try {
                ExpedienteAuditoriaServicio.registrarValidacion(
                        con,
                        expedienteId,
                        "FUENTES_AUDITABLES",
                        "APROBADO",
                        "INFO",
                        null,
                        "Todas las fuentes del expediente son auditables."
                );
            } catch (Exception e) {
                LoggerUtil.warn("Error al registrar auditoria: " + e.getMessage());
            }
        }

        resultado.putAll(FuenteMetadataBuilder.buildMetadata(
                "ExpedienteAuditoriaServicio.validarFuentes",
                FuenteMetadataBuilder.TYPE_SYSTEM_RULE,
                tieneSimulado ? 0.4 : 0.95,
                tieneSimulado ? "Datos simulados - validez referencial" : "Fuentes auditables verificadas"
        ));

        return resultado;
    }

    private static boolean isRucOperative(String estadoRuc, String condicionRuc, boolean rucValidado) {
        if (!rucValidado) return false;
        String estado = normalize(estadoRuc);
        String condicion = normalize(condicionRuc);
        if (estado.isBlank() || condicion.isBlank()) return false;
        return "ACTIVO".equals(estado) && !"NO_HABIDO".equals(condicion) && !"NO HABIDO".equals(condicion);
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toUpperCase(Locale.ROOT);
    }

    private static boolean asBoolean(Object value) {
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue() != 0;
        }
        if (value instanceof String) {
            String text = ((String) value).trim();
            return "true".equalsIgnoreCase(text)
                    || "1".equals(text)
                    || "y".equalsIgnoreCase(text)
                    || "si".equalsIgnoreCase(text);
        }
        return false;
    }

    private static String asString(Object value) {
        return value != null ? value.toString() : null;
    }

    private static Double asDouble(Object value) {
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        if (value instanceof String) {
            String text = ((String) value).trim();
            if (!text.isEmpty()) {
                try {
                    return Double.parseDouble(text);
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return null;
    }

    private static int asInt(Object value) {
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value instanceof String) {
            String text = ((String) value).trim();
            if (!text.isEmpty()) {
                try {
                    return Integer.parseInt(text);
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return 0;
    }

    public static class ValidationErrorDetail {
        private String field;
        private String severity;
        private String userMessage;
        private String technicalMessage;
        private String legalBasis;
        private String authority;
        private String suggestedAction;
        private boolean blocking;
        private String sourceType;
        private String sourceDate;

        public ValidationErrorDetail() {}

        public ValidationErrorDetail(String field, String severity, String userMessage, String technicalMessage, 
                                     String legalBasis, String authority, String suggestedAction, 
                                     boolean blocking, String sourceType, String sourceDate) {
            this.field = field;
            this.severity = severity;
            this.userMessage = userMessage;
            this.technicalMessage = technicalMessage;
            this.legalBasis = legalBasis;
            this.authority = authority;
            this.suggestedAction = suggestedAction;
            this.blocking = blocking;
            this.sourceType = sourceType;
            this.sourceDate = sourceDate;
        }

        public String getField() { return field; }
        public void setField(String field) { this.field = field; }

        public String getSeverity() { return severity; }
        public void setSeverity(String severity) { this.severity = severity; }

        public String getUserMessage() { return userMessage; }
        public void setUserMessage(String userMessage) { this.userMessage = userMessage; }

        public String getTechnicalMessage() { return technicalMessage; }
        public void setTechnicalMessage(String technicalMessage) { this.technicalMessage = technicalMessage; }

        public String getLegalBasis() { return legalBasis; }
        public void setLegalBasis(String legalBasis) { this.legalBasis = legalBasis; }

        public String getAuthority() { return authority; }
        public void setAuthority(String authority) { this.authority = authority; }

        public String getSuggestedAction() { return suggestedAction; }
        public void setSuggestedAction(String suggestedAction) { this.suggestedAction = suggestedAction; }

        public boolean isBlocking() { return blocking; }
        public void setBlocking(boolean blocking) { this.blocking = blocking; }

        public String getSourceType() { return sourceType; }
        public void setSourceType(String sourceType) { this.sourceType = sourceType; }

        public String getSourceDate() { return sourceDate; }
        public void setSourceDate(String sourceDate) { this.sourceDate = sourceDate; }
    }
}
