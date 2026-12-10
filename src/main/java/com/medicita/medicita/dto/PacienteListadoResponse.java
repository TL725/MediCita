package com.medicita.medicita.dto;

import java.time.LocalDate;

public record PacienteListadoResponse(
        Long id, String nombre, String numeroDocumento, String correo, String celular,
        LocalDate fechaNacimiento, String direccion, String genero) {
}