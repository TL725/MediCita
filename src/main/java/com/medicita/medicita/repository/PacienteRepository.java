package com.medicita.medicita.repository;

import com.medicita.medicita.entity.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PacienteRepository extends JpaRepository<Paciente, Long> {
    Optional<Paciente> findByPersonaId(Long idPersona);

        @org.springframework.data.jpa.repository.Query("""
            select new com.medicita.medicita.dto.PacienteListadoResponse(
                p.id, pe.nombre, pe.numeroDocumento, pe.correo, pe.celular,
                p.fechaNacimiento, p.direccion, p.genero)
            from Paciente p
            join p.persona pe
            order by pe.nombre
            """)
    java.util.List<com.medicita.medicita.dto.PacienteListadoResponse> listarParaAdmin();
}