package com.importease.proyecto.service.misimportaciones;

import com.importease.proyecto.model.SolicitudPermiso;
import com.importease.proyecto.service.NormalizadorUtil;

import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Utilidades visuales para el nuevo módulo Mis Importaciones.
 * Centraliza mapeos de estados, progreso, checklist y restricciones.
 */
public final class MisImportacionesVistaHelper {

    private static final SimpleDateFormat FECHA_CORTA = new SimpleDateFormat("dd/MM/yyyy", new Locale("es", "PE"));
    private static final SimpleDateFormat FECHA_LARGA = new SimpleDateFormat("dd/MM/yyyy HH:mm", new Locale("es", "PE"));
    private static final DecimalFormat MONEDA = new DecimalFormat("0.00");

    private MisImportacionesVistaHelper() {
    }

    public static String normalizar(String raw) {
        return raw == null ? "" : NormalizadorUtil.repararTextoVisual(raw).trim().toUpperCase(Locale.ROOT);
    }

    public static boolean esFinalizada(String estado) {
        String e = normalizar(estado);
        return "NACIONALIZADA".equals(e) || "CANCELADA".equals(e) || "ELIMINADA".equals(e);
    }

    public static boolean esEstadoTecnico(String estado) {
        String e = normalizar(estado);
        return "AUDITORIA".equals(e) || "CONSULTA".equals(e) || "ERROR_CONSULTA".equals(e);
    }

    public static boolean esActiva(String estado) {
        return !esFinalizada(estado);
    }

    public static String estadoEtiqueta(String estado) {
        String e = normalizar(estado);
        switch (e) {
            case "BORRADOR":
            case "COTIZACION":
                return "Borrador";
            case "AUDITORIA":
                return "En revisión";
            case "CONSULTA":
                return "Consulta arancelaria";
            case "ERROR_CONSULTA":
                return "Consulta fallida";
            case "TRANSITO":
                return "En tránsito";
            case "DOCS_PENDIENTES":
                return "Documentos pendientes";
            case "DOCUMENTACION":
                return "Documentación";
            case "PRE_DAM":
                return "Pre-DAM";
            case "NUMERADA":
                return "Numerada";
            case "LISTA_DESPACHO":
                return "Lista para despacho";
            case "NACIONALIZADA":
                return "Finalizada";
            case "CANCELADA":
                return "Cancelada";
            case "ELIMINADA":
                return "Eliminada";
            case "PENDIENTE":
                return "Pendiente";
            case "OBSERVADO":
                return "Observado";
            case "BLOQUEADO":
                return "Bloqueado";
            default:
                if (e.isEmpty()) {
                    return "Sin estado";
                }
                return e.replace('_', ' ');
        }
    }

    public static String estadoClase(String estado) {
        String e = normalizar(estado);
        switch (e) {
            case "NACIONALIZADA":
                return "bg-emerald-50 text-emerald-700 border-emerald-200";
            case "NUMERADA":
            case "LISTA_DESPACHO":
                return "bg-sky-50 text-sky-700 border-sky-200";
            case "PRE_DAM":
            case "TRANSITO":
                return "bg-blue-50 text-blue-700 border-blue-200";
            case "AUDITORIA":
            case "CONSULTA":
                return "bg-indigo-50 text-indigo-700 border-indigo-200";
            case "DOCS_PENDIENTES":
            case "DOCUMENTACION":
                return "bg-amber-50 text-amber-700 border-amber-200";
            case "PENDIENTE":
                return "bg-slate-100 text-slate-700 border-slate-200";
            case "OBSERVADO":
            case "CANCELADA":
            case "ELIMINADA":
                return "bg-rose-50 text-rose-700 border-rose-200";
            case "BLOQUEADO":
                return "bg-orange-50 text-orange-700 border-orange-200";
            case "BORRADOR":
            case "COTIZACION":
            case "ERROR_CONSULTA":
                return "bg-slate-100 text-slate-700 border-slate-200";
            default:
                return "bg-violet-50 text-violet-700 border-violet-200";
        }
    }

