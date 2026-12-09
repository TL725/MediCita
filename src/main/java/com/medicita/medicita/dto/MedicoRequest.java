package com.medicita.medicita.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record MedicoRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
        String nombre,

        @NotBlank(message = "El tipo de documento es obligatorio")
        String tipoDocumento,

        @NotBlank(message = "El número de documento es obligatorio")
        @Pattern(regexp = "^[0-9]{6,12}$", message = "El número de documento debe tener entre 6 y 12 dígitos")
        String numeroDocumento,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato válido")
        @Pattern(
                regexp = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
                message = "El correo no tiene un formato válido"
        )
        String correo,

        @NotBlank(message = "El celular es obligatorio")
        @Pattern(regexp = "^[0-9]{7,15}$", message = "El celular debe contener solo números (entre 7 y 15 dígitos)")
        String celular,

        @NotBlank(message = "El nombre de usuario es obligatorio")
        @Size(min = 4, max = 40, message = "El nombre de usuario debe tener entre 4 y 40 caracteres")
        String nombreUsuario,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 8, max = 100, message = "La contraseña debe tener mínimo 8 caracteres")
        String password,

        @NotBlank(message = "La tarjeta profesional es obligatoria")
        @Size(min = 3, max = 50, message = "La tarjeta profesional debe tener entre 3 y 50 caracteres")
        String tarjetaProfesional,

        @NotNull(message = "Debes elegir una especialidad")
        @Positive(message = "La especialidad elegida no es válida")
        Long idEspecialidad) {
}