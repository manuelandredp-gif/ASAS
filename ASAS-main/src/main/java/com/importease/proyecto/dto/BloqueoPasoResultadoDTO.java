package com.importease.proyecto.dto;

public class BloqueoPasoResultadoDTO {
    private boolean success;
    private String motivo;

    public BloqueoPasoResultadoDTO() {}

    public BloqueoPasoResultadoDTO(boolean success, String motivo) {
        this.success = success;
        this.motivo = motivo;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }
}