    public static String estadoBorde(String estado) {
        String e = normalizar(estado);
        switch (e) {
            case "NACIONALIZADA":
                return "border-emerald-200";
            case "NUMERADA":
            case "LISTA_DESPACHO":
                return "border-sky-200";
            case "PRE_DAM":
            case "TRANSITO":
                return "border-blue-200";
            case "AUDITORIA":
            case "CONSULTA":
                return "border-indigo-200";
            case "DOCS_PENDIENTES":
            case "DOCUMENTACION":
                return "border-amber-200";
            case "PENDIENTE":
                return "border-slate-200";
            case "OBSERVADO":
            case "CANCELADA":
            case "ELIMINADA":
                return "border-rose-200";
            case "BLOQUEADO":
                return "border-orange-200";
            case "BORRADOR":
            case "COTIZACION":
            case "ERROR_CONSULTA":
                return "border-slate-200";
            default:
                return "border-slate-200";
        }
    }

    public static int progresoEstado(String estado) {
        String e = normalizar(estado);
        switch (e) {
            case "BORRADOR":
            case "COTIZACION":
                return 12;
            case "AUDITORIA":
                return 18;
            case "CONSULTA":
                return 10;
            case "TRANSITO":
                return 28;
            case "DOCS_PENDIENTES":
                return 44;
            case "DOCUMENTACION":
                return 40;
            case "PRE_DAM":
                return 66;
            case "NUMERADA":
                return 82;
            case "LISTA_DESPACHO":
                return 86;
            case "NACIONALIZADA":
                return 100;
            case "OBSERVADO":
            case "BLOQUEADO":
                return 35;
            case "PENDIENTE":
                return 8;
            case "CANCELADA":
            case "ELIMINADA":
                return 0;
            case "ERROR_CONSULTA":
                return 15;
            default:
                return 50;
        }
    }

    public static String progresoTexto(String estado) {
        return progresoEstado(estado) + "%";
    }

    public static String siguienteAccionTexto(String estado) {
        String e = normalizar(estado);
        switch (e) {
            case "BORRADOR":
            case "COTIZACION":
                return "Completar producto";
            case "AUDITORIA":
                return "Revisar análisis";
            case "CONSULTA":
                return "Revisar consulta";
            case "TRANSITO":
                return "Revisar estado";
            case "DOCS_PENDIENTES":
                return "Subir documentos";
            case "DOCUMENTACION":
                return "Subir documentos";
            case "PRE_DAM":
                return "Revisar costos";
            case "NUMERADA":
                return "Ver expediente";
            case "LISTA_DESPACHO":
                return "Descargar expediente";
            case "NACIONALIZADA":
                return "Ver expediente final";
            case "CANCELADA":
            case "ELIMINADA":
                return "Ver detalle";
            case "OBSERVADO":
            case "BLOQUEADO":
                return "Resolver observación";
            case "PENDIENTE":
                return "Completar datos";
            case "ERROR_CONSULTA":
                return "Reintentar consulta";
            default:
                return "Continuar";
        }
    }

    public static String siguienteAccionUrl(String estado, int importacionId) {
        String e = normalizar(estado);
        switch (e) {
            case "BORRADOR":
            case "COTIZACION":
                return "evaluacion.jsp?entry=new&step=1";
            case "AUDITORIA":
            case "CONSULTA":
            case "ERROR_CONSULTA":
                return "historial.jsp?operacionId=" + importacionId;
            case "TRANSITO":
                return "historial.jsp?operacionId=" + importacionId;
            case "DOCS_PENDIENTES":
                return "evaluacion.jsp?step=5";
            case "DOCUMENTACION":
                return "evaluacion.jsp?step=5";
            case "PRE_DAM":
                return "evaluacion.jsp?step=7";
            case "NUMERADA":
            case "LISTA_DESPACHO":
            case "NACIONALIZADA":
                return "historial.jsp?operacionId=" + importacionId;
            default:
                return "historial.jsp?operacionId=" + importacionId;
        }
    }

    public static String canalEtiqueta(String canal) {
        String c = normalizar(canal);
        switch (c) {
            case "VERDE":
                return "Canal verde";
            case "NARANJA":
                return "Canal naranja";
            case "ROJO":
                return "Canal rojo";
            case "GRIS":
                return "Revisión interna";
            case "PENDIENTE":
                return "Pendiente de asignación";
            default:
                if (c.isEmpty()) {
                    return "Pendiente de asignación";
                }
                return c.replace('_', ' ');
        }
    }

    public static String paisEtiqueta(String pais) {
        if (pais == null) {
            return "Pendiente";
        }
        String limpio = NormalizadorUtil.repararTextoVisual(pais).trim();
        if (limpio.isEmpty()) {
            return "Pendiente";
        }
        String upper = limpio.toUpperCase(Locale.ROOT);
        if ("VAR".equals(upper) || "PENDIENTE".equals(upper) || "N/D".equals(upper) || "ND".equals(upper)) {
            return "Pendiente";
        }
        return limpio;
    }

