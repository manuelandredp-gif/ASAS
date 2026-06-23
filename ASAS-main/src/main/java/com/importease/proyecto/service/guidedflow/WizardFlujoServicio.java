package com.importease.proyecto.service.guidedflow;

import com.importease.proyecto.dto.BloqueoPasoResultadoDTO;
import com.importease.proyecto.dto.IncidenciaCoherenciaDTO;
import com.importease.proyecto.dto.PanelSaludDTO;
import com.importease.proyecto.dto.PasoGuiadoDTO;
import com.importease.proyecto.dto.SiguienteAccionDTO;
import com.importease.proyecto.service.CoherenciaAduaneraServicio;
import com.importease.proyecto.service.FlujoGuiadoServicio;
import com.importease.proyecto.service.OperacionAutorizacionServicio;
import com.importease.proyecto.service.SaludPanelServicio;
import com.importease.proyecto.service.SiguienteAccionServicio;

import java.util.List;

public class WizardFlujoServicio {
    private static final String MOTIVO_BLOQUEO_DEFECTO = "Bloqueado por el usuario";

    private final OperacionAutorizacionServicio autorizacionServicio;
    private final FlujoGuiadoServicio flujoGuiadoServicio;
    private final SiguienteAccionServicio siguienteAccionServicio;
    private final SaludPanelServicio saludPanelServicio;
    private final CoherenciaAduaneraServicio coherenciaAduaneraServicio;

    public WizardFlujoServicio() {
        this(
            new OperacionAutorizacionServicio(),
            new FlujoGuiadoServicio(),
            new SiguienteAccionServicio(),
            new SaludPanelServicio(),
            new CoherenciaAduaneraServicio()
        );
    }

    WizardFlujoServicio(OperacionAutorizacionServicio autorizacionServicio,
                        FlujoGuiadoServicio flujoGuiadoServicio,
                        SiguienteAccionServicio siguienteAccionServicio,
                        SaludPanelServicio saludPanelServicio,
                        CoherenciaAduaneraServicio coherenciaAduaneraServicio) {
        this.autorizacionServicio = autorizacionServicio;
        this.flujoGuiadoServicio = flujoGuiadoServicio;
        this.siguienteAccionServicio = siguienteAccionServicio;
        this.saludPanelServicio = saludPanelServicio;
        this.coherenciaAduaneraServicio = coherenciaAduaneraServicio;
    }

    public PasoGuiadoDTO obtenerPasoActual(int usuarioId, int expedienteId) {
        requireOwned(usuarioId, expedienteId);
        return flujoGuiadoServicio.obtenerPasoActual(expedienteId);
    }

    public SiguienteAccionDTO obtenerSiguienteAccion(int usuarioId, int expedienteId) {
        requireOwned(usuarioId, expedienteId);
        return siguienteAccionServicio.calcularSiguienteAccion(expedienteId);
    }

    public PanelSaludDTO obtenerSalud(int usuarioId, int expedienteId) {
        requireOwned(usuarioId, expedienteId);
        return saludPanelServicio.calcularSalud(expedienteId);
    }

    public List<IncidenciaCoherenciaDTO> verificarCoherencia(int usuarioId, int expedienteId) {
        requireOwned(usuarioId, expedienteId);
        return coherenciaAduaneraServicio.verificarCoherencia(expedienteId);
    }

    public PasoGuiadoDTO avanzarPaso(int usuarioId, int expedienteId) {
        requireOwned(usuarioId, expedienteId);
        return flujoGuiadoServicio.avanzarPaso(expedienteId, usuarioId);
    }

    public PasoGuiadoDTO retrocederPaso(int usuarioId, int expedienteId) {
        requireOwned(usuarioId, expedienteId);
        return flujoGuiadoServicio.retrocederPaso(expedienteId, usuarioId);
    }

    public BloqueoPasoResultadoDTO bloquearPaso(int usuarioId, int expedienteId, String motivo) {
        requireOwned(usuarioId, expedienteId);
        String resolvedMotivo = normalizarMotivo(motivo);
        flujoGuiadoServicio.bloquearPaso(expedienteId, resolvedMotivo);
        return new BloqueoPasoResultadoDTO(true, resolvedMotivo);
    }

    private void requireOwned(int usuarioId, int expedienteId) {
        if (!autorizacionServicio.isOperacionOwnedByUser(expedienteId, usuarioId)) {
            throw new SecurityException("No autorizado para este expediente");
        }
    }

    private String normalizarMotivo(String motivo) {
        if (motivo == null || motivo.isBlank()) {
            return MOTIVO_BLOQUEO_DEFECTO;
        }
        return motivo.trim();
    }
}
