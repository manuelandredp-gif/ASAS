package com.importease.proyecto.service.aduanas;

import com.importease.proyecto.model.Importacion;
import com.importease.proyecto.service.LoggerUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AduanasSimuladorLineaTiempo {

    private final AduanasConstructorRespuesta responseBuilder = new AduanasConstructorRespuesta();
    private final PredamMapeador predamMapeador = new PredamMapeador();

    public List<Map<String, Object>> buildTimeline(Connection con, Importacion imp, String modalidad) {
        LocalDateTime base = toLocal(imp.getFechaCreacion());
        List<Map<String, Object>> rows = new ArrayList<>();

        LocalDateTime fechaEmbarque = null;
        LocalDateTime fechaLlegada = null;
        LocalDateTime fechaTerminoDescarga = null;
        String nroManifiesto = "Manifiesto";
        String nroBL = "BL";

        String query = "SELECT m.numero_manifiesto, m.fecha_llegada, m.fecha_termino_descarga, d.numero_bl, d.fecha_embarque " +
                       "FROM manifiestos_carga m " +
                       "LEFT JOIN documentos_transporte d ON m.id = d.manifiesto_id " +
                       "WHERE m.operacion_id = ? LIMIT 1";
        try (PreparedStatement ps = con.prepareStatement(query)) {
            ps.setInt(1, imp.getId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String man = rs.getString("numero_manifiesto");
                    if (man != null) nroManifiesto = "Manifiesto N° " + man;
                    String bl = rs.getString("numero_bl");
                    if (bl != null) nroBL = "BL N° " + bl;

                    Timestamp tsEmb = rs.getTimestamp("fecha_embarque");
                    if (tsEmb != null) fechaEmbarque = tsEmb.toLocalDateTime();
                    Timestamp tsLleg = rs.getTimestamp("fecha_llegada");
                    if (tsLleg != null) fechaLlegada = tsLleg.toLocalDateTime();
                    Timestamp tsDesc = rs.getTimestamp("fecha_termino_descarga");
                    if (tsDesc != null) fechaTerminoDescarga = tsDesc.toLocalDateTime();
                }
            }
        } catch (Exception e) {
            LoggerUtil.warn("Error consultando manifiesto en buildTimeline: " + e.getMessage());
        }

        LocalDateTime embDate = fechaEmbarque != null ? fechaEmbarque : base.minusDays(8);
        rows.add(event("EMBARQUE", "Embarque", embDate, "Transportista internacional", nroBL, "Inicia la trazabilidad del transporte.", fechaEmbarque != null ? "Fecha de embarque verificada en BL." : "Fecha referencial si aún no se registró BL."));

        LocalDateTime arriboDate = fechaLlegada != null ? fechaLlegada : base.minusDays(1);
        rows.add(event("ARRIBO", "Arribo", arriboDate, "Transportista internacional", nroManifiesto, "Llegada del medio de transporte.", fechaLlegada != null ? "Fecha de arribo verificada en manifiesto." : "Dato manual o referencial."));

        rows.add(event("TRANSMISION_MANIFIESTO", "Manifiesto de carga", arriboDate.minusHours(12), "Transportista o agente de carga", nroManifiesto, "Permite vincular BL, bultos y depósito.", fechaLlegada != null ? "Transmisión verificada." : "Pendiente de fuente oficial."));

        LocalDateTime descargaDate = fechaTerminoDescarga != null ? fechaTerminoDescarga : base.plusHours(4);
        rows.add(event("TERMINO_DESCARGA", "Término de descarga", descargaDate, "Puerto o depósito", "IVA", "Inicia el control de plazos para la destinación.", fechaTerminoDescarga != null ? "Término de descarga verificado." : "Base para abandono legal referencial."));

        LocalDateTime almacenDate = fechaTerminoDescarga != null ? fechaTerminoDescarga.plusHours(4) : base.plusHours(8);
        rows.add(event("INGRESO_ALMACEN", "Ingreso a depósito temporal", almacenDate, "Depósito temporal", "IRM", "Confirma recepción bajo control aduanero.", "Confirmado en almacén extraportuario."));

        LocalDateTime damDate = imp.getFechaNumeracion() != null ? imp.getFechaNumeracion().toLocalDateTime() : base.plusDays(1);
        String numDam = imp.getNumeroDam() != null ? imp.getNumeroDam() : predamNumber(imp);
        rows.add(event("NUMERACION_DAM", "Numeración PRE-DAM referencial", damDate, "Declarante", numDam, "Simula numeración para ordenar el expediente.", imp.getNumeroDam() != null ? "DAM numerada oficialmente." : "No es una DAM oficial de SUNAT."));

        rows.add(event("NACIMIENTO_DTA", "Nacimiento DTA referencial", damDate, "ImportEase", "Liquidación", "Explica cuándo nace la deuda tributaria.", "Cálculo estimado con datos de operación."));
        rows.add(event("EXIGIBILIDAD_DTA", "Exigibilidad DTA referencial", damDate.plusDays(1), "ImportEase", "Liquidación", "Controla la fecha de pago o garantía.", "No reemplaza el criterio de SUNAT."));
        rows.add(event("PAGO_DTA", "Pago o garantía", damDate.plusDays(2), "Importador", "Constancia", "Permite continuar al levante si los documentos están completos.", "Pendiente de validación."));
        rows.add(event("LEVANTE", "Levante referencial", damDate.plusDays(3), "Aduanas", "PRE-DAM", "Autoriza el retiro si no hay observaciones.", "Simulado para demo."));
        rows.add(event("RETIRO_MERCANCIA", "Retiro de mercancía", damDate.plusDays(4), "Importador o depósito", "Salida de almacén", "Cierre operativo del retiro.", "Simulado para demo."));

        if ("M3_DEPOSITO".equals(modalidad) || "TEMPORAL".equals(modalidad)) {
            rows.add(event("REGULARIZACION", "Regularización", damDate.plusDays(30), "Declarante", "Expediente", "Cierra el régimen o control posterior.", "Controlar plazo según régimen."));
        }
        return rows;
    }

    public List<Map<String, Object>> buildTimeline(Importacion imp, String modalidad) {
        LocalDateTime base = toLocal(imp.getFechaCreacion());
        List<Map<String, Object>> rows = new ArrayList<>();
        rows.add(event("EMBARQUE", "Embarque", base.minusDays(8), "Transportista internacional", "BL", "Inicia la trazabilidad del transporte.", "Fecha referencial si aún no se registró manifiesto."));
        rows.add(event("ARRIBO", "Arribo", base.minusDays(1), "Transportista internacional", "Manifiesto", "Llegada del medio de transporte.", "Dato manual o referencial."));
        rows.add(event("TRANSMISION_MANIFIESTO", "Manifiesto de carga", base.minusHours(12), "Transportista o agente de carga", "Manifiesto", "Permite vincular BL, bultos y depósito.", "Pendiente de fuente oficial."));
        rows.add(event("TERMINO_DESCARGA", "Término de descarga", base.plusHours(4), "Puerto o depósito", "IVA", "Inicia el control de plazos para la destinación.", "Base para abandono legal referencial."));
        rows.add(event("INGRESO_ALMACEN", "Ingreso a depósito temporal", base.plusHours(8), "Depósito temporal", "IRM", "Confirma recepción bajo control aduanero.", "Registrar pesos y bultos si aplica."));
        rows.add(event("NUMERACION_DAM", "Numeración PRE-DAM referencial", base.plusDays(1), "Declarante", predamNumber(imp), "Simula numeración para ordenar el expediente.", "No es una DAM oficial de SUNAT."));
        rows.add(event("NACIMIENTO_DTA", "Nacimiento DTA referencial", base.plusDays(1), "ImportEase", "Liquidación", "Explica cuándo nace la deuda tributaria.", "Cálculo estimado con datos de operación."));
        rows.add(event("EXIGIBILIDAD_DTA", "Exigibilidad DTA referencial", base.plusDays(2), "ImportEase", "Liquidación", "Controla la fecha de pago o garantía.", "No reemplaza el criterio de SUNAT."));
        rows.add(event("PAGO_DTA", "Pago o garantía", base.plusDays(3), "Importador", "Constancia", "Permite continuar al levante si los documentos están completos.", "Pendiente de validación."));
        rows.add(event("LEVANTE", "Levante referencial", base.plusDays(4), "Aduanas", "PRE-DAM", "Autoriza el retiro si no hay observaciones.", "Simulado para demo."));
        rows.add(event("RETIRO_MERCANCIA", "Retiro de mercancía", base.plusDays(5), "Importador o depósito", "Salida de almacén", "Cierre operativo del retiro.", "Simulado para demo."));
        if ("M3_DEPOSITO".equals(modalidad) || "TEMPORAL".equals(modalidad)) {
            rows.add(event("REGULARIZACION", "Regularización", base.plusDays(30), "Declarante", "Expediente", "Cierra el régimen o control posterior.", "Controlar plazo según régimen."));
        }
        return rows;
    }

    private Map<String, Object> event(String codigo, String nombre, LocalDateTime fecha, String responsable, String documento, String efecto, String observacion) {
        return responseBuilder.event(codigo, nombre, fecha, responsable, documento, efecto, observacion);
    }

    private String predamNumber(Importacion imp) {
        return predamMapeador.predamNumber(imp);
    }

    private LocalDateTime toLocal(Timestamp ts) {
        if (ts == null) return LocalDateTime.now(ZoneId.of("America/Lima"));
        return ts.toLocalDateTime();
    }
}