    public static String codigoOperacion(int importacionId) {
        return String.format(Locale.ROOT, "OP-%05d", importacionId);
    }

    public static String productoCorto(String producto) {
        if (producto == null || producto.isBlank()) {
            return "Sin producto";
        }
        String trimmed = NormalizadorUtil.repararTextoVisual(producto).trim();
        int idx = trimmed.indexOf('(');
        if (idx > 0) {
            trimmed = trimmed.substring(0, idx).trim();
        }
        return trimmed.isEmpty() ? "Sin producto" : trimmed;
    }

    public static String formatoFecha(Timestamp timestamp) {
        if (timestamp == null) {
            return "Sin fecha";
        }
        synchronized (FECHA_CORTA) {
            return FECHA_CORTA.format(timestamp);
        }
    }

    public static String formatoFechaLarga(Timestamp timestamp) {
        if (timestamp == null) {
            return "Sin fecha";
        }
        synchronized (FECHA_LARGA) {
            return FECHA_LARGA.format(timestamp);
        }
    }

    public static String formatoMoneda(double valor) {
        return "USD " + formatearNumero(valor);
    }

    public static String formatearNumero(double valor) {
        synchronized (MONEDA) {
            return MONEDA.format(valor);
        }
    }

    public static List<String> entidadesRequeridas(String hsCode, String descripcion) {
        String hs = normalizarHs(hsCode);
        String desc = descripcion == null ? "" : descripcion.toLowerCase(Locale.ROOT);
        Set<String> requeridas = new LinkedHashSet<>();

        if (hs.startsWith("3003") || hs.startsWith("3004") || hs.startsWith("3303") || hs.startsWith("3304") ||
            hs.startsWith("3305") || hs.startsWith("9018") || hs.startsWith("9019") || hs.startsWith("9021")) {
            requeridas.add("DIGEMID");
        }

        if (hs.startsWith("0301") || hs.startsWith("0302") || hs.startsWith("0303") || hs.startsWith("0304") ||
            hs.startsWith("0305") || hs.startsWith("0401") || hs.startsWith("0402") || hs.startsWith("1507") ||
            hs.startsWith("1516") || hs.startsWith("1604") || hs.startsWith("1901") || hs.startsWith("2009") ||
            hs.startsWith("2106") || hs.startsWith("0201") || hs.startsWith("0202") || hs.startsWith("0203") ||
            hs.startsWith("0204") || hs.startsWith("0207")) {
            requeridas.add("DIGESA");
        }

        if (hs.startsWith("0101") || hs.startsWith("0102") || hs.startsWith("0103") || hs.startsWith("0104") ||
            hs.startsWith("0601") || hs.startsWith("0602") || hs.startsWith("0603") || hs.startsWith("1209") ||
            hs.startsWith("2309") || desc.contains("agro") || desc.contains("semilla") || desc.contains("animal")) {
            requeridas.add("SENASA");
        }

        if (hs.startsWith("8471") || com.importease.proyecto.service.NormalizadorUtil.isTelecomCode(hs) ||
            desc.contains("telecom") || desc.contains("radio") || desc.contains("celular") || desc.contains("wifi")) {
            requeridas.add("MTC");
        }

        if (desc.contains("textil") || desc.contains("confeccion") || desc.contains("confección") ||
            desc.contains("calzado") || desc.contains("madera") || desc.contains("mueble") ||
            desc.contains("pesca") || desc.contains("pescado") || desc.contains("industrial") ||
            desc.contains("manufactura") || desc.contains("electro") || desc.contains("plástico") ||
            desc.contains("plastico")) {
            requeridas.add("PRODUCE");
        }

        return new ArrayList<>(requeridas);
    }

