package com.importease.proyecto.service.guidedflow;

import com.importease.proyecto.dto.BloqueoPasoResultadoDTO;
import com.importease.proyecto.dto.PasoGuiadoDTO;
import com.importease.proyecto.service.CoherenciaAduaneraServicio;
import com.importease.proyecto.service.FlujoGuiadoServicio;
import com.importease.proyecto.service.OperacionAutorizacionServicio;
import com.importease.proyecto.service.SaludPanelServicio;
import com.importease.proyecto.service.SiguienteAccionServicio;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WizardFlujoServicioTest {

    @Test
    void bloquearPasoUsaMotivoPorDefectoCuandoVieneVacio() {
        RecordingFlujoGuiadoServicio flujoGuiadoServicio = new RecordingFlujoGuiadoServicio();
        WizardFlujoServicio servicio = new WizardFlujoServicio(
            new AllowAllOperacionAutorizacionServicio(),
            flujoGuiadoServicio,
            new SiguienteAccionServicio(),
            new SaludPanelServicio(),
            new CoherenciaAduaneraServicio()
        );

        BloqueoPasoResultadoDTO resultado = servicio.bloquearPaso(10, 55, "   ");

        assertTrue(resultado.isSuccess());
        assertEquals("Bloqueado por el usuario", resultado.getMotivo());
        assertEquals(55, flujoGuiadoServicio.lastExpedienteId);
        assertEquals("Bloqueado por el usuario", flujoGuiadoServicio.lastMotivo);
    }

    @Test
    void bloquearPasoRecortaEspaciosExternos() {
        RecordingFlujoGuiadoServicio flujoGuiadoServicio = new RecordingFlujoGuiadoServicio();
        WizardFlujoServicio servicio = new WizardFlujoServicio(
            new AllowAllOperacionAutorizacionServicio(),
            flujoGuiadoServicio,
            new SiguienteAccionServicio(),
            new SaludPanelServicio(),
            new CoherenciaAduaneraServicio()
        );

        BloqueoPasoResultadoDTO resultado = servicio.bloquearPaso(10, 55, "  Revision manual  ");

        assertTrue(resultado.isSuccess());
        assertEquals("Revision manual", resultado.getMotivo());
        assertEquals("Revision manual", flujoGuiadoServicio.lastMotivo);
    }

    private static final class AllowAllOperacionAutorizacionServicio extends OperacionAutorizacionServicio {
        @Override
        public boolean isOperacionOwnedByUser(int operacionId, int usuarioId) {
            return true;
        }
    }

    private static final class RecordingFlujoGuiadoServicio extends FlujoGuiadoServicio {
        private int lastExpedienteId;
        private String lastMotivo;

        @Override
        public void bloquearPaso(int expedienteId, String motivo) {
            this.lastExpedienteId = expedienteId;
            this.lastMotivo = motivo;
        }

        @Override
        public PasoGuiadoDTO obtenerPasoActual(int expedienteId) {
            return new PasoGuiadoDTO(1, "Paso 1", "Paso 1", "PENDIENTE", null, BigDecimal.ZERO);
        }
    }
}
