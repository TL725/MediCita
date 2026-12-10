package com.medicita.medicita.dto;

import com.medicita.medicita.entity.EstadoCita;
import java.time.LocalDate;

public record ReporteFiltro(
        LocalDate desde,
        LocalDate hasta,
        Long idMedico,
        Long idEspecialidad,
        EstadoCita estado,
        Long idPaciente) {
}