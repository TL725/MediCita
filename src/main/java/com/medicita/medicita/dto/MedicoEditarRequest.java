package com.medicita.medicita.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MedicoEditarRequest(
        @NotBlank String nombre,
        @NotBlank String correo,
        @NotBlank String celular,
        @NotBlank String tarjetaProfesional,
        @NotNull Long idEspecialidad) {
}