    public static List<Map<String, Object>> construirRestricciones(String hsCode, String descripcion, List<SolicitudPermiso> solicitudes) {
        Map<String, SolicitudPermiso> ultimaPorEntidad = new LinkedHashMap<>();
        if (solicitudes != null) {
            for (SolicitudPermiso solicitud : solicitudes) {
                if (solicitud == null) {
                    continue;
                }
                String codigo = normalizar(solicitud.getCodigoEntidad());
                if (!ultimaPorEntidad.containsKey(codigo)) {
                    ultimaPorEntidad.put(codigo, solicitud);
                }
            }
        }

        Set<String> requeridas = new LinkedHashSet<>(entidadesRequeridas(hsCode, descripcion));
        List<String> orden = List.of("DIGEMID", "DIGESA", "SENASA", "MTC", "PRODUCE");
        List<Map<String, Object>> salida = new ArrayList<>();

        for (String codigo : orden) {
            boolean requerida = requeridas.contains(codigo);
            SolicitudPermiso solicitud = ultimaPorEntidad.get(codigo);
            String estado;
            String clase;
            String detalle;

            if (!requerida) {
                estado = "No aplica";
                clase = "bg-emerald-50 text-emerald-700 border-emerald-200";
                detalle = "No se detecta una restricción directa con la información disponible.";
            } else if (solicitud == null) {
                estado = "Pendiente";
                clase = "bg-amber-50 text-amber-700 border-amber-200";
                detalle = "Se recomienda revisar el trámite antes de continuar.";
            } else {
                String estadoSolicitud = normalizar(solicitud.getEstado());
                if ("APROBADO".equals(estadoSolicitud)) {
                    estado = "Cumplido";
                    clase = "bg-emerald-50 text-emerald-700 border-emerald-200";
                    detalle = "Autorización aprobada y lista para usarse.";
                } else if ("RECHAZADO".equals(estadoSolicitud) || "OBSERVADO".equals(estadoSolicitud)) {
                    estado = "Revisar";
                    clase = "bg-rose-50 text-rose-700 border-rose-200";
                    detalle = solicitud.getObservaciones() != null && !solicitud.getObservaciones().isBlank()
                        ? solicitud.getObservaciones()
                        : "La solicitud necesita corrección.";
                } else if ("ENVIADO_A_VUCE".equals(estadoSolicitud) || "PERMISO_REQUERIDO".equals(estadoSolicitud)) {
                    estado = "En revisión";
                    clase = "bg-amber-50 text-amber-700 border-amber-200";
                    detalle = solicitud.getObservaciones() != null && !solicitud.getObservaciones().isBlank()
                        ? solicitud.getObservaciones()
                        : "La solicitud está en revisión o en preparación.";
                } else {
                    estado = "En revisión";
                    clase = "bg-sky-50 text-sky-700 border-sky-200";
                    detalle = solicitud.getObservaciones() != null && !solicitud.getObservaciones().isBlank()
                        ? solicitud.getObservaciones()
                        : "La entidad registró una solicitud activa.";
                }
            }

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("codigo", codigo);
            row.put("nombre", nombreEntidad(codigo));
            row.put("requerida", requerida);
            row.put("estado", estado);
            row.put("clase", clase);
            row.put("detalle", detalle);
            row.put("solicitudId", solicitud != null ? solicitud.getId() : null);
            row.put("estadoSolicitud", solicitud != null ? normalizar(solicitud.getEstado()) : "");
            row.put("observaciones", solicitud != null ? safe(solicitud.getObservaciones()) : "");
            salida.add(row);
        }

        return salida;
    }

    public static List<Map<String, Object>> construirChecklistDocumentos(List<Map<String, Object>> documentos,
                                                                         List<Map<String, Object>> restricciones) {
        List<Map<String, Object>> salida = new ArrayList<>();
        salida.add(checkItem(
            "Factura Comercial",
            "Documento obligatorio",
            documentoExiste(documentos, "FACTURA_COMERCIAL"),
            false,
            "Factura comercial"
        ));
        salida.add(checkItem(
            "Packing List",
            "Opcional / referencial",
            documentoExiste(documentos, "PACKING_LIST"),
            true,
            "Packing list"
        ));
        salida.add(checkItem(
            "BL / AWB",
            "Documento de transporte",
            documentoExiste(documentos, "BILL_OF_LADING"),
            false,
            "Bill of lading"
        ));
        salida.add(checkItem(
            "Certificado de Origen",
            "Si aplica",
            documentoExiste(documentos, "CERTIFICADO_ORIGEN"),
            true,
            "Certificado"
        ));

        boolean permisosCompletos = true;
        if (restricciones != null) {
            for (Map<String, Object> restriccion : restricciones) {
                boolean requerida = Boolean.TRUE.equals(restriccion.get("requerida"));
                String estado = normalizar(String.valueOf(restriccion.get("estado")));
                if (requerida && !("CUMPLIDO".equals(normalizar(String.valueOf(restriccion.get("estadoSolicitud")))) || "APROBADO".equals(estado) || "CUMPLIDO".equals(estado))) {
                    permisosCompletos = false;
                    break;
                }
            }
        }

        salida.add(checkItem(
            "Permisos sectoriales",
            "Entidades VUCE / sectoriales",
            permisosCompletos,
            false,
            "Permisos"
        ));

        return salida;
    }

