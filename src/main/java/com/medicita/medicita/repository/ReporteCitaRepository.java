package com.medicita.medicita.repository;

import com.medicita.medicita.dto.ReporteCitaResponse;
import com.medicita.medicita.dto.ReporteFiltro;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class ReporteCitaRepository {

    @PersistenceContext
    private EntityManager em;

    public List<ReporteCitaResponse> buscar(ReporteFiltro f) {
        StringBuilder jpql = new StringBuilder("""
                select new com.medicita.medicita.dto.ReporteCitaResponse(
                    c.id, c.fecha, c.hora, c.estado, pp.nombre, mp.nombre, e.nombre)
                from Cita c
                join c.paciente pac
                join pac.persona pp
                join c.medico m
                join m.persona mp
                join m.especialidad e
                where 1 = 1
                """);
        Map<String, Object> params = new HashMap<>();

        if (f.desde() != null) {
            jpql.append(" and c.fecha >= :desde");
            params.put("desde", f.desde());
        }
        if (f.hasta() != null) {
            jpql.append(" and c.fecha <= :hasta");
            params.put("hasta", f.hasta());
        }
        if (f.idMedico() != null) {
            jpql.append(" and m.id = :idMedico");
            params.put("idMedico", f.idMedico());
        }
        if (f.idEspecialidad() != null) {
            jpql.append(" and e.id = :idEspecialidad");
            params.put("idEspecialidad", f.idEspecialidad());
        }
        if (f.estado() != null) {
            jpql.append(" and c.estado = :estado");
            params.put("estado", f.estado());
        }
        if (f.idPaciente() != null) {
            jpql.append(" and pac.id = :idPaciente");
            params.put("idPaciente", f.idPaciente());
        }

        jpql.append(" order by c.fecha, c.hora");

        TypedQuery<ReporteCitaResponse> consulta =
                em.createQuery(jpql.toString(), ReporteCitaResponse.class);
        params.forEach(consulta::setParameter);
        return consulta.getResultList();
    }
}