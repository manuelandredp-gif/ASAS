package com.importease.proyecto.service.documentos;

import com.importease.proyecto.dto.DocumentoDescargaResultadoDTO;
import com.importease.proyecto.repository.documentos.DocumentoRepositorio;
import com.importease.proyecto.service.OperacionAutorizacionServicio;
import org.junit.jupiter.api.Test;

import javax.servlet.http.Part;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DocumentoFlujoServicioTest {

    @Test
    void subirDocumentoDevuelveContratoEsperado() throws Exception {
        File tempFile = Files.createTempFile("importease", ".pdf").toFile();
        RecordingDocumentoRepositorio repositorio = new RecordingDocumentoRepositorio();
        DocumentoFlujoServicio servicio = new DocumentoFlujoServicio(
            new AllowAllOperacionAutorizacionServicio(),
            repositorio,
            new DocumentoValidacionServicio(),
            new StubDocumentoArchivoServicio(tempFile),
            new DocumentoConstructorRespuesta()
        );

        Map<String, Object> respuesta = servicio.subirDocumento(
            77,
            "15",
            " factura_comercial ",
            new InMemoryPart("factura.pdf", "application/pdf", validPdfBytes()),
            "127.0.0.1"
        );

        assertEquals("Archivo cargado exitosamente", respuesta.get("mensaje"));
        assertEquals("uploads/uuid_factura.pdf", respuesta.get("ruta"));
        assertEquals("factura.pdf", respuesta.get("nombre"));
        assertEquals("checksum-123", respuesta.get("checksum_hash"));
        assertEquals(15, repositorio.lastRegistrarImportacionId);
        assertEquals("FACTURA_COMERCIAL", repositorio.lastRegistrarTipoDocumento);
        assertEquals("uploads/uuid_factura.pdf", repositorio.lastRegistrarRuta);
        assertEquals("checksum-123", repositorio.lastRegistrarChecksum);
        assertTrue(repositorio.auditoriaRegistrada);
    }

    @Test
    void prepararDescargaDerivaNombreYTipo() throws Exception {
        File tempFile = new File(System.getProperty("java.io.tmpdir"), "uuid_factura.pdf");
        RecordingDocumentoRepositorio repositorio = new RecordingDocumentoRepositorio();
        repositorio.documentoDetalle = new HashMap<>();
        repositorio.documentoDetalle.put("id", 33);
        repositorio.documentoDetalle.put("importacion_id", 15);
        repositorio.documentoDetalle.put("tipo_documento", "FACTURA_COMERCIAL");
        repositorio.documentoDetalle.put("ruta_archivo", "uploads/uuid_factura.pdf");
        repositorio.documentoDetalle.put("checksum_hash", "checksum-123");

        DocumentoFlujoServicio servicio = new DocumentoFlujoServicio(
            new AllowAllOperacionAutorizacionServicio(),
            repositorio,
            new DocumentoValidacionServicio(),
            new StubDocumentoArchivoServicio(tempFile),
            new DocumentoConstructorRespuesta()
        );

        DocumentoDescargaResultadoDTO respuesta = servicio.prepararDescarga(77, "33");

        assertNotNull(respuesta.getFile());
        assertEquals("factura.pdf", respuesta.getFileName());
        assertEquals("application/pdf", respuesta.getContentType());
    }

    @Test
    void eliminarDocumentoDevuelveMensajeYAuditoria() {
        RecordingDocumentoRepositorio repositorio = new RecordingDocumentoRepositorio();
        repositorio.documentoDetalle = new HashMap<>();
        repositorio.documentoDetalle.put("id", 99);
        repositorio.documentoDetalle.put("importacion_id", 15);
        repositorio.documentoDetalle.put("tipo_documento", "BILL_OF_LADING");
        repositorio.documentoDetalle.put("ruta_archivo", "uploads/uuid_bl.pdf");
        repositorio.documentoDetalle.put("checksum_hash", "checksum-456");

        DocumentoFlujoServicio servicio = new DocumentoFlujoServicio(
            new AllowAllOperacionAutorizacionServicio(),
            repositorio,
            new DocumentoValidacionServicio(),
            new StubDocumentoArchivoServicio(new File(System.getProperty("java.io.tmpdir"))),
            new DocumentoConstructorRespuesta()
        );

        Map<String, Object> respuesta = servicio.eliminarDocumento(77, "99", "127.0.0.1");

        assertEquals("Documento eliminado exitosamente", respuesta.get("mensaje"));
        assertTrue(repositorio.eliminarDocumentoCalled);
        assertTrue(repositorio.auditoriaRegistrada);
        assertEquals(99, repositorio.lastEliminarDocumentoId);
        assertEquals(15, repositorio.lastEliminarImportacionId);
        assertEquals("BILL_OF_LADING", repositorio.lastEliminarTipoDocumento);
    }

    private static byte[] validPdfBytes() {
        return "%PDF-1.4\n%Documento de prueba".getBytes(StandardCharsets.UTF_8);
    }

    private static final class AllowAllOperacionAutorizacionServicio extends OperacionAutorizacionServicio {
        @Override
        public boolean isOperacionOwnedByUser(int operacionId, int usuarioId) {
            return true;
        }
    }

    private static final class RecordingDocumentoRepositorio extends DocumentoRepositorio {
        private int lastRegistrarImportacionId;
        private String lastRegistrarTipoDocumento;
        private String lastRegistrarRuta;
        private String lastRegistrarChecksum;
        private int lastEliminarDocumentoId;
        private int lastEliminarImportacionId;
        private String lastEliminarTipoDocumento;
        private boolean eliminarDocumentoCalled;
        private boolean auditoriaRegistrada;
        private Map<String, Object> documentoDetalle = Map.of();

        @Override
        public boolean registrarDocumento(int importacionId, String tipoDoc, String rutaArchivo, String checksumHash) {
            this.lastRegistrarImportacionId = importacionId;
            this.lastRegistrarTipoDocumento = tipoDoc;
            this.lastRegistrarRuta = rutaArchivo;
            this.lastRegistrarChecksum = checksumHash;
            return true;
        }

        @Override
        public boolean eliminarDocumento(int id, int importacionId, String tipoDoc) {
            this.eliminarDocumentoCalled = true;
            this.lastEliminarDocumentoId = id;
            this.lastEliminarImportacionId = importacionId;
            this.lastEliminarTipoDocumento = tipoDoc;
            return true;
        }

        @Override
        public void registrarEventoAuditoria(int usuarioId, String accion, String entidadId, int operacionId, String detalle, String ip) {
            this.auditoriaRegistrada = true;
        }

        @Override
        public Map<String, Object> obtenerDocumentoPorId(int id) {
            return documentoDetalle;
        }
    }

    private static final class StubDocumentoArchivoServicio extends DocumentoArchivoServicio {
        private final File file;

        private StubDocumentoArchivoServicio(File file) {
            this.file = file;
        }

        @Override
        public GuardadoResultado guardar(Part filePart, String submittedFileName) {
            return new GuardadoResultado("uploads/uuid_factura.pdf", submittedFileName, "checksum-123", file);
        }

        @Override
        public File resolverArchivoExistente(String relativePath) {
            return file;
        }

        @Override
        public boolean verificarChecksum(File file, String expectedHash) {
            return true;
        }
    }

    private static final class InMemoryPart implements Part {
        private final String submittedFileName;
        private final String contentType;
        private final byte[] content;

        private InMemoryPart(String submittedFileName, String contentType, byte[] content) {
            this.submittedFileName = submittedFileName;
            this.contentType = contentType;
            this.content = content;
        }

        @Override
        public InputStream getInputStream() {
            return new ByteArrayInputStream(content);
        }

        @Override
        public String getContentType() {
            return contentType;
        }

        @Override
        public String getName() {
            return "file";
        }

        @Override
        public String getSubmittedFileName() {
            return submittedFileName;
        }

        @Override
        public long getSize() {
            return content.length;
        }

        @Override
        public void write(String fileName) {
        }

        @Override
        public void delete() {
        }

        @Override
        public String getHeader(String name) {
            return null;
        }

        @Override
        public Collection<String> getHeaders(String name) {
            return List.of();
        }

        @Override
        public Collection<String> getHeaderNames() {
            return List.of();
        }
    }
}
