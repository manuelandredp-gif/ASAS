package com.importease.proyecto.service.guidedflow;

public class FlujoGuiadoPasoCatalogo {

    public String obtenerNombrePaso(int paso) {
        switch (paso) {
            case 1: return "Producto";
            case 2: return "Información Comercial";
            case 3: return "Clasificación";
            case 4: return "Restricciones";
            case 5: return "Documentación";
            case 6: return "Costos";
            case 7: return "Riesgo";
            case 8: return "Resultado Final";
            default: return "Paso desconocido";
        }
    }

    public String obtenerDescripcionPaso(int paso, boolean modoPrincipiante) {
        if (modoPrincipiante) {
            return obtenerDescripcionPrincipiante(paso);
        }
        return obtenerDescripcionTecnica(paso);
    }

    private String obtenerDescripcionPrincipiante(int paso) {
        switch (paso) {
            case 1:
                return "Registra el producto que vas a importar, su categoría y una descripción clara para guiar el resto del flujo.";
            case 2:
                return "Completa los datos comerciales esenciales: cantidad, FOB, moneda, país de origen y proveedor.";
            case 3:
                return "Revisa las partidas sugeridas y elige la clasificación que mejor se ajuste a tu producto.";
            case 4:
                return "El sistema cruza tu partida con entidades como DIGEMID, DIGESA, SENASA, MTC y PRODUCE.";
            case 5:
                return "Marca los documentos que ya tienes listos y observa el avance del checklist documental.";
            case 6:
                return "Visualiza los tributos y costos estimados: FOB, flete, seguro, ad valorem, IGV, IPM y total.";
            case 7:
                return "El indicador de riesgo resume la probabilidad de observaciones y te muestra los motivos principales.";
            case 8:
                return "Consulta el resumen final y deja listo tu expediente preliminar para descargarlo o seguirlo.";
            default:
                return "";
        }
    }

    private String obtenerDescripcionTecnica(int paso) {
        switch (paso) {
            case 1: return "Producto, categoría y descripción";
            case 2: return "Datos comerciales";
            case 3: return "Clasificación arancelaria";
            case 4: return "Validación de restricciones";
            case 5: return "Checklist documental";
            case 6: return "Cálculo de costos";
            case 7: return "Evaluación de riesgo";
            case 8: return "Resultado final";
            default: return "";
        }
    }
}
