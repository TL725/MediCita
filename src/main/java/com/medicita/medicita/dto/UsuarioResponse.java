package com.medicita.medicita.dto;

public record UsuarioResponse(
        Long id,
        String nombreUsuario,
        String nombre,
        String correo,
        String rol,
        Boolean activo) {
}