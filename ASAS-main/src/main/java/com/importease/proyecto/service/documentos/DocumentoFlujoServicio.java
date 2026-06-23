package com.importease.proyecto.service.documentos;

import com.importease.proyecto.dto.DocumentoDescargaResultadoDTO;
import com.importease.proyecto.repository.documentos.DocumentoRepositorio;
import com.importease.proyecto.service.LoggerUtil;
import com.importease.proyecto.service.OperacionAutorizacionServicio;

import javax.servlet.http.Part;
import java.io.File;
import java.io.IOException;
import java.net.URLConnection;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DocumentoFlujoServicio {
    private final OperacionAutorizacionServicio authorizationService;
    private final DocumentoRepositorio documentoRepositorio;
    private final DocumentoValidacionServicio validationService;
    private final DocumentoArchivoServicio fileService;
    private final DocumentoConstructorRespuesta responseBuilder;

    public DocumentoFlujoServicio() {
        this(
            new OperacionAutorizacionServicio(),
            new DocumentoRepositorio(),
            new DocumentoValidacionServicio(),
            new DocumentoArchivoServicio(),
            new DocumentoConstructorRespuesta()
        );
    }

    DocumentoFlujoServicio(OperacionAutorizacionServicio authorizationService,
                           DocumentoRepositorio documentoRepositorio,
                           DocumentoValidacionServicio validationService,
                           DocumentoArchivoServicio fileService,
                           DocumentoConstructorRespuesta responseBuilder) {
        this.authorizationService = authorizationService;
        this.documentoRepositorio = documentoRepositorio;
        this.validationService = validationService;
        this.fileService = fileService;
        this.responseBuilder = responseBuilder;
    }

    public List<Map<String, Object>> listarDocumentos(int usuarioId, String importacionIdRaw) {
        int importacionId = parseRequiredPositiveInt(
            importacionIdRaw,
            "Parametro importacionId requerido",
            "Parametro importacionId invalido"
        );
        requireOwnedImportacion(importacionId, usuarioId);
        return documentoRepositorio.listarDocumentos(importacionId);
    }

    public DocumentoDescargaResultadoDTO prepararDescarga(int usuarioId, String documentoIdRaw) {
        int documentoId = parseRequiredPositiveInt(
            documentoIdRaw,
            "ID de documento requerido",
            "ID de documento invalido"
        );
        Map<String, Object> doc = requireDocumentoExistente(documentoId);
        int importacionId = requireImportacionId(doc);
        requireOwnedImportacion(importacionId, usuarioId);

        String relativePath = requireString(doc.get("ruta_archivo"), "El archivo fisico no ha sido cargado");
        String checksumHash = safeString(doc.get("checksum_hash"));

        File file;
        try {
            file = fileService.resolverArchivoExistente(relativePath);
        } catch (SecurityException e) {
            throw new DocumentoGestionException(403, "Acceso denegado al documento", e);
        } catch (IOException e) {
            throw new DocumentoGestionException(404, "Documento no encontrado", e);
        }

        try {
            if (!fileService.verificarChecksum(file, checksumHash)) {
                throw new DocumentoGestionException(409, "El archivo ha sido modificado (checksum mismatch)");
            }
        } catch (DocumentoGestionException e) {
            throw e;
        } catch (Exception e) {
            LoggerUtil.error("Error al verificar integridad del documento", e);
            throw new DocumentoGestionException(500, "No se pudo verificar la integridad del documento", e);
        }

        return new DocumentoDescargaResultadoDTO(file, extractDownloadFileName(file), determineContentType(file));
    }

    public Map<String, Object> subirDocumento(int usuarioId,
                                              String importacionIdRaw,
                                              String tipoDocumentoRaw,
                                              Part filePart,
                                              String remoteAddr) {
        if (importacionIdRaw == null || importacionIdRaw.isBlank() || tipoDocumentoRaw == null || tipoDocumentoRaw.isBlank()) {
            throw new DocumentoGestionException(400, "Parametros importacionId y tipoDocumento requeridos");
        }

        int importacionId = parseRequiredPositiveInt(
            importacionIdRaw,
            "Parametro importacionId requerido",
            "Parametro importacionId invalido"
        );
        String tipoDocumento = validationService.normalizarTipoDocumento(tipoDocumentoRaw);
        if (!validationService.isTipoDocumentoPermitido(tipoDocumento)) {
            throw new DocumentoGestionException(
                400,
                "tipoDocumento invalido. Valores permitidos: FACTURA_COMERCIAL, BILL_OF_LADING, CERTIFICADO_ORIGEN"
            );
        }

        requireOwnedImportacion(importacionId, usuarioId);

        try {
            String validationError = validationService.validarArchivo(filePart);
            if (validationError != null) {
                throw new DocumentoGestionException(400, validationError);
            }

            String submittedFileName = validationService.getSubmittedFileName(filePart);
            DocumentoArchivoServicio.GuardadoResultado storedDocument = fileService.guardar(filePart, submittedFileName);
            boolean guardado = documentoRepositorio.registrarDocumento(
                importacionId,
                tipoDocumento,
                storedDocument.getRelativePath(),
                storedDocument.getChecksumHash()
            );

            if (!guardado) {
                throw new DocumentoGestionException(500, "Error al registrar el documento en la base de datos");
            }

            documentoRepositorio.registrarEventoAuditoria(
                usuarioId,
                "CARGAR_DOCUMENTO",
                "operaciones",
                importacionId,
                "Carga de documento: " + tipoDocumento + " para la operacion " + importacionId,
                remoteAddr
            );

            return responseBuilder.uploadSuccess(
                storedDocument.getRelativePath(),
                submittedFileName,
                storedDocument.getChecksumHash()
            );
        } catch (DocumentoGestionException e) {
            throw e;
        } catch (SecurityException e) {
            throw new DocumentoGestionException(403, "Acceso denegado al documento", e);
        } catch (Exception e) {
            LoggerUtil.error("Error al procesar subida de documento", e);
            throw new DocumentoGestionException(500, "Error interno al subir el archivo. Intente nuevamente.", e);
        }
    }

    public Map<String, Object> eliminarDocumento(int usuarioId, String documentoIdRaw, String remoteAddr) {
        int documentoId = parseRequiredPositiveInt(
            documentoIdRaw,
            "ID de documento requerido",
            "ID de documento invalido"
        );
        Map<String, Object> doc = requireDocumentoExistente(documentoId);
        int importacionId = requireImportacionId(doc);
        requireOwnedImportacion(importacionId, usuarioId);

        String tipoDocumento = requireString(doc.get("tipo_documento"), "Documento invalido");
        boolean eliminado = documentoRepositorio.eliminarDocumento(documentoId, importacionId, tipoDocumento);
        if (!eliminado) {
            throw new DocumentoGestionException(500, "Error al eliminar el documento en la base de datos");
        }

        documentoRepositorio.registrarEventoAuditoria(
            usuarioId,
            "ELIMINAR_DOCUMENTO",
            "operaciones",
            importacionId,
            "Eliminacion de documento " + tipoDocumento + " (Soft-Delete) en la operacion " + importacionId,
            remoteAddr
        );

        return Map.of("mensaje", "Documento eliminado exitosamente");
    }

    private void requireOwnedImportacion(int importacionId, int usuarioId) {
        if (!authorizationService.isOperacionOwnedByUser(importacionId, usuarioId)) {
            throw new DocumentoGestionException(403, "Acceso no autorizado");
        }
    }

    private Map<String, Object> requireDocumentoExistente(int documentoId) {
        if (documentoId <= 0) {
            throw new DocumentoGestionException(400, "ID de documento invalido");
        }

        Map<String, Object> doc = documentoRepositorio.obtenerDocumentoPorId(documentoId);
        if (doc == null) {
            throw new DocumentoGestionException(404, "Documento no encontrado");
        }
        return doc;
    }

    private int requireImportacionId(Map<String, Object> doc) {
        Number importacionIdNum = doc == null ? null : (Number) doc.get("importacion_id");
        if (importacionIdNum == null || importacionIdNum.intValue() <= 0) {
            throw new DocumentoGestionException(404, "Documento invalido");
        }
        return importacionIdNum.intValue();
    }

    private int parseRequiredPositiveInt(String rawValue, String requiredMessage, String invalidMessage) {
        if (rawValue == null || rawValue.isBlank()) {
            throw new DocumentoGestionException(400, requiredMessage);
        }

        int parsed = validationService.parsePositiveInt(rawValue, -1);
        if (parsed <= 0) {
            throw new DocumentoGestionException(400, invalidMessage);
        }
        return parsed;
    }

    private String requireString(Object value, String errorMessage) {
        String text = safeString(value);
        if (text.isBlank()) {
            throw new DocumentoGestionException(404, errorMessage);
        }
        return text;
    }

    private String safeString(Object value) {
        return value == null ? "" : String.valueOf(value).trim();
    }

    private String extractDownloadFileName(File file) {
        if (file == null) {
            return "documento";
        }

        String fileName = file.getName();
        int underscoreIndex = fileName.indexOf('_');
        if (underscoreIndex >= 0 && underscoreIndex < fileName.length() - 1) {
            return fileName.substring(underscoreIndex + 1);
        }
        return fileName;
    }

    private String determineContentType(File file) {
        if (file == null) {
            return "application/octet-stream";
        }

        String guessed = URLConnection.guessContentTypeFromName(file.getName());
        if (guessed != null && !guessed.isBlank()) {
            return guessed;
        }

        String extension = validationService.getFileExtension(file.getName()).toLowerCase(Locale.ROOT);
        switch (extension) {
            case "pdf":
                return "application/pdf";
            case "jpg":
            case "jpeg":
                return "image/jpeg";
            case "png":
                return "image/png";
            default:
                return "application/octet-stream";
        }
    }
}
