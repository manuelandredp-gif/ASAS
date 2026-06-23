package com.importease.proyecto.service;

import com.importease.proyecto.model.HsCode;
import com.importease.proyecto.model.Usuario;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class RiskScoringServicio {

    public static ResultadoRiesgo evaluarRiesgo(BigDecimal cif, HsCode hs, Usuario usuario) {
        return evaluarRiesgo(cif, hs, usuario, 100, false, false, false, null, null);
    }

    public static ResultadoRiesgo evaluarRiesgo(BigDecimal cif,
                                                HsCode hs,
                                                Usuario usuario,
                                                int confianzaClasificacion,
                                                boolean clasificacionPendiente,
                                                boolean requierePermiso,
                                                boolean documentosPendientes,
                                                String tipoUso) {
        return evaluarRiesgo(cif, hs, usuario, confianzaClasificacion, clasificacionPendiente, requierePermiso, documentosPendientes, tipoUso, null);
    }

    public static ResultadoRiesgo evaluarRiesgo(BigDecimal cif,
                                                HsCode hs,
                                                Usuario usuario,
                                                int confianzaClasificacion,
                                                boolean clasificacionPendiente,
                                                boolean requierePermiso,
                                                boolean documentosPendientes,
                                                String tipoUso,
                                                String paisOrigen) {
        ResultadoRiesgo res = new ResultadoRiesgo();
        List<String> motivos = new ArrayList<>();
        int score = 0;
        boolean clasificacionIncompleta = clasificacionPendiente || hs == null || confianzaClasificacion < 55;

        BigDecimal safeCif = cif != null ? cif : BigDecimal.ZERO;
        if (safeCif.compareTo(new BigDecimal("20000")) > 0) {
            score += 40;
            motivos.add("CIF alto: el valor supera USD 20,000.");
        } else if (safeCif.compareTo(new BigDecimal("5000")) > 0) {
            score += 20;
            motivos.add("CIF medio: el valor supera USD 5,000.");
        } else {
            score += 5;
            motivos.add("CIF bajo: el valor declarado es moderado.");
        }

        if (hs != null && hs.getAdValorem().compareTo(new BigDecimal("10")) > 0) {
            score += 25;
            motivos.add("La partida tiene un ad valorem superior al 10%.");
        } else if (hs != null && hs.getAdValorem().compareTo(new BigDecimal("5")) > 0) {
            score += 15;
            motivos.add("La partida tiene un ad valorem superior al 5%.");
        }

        if (hs != null && hs.isRequiereVuce()) {
            score += 20;
            motivos.add("La mercancia requiere validacion VUCE o permiso sectorial.");
        }

        if (requierePermiso) {
            score += 18;
            motivos.add("Se detecto permiso o revision sectorial pendiente.");
        }

        if (clasificacionIncompleta) {
            score += 22;
            motivos.add("Clasificacion arancelaria pendiente o con baja confianza.");
        } else if (confianzaClasificacion < 75) {
            score += 10;
            motivos.add("La partida sugerida tiene confianza media; conviene confirmarla.");
        } else {
            motivos.add("La clasificacion arancelaria tiene confianza suficiente para una estimacion.");
        }

        if (documentosPendientes) {
            score += 8;
            motivos.add("Documentos obligatorios aun pendientes para el expediente.");
        }

        if ("COMERCIAL".equalsIgnoreCase(tipoUso)) {
            score += 6;
            motivos.add("Uso comercial: requiere mayor control documental y tributario.");
        }

        if (paisOrigen == null || paisOrigen.trim().isBlank()) {
            score += 3;
            motivos.add("No se declaró país de origen, lo que aumenta la incertidumbre.");
        } else {
            motivos.add("País de origen declarado: " + paisOrigen.trim() + ".");
        }

        if (usuario != null && "PRIMERA_IMPORTACION".equals(usuario.getPerfil())) {
            score += 15;
            motivos.add("Tu perfil indica una primera importacion.");
        } else if (usuario != null && usuario.isBuenContribuyente()) {
            score -= 10;
            motivos.add("Tu cuenta figura como buen contribuyente, lo que reduce el riesgo.");
        } else {
            score += 5;
            motivos.add("No se detecto un factor de reduccion de riesgo en la cuenta.");
        }

        score = Math.max(0, Math.min(100, score));
        res.setScore(score);
        if (score <= 25) {
            res.setCanal("VERDE");
            res.setMensajeCanal("Riesgo estimado bajo. Canal probable Verde; no representa canal oficial SUNAT.");
        } else if (score <= 60) {
            res.setCanal("NARANJA");
            res.setMensajeCanal("Riesgo estimado medio. Canal probable Naranja; no representa canal oficial SUNAT.");
        } else {
            res.setCanal("ROJO");
            res.setMensajeCanal("Riesgo estimado alto. Canal probable Rojo; no representa canal oficial SUNAT.");
        }
        res.setEstado(clasificacionIncompleta ? "PENDIENTE" : res.getCanal());
        res.setPendienteConfirmacion(clasificacionIncompleta);
        if (clasificacionIncompleta) {
            res.setMensajeCanal("Riesgo provisional: falta confirmar la clasificación o revisar los permisos antes de tomarlo como definitivo.");
        }
        res.setMotivos(motivos);
        return res;
    }

    public static class ResultadoRiesgo {
        private int score;
        private String canal;
        private String mensajeCanal;
        private String estado;
        private boolean pendienteConfirmacion;
        private List<String> motivos = new ArrayList<>();

        public int getScore() { return score; }
        public void setScore(int score) { this.score = score; }
        public String getCanal() { return canal; }
        public void setCanal(String canal) { this.canal = canal; }
        public String getMensajeCanal() { return mensajeCanal; }
        public void setMensajeCanal(String mensajeCanal) { this.mensajeCanal = mensajeCanal; }
        public String getEstado() { return estado; }
        public void setEstado(String estado) { this.estado = estado; }
        public boolean isPendienteConfirmacion() { return pendienteConfirmacion; }
        public void setPendienteConfirmacion(boolean pendienteConfirmacion) { this.pendienteConfirmacion = pendienteConfirmacion; }
        public List<String> getMotivos() { return motivos; }
        public void setMotivos(List<String> motivos) { this.motivos = motivos; }
    }
}
