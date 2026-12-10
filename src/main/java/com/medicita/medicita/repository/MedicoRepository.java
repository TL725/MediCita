package com.medicita.medicita.repository;

import com.medicita.medicita.dto.MedicoResponse;
import com.medicita.medicita.entity.Medico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface MedicoRepository extends JpaRepository<Medico, Long> {
    List<Medico> findByEspecialidadId(Long idEspecialidad);
    Optional<Medico> findByPersonaId(Long idPersona);

    @Query("""
            select new com.medicita.medicita.dto.MedicoResponse(
                m.id, p.nombre, p.correo, u.nombreUsuario,
                m.tarjetaProfesional, e.nombre)
                m.tarjetaProfesional, e.nombre, p.celular)
            from Medico m
            join m.persona p
            join m.especialidad e
            join Usuario u on u.persona = p
            order by p.nombre
            """)
    List<MedicoResponse> listarConEspecialidad();
}