package com.importease.proyecto.dto;

public class DocumentoOperacionResultadoDTO {
    private boolean success;
    private String warning;
    private boolean tieneArchivos;

    public DocumentoOperacionResultadoDTO() {}

    public DocumentoOperacionResultadoDTO(boolean success, String warning, boolean tieneArchivos) {
        this.success = success;
        this.warning = warning;
        this.tieneArchivos = tieneArchivos;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getWarning() {
        return warning;
    }

    public void setWarning(String warning) {
        this.warning = warning;
    }

    public boolean isTieneArchivos() {
        return tieneArchivos;
    }

    public void setTieneArchivos(boolean tieneArchivos) {
        this.tieneArchivos = tieneArchivos;
    }
}
