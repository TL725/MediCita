package com.medicita.medicita.dto;

import jakarta.validation.constraints.NotNull;

public record CambiarActivoRequest(
        @NotNull(message = "El campo activo es obligatorio") Boolean activo) {
}