package com.medicita.medicita.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AgendarCitaRequest {

    @NotNull(message = "Debes elegir un médico")
    @Positive(message = "El médico elegido no es válido")
    private Long idMedico;

    @NotNull(message = "La fecha es obligatoria")
    @FutureOrPresent(message = "No puedes agendar citas en fechas pasadas")
    private LocalDate fecha;

    @NotNull(message = "La hora es obligatoria")
    private LocalTime hora;

    @NotBlank(message = "El motivo de la consulta es obligatorio")
    @Size(min = 5, max = 255, message = "El motivo debe tener entre 5 y 255 caracteres")
    private String motivo;

    @AssertTrue(message = "La fecha y hora de la cita deben ser futuras")
    public boolean isFechaYHoraValidas() {
        if (fecha == null || hora == null) {
            return true;
        }
        LocalDateTime fechaHoraCita = LocalDateTime.of(fecha, hora);
        return fechaHoraCita.isAfter(LocalDateTime.now());
    }
}