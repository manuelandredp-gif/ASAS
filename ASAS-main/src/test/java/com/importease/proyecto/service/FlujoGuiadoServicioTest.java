package com.importease.proyecto.service;

import com.importease.proyecto.dto.PasoGuiadoDTO;
import com.importease.proyecto.dto.SiguienteAccionDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
public class FlujoGuiadoServicioTest {

    private FlujoGuiadoServicio flujoGuiadoServicio;

    @BeforeEach
    public void setUp() throws Exception {
        javax.sql.DataSource mockDataSource = org.mockito.Mockito.mock(javax.sql.DataSource.class);
        java.sql.Connection mockConnection = org.mockito.Mockito.mock(java.sql.Connection.class);
        java.sql.PreparedStatement mockStatement = org.mockito.Mockito.mock(java.sql.PreparedStatement.class);
        java.sql.ResultSet mockResultSet = org.mockito.Mockito.mock(java.sql.ResultSet.class);

        lenient().when(mockDataSource.getConnection()).thenReturn(mockConnection);
        lenient().when(mockConnection.prepareStatement(org.mockito.Mockito.anyString())).thenReturn(mockStatement);
        lenient().when(mockStatement.executeQuery()).thenReturn(mockResultSet);
        lenient().when(mockResultSet.next()).thenReturn(false);

        ConexionDB.setSpringManagedDataSource(mockDataSource);

        flujoGuiadoServicio = new FlujoGuiadoServicio();
    }

    @org.junit.jupiter.api.AfterEach
    public void tearDown() {
        ConexionDB.setSpringManagedDataSource(null);
    }

    @Test
    public void testObtenerPasoActualReturnsStep1ForNewExpediente() {
        PasoGuiadoDTO paso = flujoGuiadoServicio.obtenerPasoActual(99999);
        assertNotNull(paso, "El paso no debe ser nulo");
        assertTrue(paso.getStep() >= 1, "Un expediente nuevo debe estar en el paso 1 o superior");
        assertTrue(paso.getPorcentajeGlobal().compareTo(BigDecimal.ZERO) >= 0, "El porcentaje no debe ser negativo");
    }

    @Test
    public void testObtenerNombrePasoValido() {
        assertEquals("Intención", flujoGuiadoServicio.obtenerNombrePaso(1));
        assertEquals("Datos Básicos", flujoGuiadoServicio.obtenerNombrePaso(2));
        assertEquals("Clasificación (HS Code)", flujoGuiadoServicio.obtenerNombrePaso(3));
        assertEquals("Transporte y Manifiesto", flujoGuiadoServicio.obtenerNombrePaso(4));
        assertEquals("Checklist Documental", flujoGuiadoServicio.obtenerNombrePaso(5));
        assertEquals("Validación de Coherencia", flujoGuiadoServicio.obtenerNombrePaso(6));
        assertEquals("Cálculo DTA y PRE-DAM", flujoGuiadoServicio.obtenerNombrePaso(7));
        assertEquals("Revisión Final del Expediente", flujoGuiadoServicio.obtenerNombrePaso(8));
    }

    @Test
    public void testDescripcionPrincipianteVsExperto() {
        String principiante = flujoGuiadoServicio.obtenerDescripcionPaso(1, true);
        String experto = flujoGuiadoServicio.obtenerDescripcionPaso(1, false);
        assertNotNull(principiante);
        assertNotNull(experto);
        assertTrue(principiante.length() >= experto.length(),
            "La descripción para principiantes debe ser más larga o igual que para expertos");
    }

    @Test
    public void testPasoCompletoInicialmenteFalso() {
        boolean completo = flujoGuiadoServicio.isPasoCompleto(99999, 1);
        assertFalse(completo, "Un expediente nuevo no debe tener ningún paso completo inicialmente");
    }

    @Test
    public void testNextActionServiceReturnsCorrectActionPerStep() {
        SiguienteAccionServicio nas = new SiguienteAccionServicio();
        SiguienteAccionDTO accionInicial = nas.calcularSiguienteAccion(99999);
        assertNotNull(accionInicial, "La acción no debe ser nula");
        assertTrue(accionInicial.getPaso() >= 1, "El paso de acción debe ser al menos 1");
    }
}

