package com.importease.proyecto.service;

import com.importease.proyecto.model.Usuario;
import com.importease.proyecto.repository.UsuarioRepositorio;
import com.importease.proyecto.service.login.HashContrasenaServicio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UsuarioServicioTest {

    @Mock
    private UsuarioRepositorio usuarioRepositorio;

    @Mock
    private ContribuyenteServicio contribuyenteServicio;

    private UsuarioServicio usuarioServicio;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        usuarioServicio = new UsuarioServicio(usuarioRepositorio, contribuyenteServicio, new HashContrasenaServicio());
    }

    @Test
    void registrarUsuarioNormalizaDatosYCompletaValoresPorDefecto() {
        Usuario user = new Usuario();
        user.setEmail("  Demo@Empresa.com  ");
        user.setPasswordHash("Password1!");
        user.setRuc("20123456789");
        user.setRazonSocial("  Importaciones Demo SAC  ");
        user.setNivelExperiencia("frecuente");

        when(usuarioRepositorio.buscarPorEmail("demo@empresa.com")).thenReturn(null);
        when(usuarioRepositorio.buscarPorRuc("20123456789")).thenReturn(null);
        when(contribuyenteServicio.validarRuc("20123456789")).thenReturn(null);
        when(usuarioRepositorio.crearUsuario(any(Usuario.class))).thenReturn(true);

        StringBuilder mensaje = new StringBuilder();
        boolean ok = usuarioServicio.registrarUsuario(user, mensaje);

        assertTrue(ok);
        assertEquals("", mensaje.toString());

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepositorio).crearUsuario(captor.capture());
        Usuario saved = captor.getValue();

        assertEquals("demo@empresa.com", saved.getEmail());
        assertEquals("Importaciones Demo SAC", saved.getRazonSocial());
        assertEquals("FRECUENTE", saved.getNivelExperiencia());
        assertEquals("{\"ocultarConsejos\":false}", saved.getPreferencias());
        assertEquals("IMPORTADOR_ESTANDAR", saved.getPerfil());
        assertFalse(saved.isRucValidado());
        assertNotEquals("Password1!", saved.getPasswordHash());
    }

    @Test
    void registrarUsuarioRechazaRazonSocialVacia() {
        Usuario user = new Usuario();
        user.setEmail("demo@empresa.com");
        user.setPasswordHash("Password1!");
        user.setRuc("20123456789");
        user.setRazonSocial("   ");

        when(usuarioRepositorio.buscarPorEmail("demo@empresa.com")).thenReturn(null);
        when(usuarioRepositorio.buscarPorRuc("20123456789")).thenReturn(null);

        StringBuilder mensaje = new StringBuilder();
        boolean ok = usuarioServicio.registrarUsuario(user, mensaje);

        assertFalse(ok);
        assertTrue(mensaje.toString().contains("Razon social invalida"));
        verify(usuarioRepositorio, never()).crearUsuario(any());
    }
}
