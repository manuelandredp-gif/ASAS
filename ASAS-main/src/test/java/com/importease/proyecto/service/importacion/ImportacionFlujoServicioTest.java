package com.importease.proyecto.service.importacion;

import com.importease.proyecto.dto.DocumentoOperacionResultadoDTO;
import com.importease.proyecto.repository.BorradorRepositorio;
import com.importease.proyecto.repository.ImportacionRepositorio;
import com.importease.proyecto.service.AduanasServicio;
import com.importease.proyecto.service.ImportacionServicio;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ImportacionFlujoServicioTest {

    @Test
    void registrarDocumentoOperacionRechazaTipoInvalido() throws Exception {
        ImportacionFlujoServicio servicio = new ImportacionFlujoServicio(
            new ImportacionRepositorio(),
            new BorradorRepositorio(),
            new ImportacionServicio(),
            new AduanasServicio()
        );

        assertThrows(IllegalArgumentException.class, () -> servicio.registrarDocumentoOperacion(1, 1, "OTRO"));
    }

    @Test
    void documentoOperacionResultadoMantieneEstructura() {
        DocumentoOperacionResultadoDTO dto = new DocumentoOperacionResultadoDTO(true, "Aviso", false);
        assertTrue(dto.isSuccess());
        assertEquals("Aviso", dto.getWarning());
        assertFalse(dto.isTieneArchivos());
    }
}