    public static String nombreEntidad(String codigoEntidad) {
        String codigo = normalizar(codigoEntidad);
        switch (codigo) {
            case "DIGEMID":
                return "DIGEMID";
            case "DIGESA":
                return "DIGESA";
            case "SENASA":
                return "SENASA";
            case "MTC":
                return "MTC";
            case "PRODUCE":
                return "PRODUCE";
            default:
                return codigo.isEmpty() ? "Entidad" : codigo;
        }
    }

    public static String tonoPorEstadoSolicitud(String estadoSolicitud) {
        String estado = normalizar(estadoSolicitud);
        switch (estado) {
            case "APROBADO":
                return "bg-emerald-50 text-emerald-700 border-emerald-200";
            case "RECHAZADO":
            case "OBSERVADO":
                return "bg-rose-50 text-rose-700 border-rose-200";
            case "ENVIADO_A_VUCE":
            case "PERMISO_REQUERIDO":
                return "bg-amber-50 text-amber-700 border-amber-200";
            default:
                return "bg-slate-100 text-slate-700 border-slate-200";
        }
    }

    public static String etiquetaPorEstadoSolicitud(String estadoSolicitud) {
        String estado = normalizar(estadoSolicitud);
        switch (estado) {
            case "APROBADO":
                return "Aprobado";
            case "RECHAZADO":
                return "Rechazado";
            case "OBSERVADO":
                return "Observado";
            case "ENVIADO_A_VUCE":
                return "Enviado a VUCE";
            case "PERMISO_REQUERIDO":
                return "Requerido";
            default:
                return estado.isEmpty() ? "Pendiente" : estado.replace('_', ' ');
        }
    }

    public static String descripcionPorEstadoSolicitud(String estadoSolicitud) {
        String estado = normalizar(estadoSolicitud);
        switch (estado) {
            case "APROBADO":
                return "La autorización está aprobada y disponible.";
            case "RECHAZADO":
                return "La entidad rechazó el trámite y requiere corrección.";
            case "OBSERVADO":
                return "La entidad emitió observaciones y debes revisarlas.";
            case "ENVIADO_A_VUCE":
                return "El expediente fue enviado a VUCE y está en revisión.";
            case "PERMISO_REQUERIDO":
                return "Aún falta preparar o enviar la solicitud.";
            default:
                return "Estado referencial de la entidad.";
        }
    }

    public static String detectarTipoDocumento(String tipoDocumento) {
        String tipo = normalizar(tipoDocumento);
        switch (tipo) {
            case "FACTURA_COMERCIAL":
                return "Factura comercial";
            case "BILL_OF_LADING":
                return "Bill of Lading / AWB";
            case "CERTIFICADO_ORIGEN":
                return "Certificado de origen";
            case "PACKING_LIST":
                return "Packing list";
            default:
                return tipo.isEmpty() ? "Documento" : tipo.replace('_', ' ');
        }
    }

    private static boolean documentoExiste(List<Map<String, Object>> documentos, String tipo) {
        if (documentos == null || documentos.isEmpty()) {
            return false;
        }
        String tipoNormalizado = normalizar(tipo);
        for (Map<String, Object> documento : documentos) {
            String docTipo = normalizar(String.valueOf(documento.get("tipo_documento")));
            if (tipoNormalizado.equals(docTipo)) {
                return true;
            }
        }
        return false;
    }

    private static Map<String, Object> checkItem(String titulo, String descripcion, boolean completado, boolean opcional, String icono) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("titulo", titulo);
        item.put("descripcion", descripcion);
        item.put("completado", completado);
        item.put("opcional", opcional);
        item.put("icono", icono);
        item.put("estado", completado ? "Completo" : (opcional ? "Opcional" : "Pendiente"));
        item.put("clase", completado
            ? "bg-emerald-50 text-emerald-700 border-emerald-200"
            : (opcional ? "bg-slate-100 text-slate-600 border-slate-200" : "bg-amber-50 text-amber-700 border-amber-200"));
        return item;
    }

    private static String normalizarHs(String hsCode) {
        if (hsCode == null) {
            return "";
        }
        return hsCode.replace(".", "").trim();
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}
