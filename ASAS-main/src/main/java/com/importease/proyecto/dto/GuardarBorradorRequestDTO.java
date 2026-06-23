package com.importease.proyecto.dto;

public class GuardarBorradorRequestDTO {
    private Integer pasoActual;
    private String jsonBorrador;

    public GuardarBorradorRequestDTO() {}

    public Integer getPasoActual() {
        return pasoActual;
    }

    public void setPasoActual(Integer pasoActual) {
        this.pasoActual = pasoActual;
    }

    public String getJsonBorrador() {
        return jsonBorrador;
    }

    public void setJsonBorrador(String jsonBorrador) {
        this.jsonBorrador = jsonBorrador;
    }
}
