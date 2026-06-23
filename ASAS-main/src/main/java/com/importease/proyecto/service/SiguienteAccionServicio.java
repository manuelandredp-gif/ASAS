package com.importease.proyecto.service;

import com.importease.proyecto.dto.SiguienteAccionDTO;
import com.importease.proyecto.model.Importacion;
import com.importease.proyecto.repository.ImportacionRepositorio;

import java.util.ArrayList;
import java.util.List;

public class SiguienteAccionServicio {

    private final ImportacionRepositorio importacionRepositorio;

    public SiguienteAccionServicio() {
        this.importacionRepositorio = new ImportacionRepositorio();
    }

    SiguienteAccionServicio(ImportacionRepositorio importacionRepositorio) {
        this.importacionRepositorio = importacionRepositorio;
    }

    public SiguienteAccionDTO calcularSiguienteAccion(int expedienteId) {
        Importacion imp = null;
        try {
            imp = importacionRepositorio.buscarPorId(expedienteId);
        } catch (Exception e) {
            LoggerUtil.error("Error al buscar importacion en SiguienteAccionServicio", e);
        }

        boolean paso1Ok = isPasoCompleto(expedienteId, 1);
        boolean paso2Ok = isPasoCompleto(expedienteId, 2);
        boolean paso3Ok = isPasoCompleto(expedienteId, 3);
        boolean paso4Ok = isPasoCompleto(expedienteId, 4);
        boolean paso5Ok = isPasoCompleto(expedienteId, 5);
        boolean paso6Ok = isPasoCompleto(expedienteId, 6);
        boolean paso7Ok = isPasoCompleto(expedienteId, 7);

        if (!paso1Ok) {
            return new SiguienteAccionDTO(
                "Define el producto que vas a importar",
                "Aún no has registrado el nombre, la categoría o la descripción de tu producto.",
                1, "HIGH", null,
                List.of("producto", "categoria", "descripcion", "imagen")
            );
        }

        if (!paso2Ok) {
            List<String> campos = new ArrayList<>();
            if (imp == null || imp.getProductoDesc() == null || imp.getProductoDesc().isBlank()) campos.add("productoDesc");
            if (imp == null || imp.getPaisOrigen() == null || imp.getPaisOrigen().isBlank()) campos.add("paisOrigen");
            if (imp == null || imp.getIncoterm() == null || imp.getIncoterm().isBlank()) campos.add("incoterm");
            if (imp == null || imp.getValorFob() <= 0) campos.add("fob");
            return new SiguienteAccionDTO(
                "Completa la información comercial",
                "Registra cantidad, valor FOB, moneda, país de origen y proveedor.",
                2, "HIGH", null, campos
            );
        }

        if (!paso3Ok) {
            List<String> campos = new ArrayList<>();
            if (imp == null || imp.getHsCode() == null || !imp.getHsCode().matches("\\d{6,10}")) campos.add("hsCode");
            return new SiguienteAccionDTO(
                "Revisa la clasificación sugerida",
                "Selecciona la partida más adecuada y confirma el nivel de confianza.",
                3, "HIGH", null, campos
            );
        }

        if (!paso4Ok) {
            return new SiguienteAccionDTO(
                "Confirma las restricciones del producto",
                "Verifica si DIGEMID, DIGESA, SENASA, MTC o PRODUCE aplican a tu mercancía.",
                4, "HIGH", null,
                List.of("restricciones", "vuce")
            );
        }

        if (!paso5Ok) {
            return new SiguienteAccionDTO(
                "Completa el checklist documental",
                "Marca la factura, packing list, certificados, permisos y BL/AWB que correspondan.",
                5, "HIGH", null,
                List.of("facturaComercial", "packingList", "certificados", "permisos", "billOfLading")
            );
        }

        if (!paso6Ok) {
            String bloqueo = verificarBloqueoCoherencia(imp);
            return new SiguienteAccionDTO(
                "Revisa los costos estimados",
                "Calcula FOB, flete, seguro, ad valorem, IGV, IPM y total.",
                6, "MEDIUM", bloqueo,
                List.of("valorFob", "flete", "seguro")
            );
        }

        if (!paso7Ok) {
            return new SiguienteAccionDTO(
                "Evalúa el nivel de riesgo",
                "Revisa si tu operación es baja, media o alta y entiende los motivos.",
                7, "MEDIUM", null,
                List.of("cif", "hsCode")
            );
        }

        return new SiguienteAccionDTO(
            "Genera tu expediente final",
            "Descarga el PDF, guarda el resultado y abre tu expediente en seguimiento.",
            8, "LOW", null,
            List.of()
        );
    }

    private static boolean isPasoCompleto(int expedienteId, int paso) {
        String estado = FlujoGuiadoServicio.getPasoEstado(expedienteId, paso);
        return "COMPLETO".equals(estado);
    }

    private String verificarBloqueoCoherencia(Importacion imp) {
        if (imp == null) return "Operación no encontrada";
        if (imp.getHsCode() != null && NormalizadorUtil.looksRestricted(imp.getHsCode())) {
            return "Mercancía restringida detectada: se requiere permiso sectorial";
        }
        return null;
    }
}
