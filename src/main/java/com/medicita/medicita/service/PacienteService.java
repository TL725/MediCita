package com.medicita.medicita.service;

import com.medicita.medicita.dto.PacienteEditarRequest;
import com.medicita.medicita.dto.PacienteResponse;
import com.medicita.medicita.entity.Paciente;
import com.medicita.medicita.entity.Persona;
import com.medicita.medicita.entity.Usuario;
import com.medicita.medicita.exception.ConflictoException;
import com.medicita.medicita.exception.RecursoNoEncontradoException;
import com.medicita.medicita.repository.PacienteRepository;
import com.medicita.medicita.repository.PersonaRepository;
import com.medicita.medicita.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.medicita.medicita.repository.CitaRepository;

@Service
public class PacienteService {

    private final PacienteRepository pacienteRepository;
    private final PersonaRepository personaRepository;
    private final UsuarioRepository usuarioRepository;
    private final CitaRepository citaRepository;

    public PacienteService(PacienteRepository pacienteRepository,
            PersonaRepository personaRepository,
            UsuarioRepository usuarioRepository,
            CitaRepository citaRepository) {
        this.pacienteRepository = pacienteRepository;
        this.personaRepository = personaRepository;
        this.usuarioRepository = usuarioRepository;
        this.citaRepository = citaRepository;
    }

    @Transactional
    public PacienteResponse editar(Long id, PacienteEditarRequest request) {

        // PASO 1: buscar al paciente (404 si no existe)
        Paciente paciente = pacienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Paciente no encontrado"));
        Persona persona = paciente.getPersona();

        // PASO 2: correo repetido en OTRA persona (409), ignorando la propia fila
        if (personaRepository.existsByCorreoAndIdNot(request.correo(), persona.getId())) {
            throw new ConflictoException("El correo ya está registrado");
        }

        // PASO 3: modificar y guardar la Persona
        persona.setNombre(request.nombre());
        persona.setCorreo(request.correo());
        persona.setCelular(request.celular());
        personaRepository.save(persona);

        // PASO 4: modificar y guardar el Paciente
        paciente.setFechaNacimiento(request.fechaNacimiento());
        paciente.setDireccion(request.direccion());
        paciente.setGenero(request.genero());
        paciente = pacienteRepository.save(paciente);

        // PASO 5: buscar el nombre de usuario para la respuesta
        String nombreUsuario = usuarioRepository.findByPersonaId(persona.getId())
                .stream()
                .findFirst()
                .map(Usuario::getNombreUsuario)
                .orElse(null);

        return new PacienteResponse(paciente.getId(), persona.getNombre(),
                persona.getCorreo(), nombreUsuario);
    }

    @Transactional(readOnly = true)
    public java.util.List<com.medicita.medicita.dto.PacienteListadoResponse> listar() {
        return pacienteRepository.listarParaAdmin();
    }

    @Transactional
    public void eliminar(Long id) {
        Paciente paciente = pacienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Paciente no encontrado"));

        if (!citaRepository.findByPacienteId(id).isEmpty()) {
            throw new ConflictoException("No se puede eliminar: el paciente tiene citas asociadas");
        }

        Persona persona = paciente.getPersona();
        pacienteRepository.delete(paciente);
        usuarioRepository.deleteAll(usuarioRepository.findByPersonaId(persona.getId()));
        personaRepository.delete(persona);
    }
}