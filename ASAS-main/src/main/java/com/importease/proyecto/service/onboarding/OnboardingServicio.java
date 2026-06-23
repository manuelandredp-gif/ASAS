package com.importease.proyecto.service.onboarding;

import com.importease.proyecto.model.HsCode;
import com.importease.proyecto.model.Importacion;
import com.importease.proyecto.model.Usuario;
import com.importease.proyecto.repository.HsCodeRepositorio;
import com.importease.proyecto.repository.UsuarioRepositorio;
import com.importease.proyecto.service.ImportacionServicio;
import com.importease.proyecto.service.MatrizRestriccionesServicio;
import com.importease.proyecto.service.RiskScoringServicio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Orquesta la experiencia inicial sin crear importaciones ficticias.
 * Usa el catalogo arancelario, la simulacion tributaria y el scoring existentes.
 */
public class OnboardingServicio {

    private static final BigDecimal FOB_REFERENCIAL = new BigDecimal("100.00");
    private static final BigDecimal FLETE_REFERENCIAL = new BigDecimal("20.00");
    private static final BigDecimal SEGURO_REFERENCIAL = new BigDecimal("5.00");

    private final HsCodeRepositorio hsCodeRepositorio;
    private final ImportacionServicio importacionServicio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final MatrizRestriccionesServicio matrizRestriccionesServicio;

    public OnboardingServicio() {
        this(new HsCodeRepositorio(), new ImportacionServicio(), new UsuarioRepositorio(), new MatrizRestriccionesServicio());
    }

    OnboardingServicio(HsCodeRepositorio hsCodeRepositorio,
                       ImportacionServicio importacionServicio,
                       UsuarioRepositorio usuarioRepositorio,
                       MatrizRestriccionesServicio matrizRestriccionesServicio) {
        this.hsCodeRepositorio = hsCodeRepositorio;
        this.importacionServicio = importacionServicio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.matrizRestriccionesServicio = matrizRestriccionesServicio;
    }

    public Map<String, Object> analizarProducto(int usuarioId, String productoRaw) {
        String producto = productoRaw == null ? "" : productoRaw.trim();
        if (producto.isEmpty()) {
            throw new IllegalArgumentException("Ingresa el producto que deseas importar.");
        }
        if (producto.length() > 120) {
            producto = producto.substring(0, 120);
        }

        List<HsCode> sugerencias = hsCodeRepositorio.buscarSugerencias(producto);
        HsCode recomendado = !sugerencias.isEmpty() ? sugerencias.get(0) : hsCodeRepositorio.buscarPorDescripcion(producto);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", recomendado != null);
        response.put("producto", producto);

        if (recomendado == null) {
            response.put("mensaje", "No encontramos una partida suficiente para este producto. Prueba con una descripcion mas especifica.");
            response.put("sugerencias", List.of());
            return response;
        }

        Usuario usuario = usuarioRepositorio.buscarPorId(usuarioId);
        Importacion simulacion = importacionServicio.simularOperacion(
                usuarioId,
                recomendado.getCodigo(),
                FOB_REFERENCIAL,
                FLETE_REFERENCIAL,
                SEGURO_REFERENCIAL,
                "PERSONAL",
                producto,
                "CHINA",
                "FOB",
                false
        );

        RiskScoringServicio.ResultadoRiesgo riesgo = RiskScoringServicio.evaluarRiesgo(
                simulacion.getValorCifBD(),
                recomendado,
                usuario
        );

        Optional<MatrizRestriccionesServicio.EntidadRestriccion> restriccion =
                matrizRestriccionesServicio.verificarRestriccion(recomendado.getCodigo());

        List<Map<String, Object>> documentos = construirDocumentos(restriccion, recomendado);

        response.put("hsCode", recomendado.getCodigo());
        response.put("descripcion", safe(recomendado.getDescripcionEs(), "Partida arancelaria sugerida"));
        response.put("confianza", calcularConfianza(producto, recomendado, sugerencias));
        response.put("requiereVuce", recomendado.isRequiereVuce());
        response.put("entidadVuce", safe(recomendado.getEntidadVuce(), ""));
        response.put("tributosEstimados", money(simulacion.getTotalImpuestosBD()));
        response.put("fobReferencial", money(FOB_REFERENCIAL));
        response.put("cifReferencial", money(simulacion.getValorCifBD()));
        response.put("riesgo", riesgoLabel(riesgo.getCanal()));
        response.put("riesgoCanal", riesgo.getCanal());
        response.put("riesgoScore", riesgo.getScore());
        response.put("motivosRiesgo", riesgo.getMotivos());
        response.put("documentosNecesarios", documentos);
        response.put("documentosCount", documentos.size());
        response.put("restriccion", restriccion.map(this::toRestrictionMap).orElseGet(() -> {
            Map<String, Object> libre = new LinkedHashMap<>();
            libre.put("aplica", false);
            libre.put("entidad", "Sin alerta directa");
            libre.put("documento", "No se detecto permiso sectorial obligatorio en la matriz referencial.");
            return libre;
        }));
        response.put("sugerencias", toSuggestions(sugerencias));
        response.put("referencial", true);
        return response;
    }

