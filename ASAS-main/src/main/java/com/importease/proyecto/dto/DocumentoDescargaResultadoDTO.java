package com.importease.proyecto.dto;

import java.io.File;

public class DocumentoDescargaResultadoDTO {
    private final File file;
    private final String fileName;
    private final String contentType;

    public DocumentoDescargaResultadoDTO(File file, String fileName, String contentType) {
        this.file = file;
        this.fileName = fileName;
        this.contentType = contentType;
    }

    public File getFile() {
        return file;
    }

    public String getFileName() {
        return fileName;
    }

    public String getContentType() {
        return contentType;
    }
}
