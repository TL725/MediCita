package com.medicita.medicita.dto;

import com.medicita.medicita.entity.EstadoCita;
import java.time.LocalDate;
import java.time.LocalTime;

public record ReporteCitaResponse(
        Long id,
        LocalDate fecha,
        LocalTime hora,
        EstadoCita estado,
        String nombrePaciente,
        String nombreMedico,
        String especialidad) {
}