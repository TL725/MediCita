package com.medicita.medicita.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UsuarioListadoResponse {

    private Long id;
    private String nombreUsuario;
    private String nombre;
    private String rol;
}