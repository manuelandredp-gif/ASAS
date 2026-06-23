package com.importease.proyecto.dto.login;

import com.importease.proyecto.model.Usuario;
import com.importease.proyecto.model.UsuarioDTO;

public class RespuestaLoginDTO {
    private final boolean success;
    private final String mensaje;
    private final UsuarioDTO usuario;
    private final String redirectUrl;

    private RespuestaLoginDTO(boolean success, String mensaje, UsuarioDTO usuario, String redirectUrl) {
        this.success = success;
        this.mensaje = mensaje;
        this.usuario = usuario;
        this.redirectUrl = redirectUrl;
    }

    public static RespuestaLoginDTO success(Usuario usuario) {
        return success(usuario, "dashboard.jsp");
    }

    public static RespuestaLoginDTO success(Usuario usuario, String redirectUrl) {
        return new RespuestaLoginDTO(true, null, new UsuarioDTO(usuario), redirectUrl);
    }

    public static RespuestaLoginDTO failed(String mensaje) {
        return new RespuestaLoginDTO(false, mensaje, null, null);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMensaje() {
        return mensaje;
    }

    public UsuarioDTO getUsuario() {
        return usuario;
    }

    public String getRedirectUrl() {
        return redirectUrl;
    }
}