    private List<Map<String, Object>> construirDocumentos(Optional<MatrizRestriccionesServicio.EntidadRestriccion> restriccion,
                                                          HsCode hs) {
        List<Map<String, Object>> docs = new ArrayList<>();
        docs.add(documento("Factura comercial", true));
        docs.add(documento("Packing list", true));
        docs.add(documento("BL / AWB", true));
        docs.add(documento("Certificado de origen", false));
        if (restriccion.isPresent()) {
            docs.add(documento(restriccion.get().getDocumentoRequerido(), true));
        } else if (hs.isRequiereVuce()) {
            docs.add(documento("Permiso o visto bueno VUCE", true));
        }
        return docs;
    }

    private Map<String, Object> documento(String nombre, boolean obligatorio) {
        Map<String, Object> doc = new LinkedHashMap<>();
        doc.put("nombre", nombre);
        doc.put("obligatorio", obligatorio);
        return doc;
    }

    private Map<String, Object> toRestrictionMap(MatrizRestriccionesServicio.EntidadRestriccion restriccion) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("aplica", true);
        map.put("entidad", restriccion.getEntidad());
        map.put("documento", restriccion.getDocumentoRequerido());
        map.put("baseLegal", restriccion.getBaseLegal());
        map.put("fuenteUrl", restriccion.getFuenteUrl());
        return map;
    }

    private List<Map<String, Object>> toSuggestions(List<HsCode> sugerencias) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (HsCode hs : sugerencias) {
            if (out.size() >= 3) {
                break;
            }
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("codigo", hs.getCodigo());
            item.put("descripcion", safe(hs.getDescripcionEs(), ""));
            item.put("adValorem", hs.getAdValorem());
            item.put("requiereVuce", hs.isRequiereVuce());
            out.add(item);
        }
        return out;
    }

    private String calcularConfianza(String producto, HsCode recomendado, List<HsCode> sugerencias) {
        if (recomendado == null) {
            return "Baja";
        }
        if (!sugerencias.isEmpty()) {
            return "Alta";
        }
        String descripcion = safe(recomendado.getDescripcionEs(), "").toLowerCase();
        String[] tokens = producto.toLowerCase().split("\\s+");
        for (String token : tokens) {
            if (token.length() > 3 && descripcion.contains(token)) {
                return "Media";
            }
        }
        return "Referencial";
    }

    private String riesgoLabel(String canal) {
        if ("ROJO".equalsIgnoreCase(canal)) {
            return "Alto";
        }
        if ("NARANJA".equalsIgnoreCase(canal)) {
            return "Medio";
        }
        return "Bajo";
    }

    private String money(BigDecimal value) {
        BigDecimal safeValue = value == null ? BigDecimal.ZERO : value;
        return safeValue.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private String safe(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
}
