package com.importease.proyecto.service.documentos;

public class DocumentoGestionException extends RuntimeException {
    private final int statusCode;

    public DocumentoGestionException(int statusCode, String message) {
        super(message);
        this.statusCode = statusCode;
    }

    public DocumentoGestionException(int statusCode, String message, Throwable cause) {
        super(message, cause);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
