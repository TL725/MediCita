package com.medicita.medicita.service;

import com.medicita.medicita.entity.Especialidad;
import com.medicita.medicita.exception.ConflictoException;
import com.medicita.medicita.exception.RecursoNoEncontradoException;
import com.medicita.medicita.repository.EspecialidadRepository;
import org.springframework.stereotype.Service;
import com.medicita.medicita.repository.MedicoRepository;

import java.util.List;

@Service
public class EspecialidadService {

   private final EspecialidadRepository repository;
    private final MedicoRepository medicoRepository;

    public EspecialidadService(EspecialidadRepository repository, MedicoRepository medicoRepository) {
        this.repository = repository;
        this.medicoRepository = medicoRepository;
}
    public Especialidad crear(String nombre) {
        String limpio = nombre.trim();
        boolean existe = repository.findAll().stream()
                .anyMatch(e -> e.getNombre().equalsIgnoreCase(limpio));
        if (existe) {
            throw new ConflictoException("La especialidad ya existe");
        }
        Especialidad e = new Especialidad();
        e.setNombre(limpio);
        return repository.save(e);
    }

    public List<Especialidad> listar() {
        return repository.findAll();
    }

    public Especialidad editar(Long id, String nombre) {
    Especialidad e = repository.findById(id)
            .orElseThrow(() -> new RecursoNoEncontradoException("Especialidad no encontrada"));
    String limpio = nombre.trim();
    boolean existeOtra = repository.findAll().stream()
            .anyMatch(o -> !o.getId().equals(id)
                    && o.getNombre().equalsIgnoreCase(limpio));
    if (existeOtra) {
        throw new ConflictoException("La especialidad ya existe");
    }
    e.setNombre(limpio);
    return repository.save(e);
}

public void eliminar(Long id) {
    Especialidad e = repository.findById(id)
            .orElseThrow(() -> new RecursoNoEncontradoException("Especialidad no encontrada"));
    if (!medicoRepository.findByEspecialidadId(id).isEmpty()) {
        throw new ConflictoException("No se puede eliminar: la especialidad tiene médicos asignados");
    }
    repository.delete(e);
}
}