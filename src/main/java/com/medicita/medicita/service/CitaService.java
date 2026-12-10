package com.medicita.medicita.service;

import com.medicita.medicita.dto.AgendarCitaRequest;
import com.medicita.medicita.dto.CitaReprogramarRequest;
import com.medicita.medicita.dto.CitaResponse;
import com.medicita.medicita.entity.Cita;
import com.medicita.medicita.entity.EstadoCita;
import com.medicita.medicita.entity.Medico;
import com.medicita.medicita.entity.Paciente;
import com.medicita.medicita.entity.Usuario;
import com.medicita.medicita.entity.EstadoCita;
import com.medicita.medicita.exception.AccesoDenegadoException;
import com.medicita.medicita.exception.ConflictoException;
import com.medicita.medicita.exception.RecursoNoEncontradoException;
import com.medicita.medicita.exception.SolicitudInvalidaException;
import com.medicita.medicita.repository.CitaRepository;
import com.medicita.medicita.repository.MedicoRepository;
import com.medicita.medicita.repository.PacienteRepository;
import com.medicita.medicita.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.medicita.medicita.dto.CitaAdminResponse;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CitaService {

    private final CitaRepository citaRepository;
    private final MedicoRepository medicoRepository;
    private final PacienteRepository pacienteRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional
    public CitaResponse agendar(String nombreUsuario, AgendarCitaRequest request) {

        // 1) ¿Quién es? (sale del JWT, nunca del JSON)
        Usuario usuario = usuarioRepository.findByNombreUsuario(nombreUsuario)
                .orElseThrow(() -> new AccesoDenegadoException("Usuario no válido"));

        // 2) ¿Es paciente? Un admin no tiene fila en 'pacientes'
        Paciente paciente = pacienteRepository.findByPersonaId(usuario.getPersona().getId())
                .orElseThrow(() -> new AccesoDenegadoException("Solo los pacientes pueden agendar citas"));

        // 3) ¿Existe el médico?
        Medico medico = medicoRepository.findById(request.getIdMedico())
                .orElseThrow(() -> new RecursoNoEncontradoException("El médico no existe"));

        // 4) La fecha y la hora juntas deben ser futuras
        LocalDateTime momento = LocalDateTime.of(request.getFecha(), request.getHora());
        if (!momento.isAfter(LocalDateTime.now())) {
            throw new SolicitudInvalidaException("La fecha y hora de la cita deben ser futuras");
        }

        // 5) ¿El médico está libre?
        if (citaRepository.existsByMedicoIdAndFechaAndHora(
                medico.getId(), request.getFecha(), request.getHora())) {
            throw new ConflictoException("El médico ya tiene una cita a esa hora");
        }

        // 6) ¿El paciente está libre?
        if (citaRepository.existsByPacienteIdAndFechaAndHora(
                paciente.getId(), request.getFecha(), request.getHora())) {
            throw new ConflictoException("Ya tienes una cita a esa hora");
        }

        // 7) Armar y guardar
        Cita cita = new Cita();
        cita.setPaciente(paciente);
        cita.setMedico(medico);
        cita.setFecha(request.getFecha());
        cita.setHora(request.getHora());
        cita.setMotivo(request.getMotivo().trim());
        cita.setEstado(EstadoCita.PENDIENTE);
        Cita guardada = citaRepository.save(cita);

        // 8) Devolver solo lo que el cliente necesita ver
        return new CitaResponse(
                guardada.getId(),
                guardada.getFecha(),
                guardada.getHora(),
                guardada.getMotivo(),
                guardada.getEstado().name(),
                medico.getId(),
                medico.getPersona().getNombre(),
                medico.getEspecialidad().getNombre());
    }

    @Transactional
    public CitaResponse reprogramar(Long id, String nombreUsuario, boolean esAdmin,
            CitaReprogramarRequest request) {

        // 1) ¿Existe la cita?
        Cita cita = citaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("La cita no existe"));

        // 2) ¿Quién es?
        Usuario usuario = usuarioRepository.findByNombreUsuario(nombreUsuario)
                .orElseThrow(() -> new AccesoDenegadoException("Usuario no válido"));

        // 3) ¿Es el dueño o admin?
        if (!esAdmin && !cita.getPaciente().getPersona().getId()
                .equals(usuario.getPersona().getId())) {
            throw new AccesoDenegadoException("Solo puedes reprogramar tus propias citas");
        }

        // 4) Solo citas pendientes
        if (!"PENDIENTE".equals(cita.getEstado().name())) {
            throw new ConflictoException("Solo se pueden reprogramar citas pendientes");
        }

        // 5) Fecha y hora futuras
        LocalDateTime momento = LocalDateTime.of(request.getFecha(), request.getHora());
        if (!momento.isAfter(LocalDateTime.now())) {
            throw new SolicitudInvalidaException("La fecha y hora de la cita deben ser futuras");
        }

        // 6) ¿Médico libre? (ignorando esta misma cita)
        if (citaRepository.existsByMedicoIdAndFechaAndHoraAndIdNot(
                cita.getMedico().getId(), request.getFecha(), request.getHora(), id)) {
            throw new ConflictoException("El médico ya tiene una cita a esa hora");
        }

        // 7) ¿Paciente libre? (ignorando esta misma cita)
        if (citaRepository.existsByPacienteIdAndFechaAndHoraAndIdNot(
                cita.getPaciente().getId(), request.getFecha(), request.getHora(), id)) {
            throw new ConflictoException("El paciente ya tiene una cita a esa hora");
        }

        // 8) Guardar y devolver
        cita.setFecha(request.getFecha());
        cita.setHora(request.getHora());
        Cita guardada = citaRepository.save(cita);

        Medico medico = guardada.getMedico();
        return new CitaResponse(
                guardada.getId(),
                guardada.getFecha(),
                guardada.getHora(),
                guardada.getMotivo(),
                guardada.getEstado().name(),
                medico.getId(),
                medico.getPersona().getNombre(),
                medico.getEspecialidad().getNombre());
    }

    @Transactional

    public Cita cancelar(Long idCita, String nombreUsuario, boolean esAdmin) {
        Cita cita = citaRepository.findById(idCita)
                .orElseThrow(() -> new RecursoNoEncontradoException("La cita no existe"));

        // El paciente solo puede cancelar sus propias citas
        if (!esAdmin) {
            Usuario usuario = usuarioRepository.findByNombreUsuario(nombreUsuario)
                    .orElseThrow(() -> new AccesoDenegadoException("Usuario no válido"));

            Paciente paciente = pacienteRepository
                    .findByPersonaId(usuario.getPersona().getId())
                    .orElseThrow(() -> new AccesoDenegadoException("No eres un paciente"));

            if (!cita.getPaciente().getId().equals(paciente.getId())) {
                throw new AccesoDenegadoException("Solo puedes cancelar tus propias citas");
            }
        }

        // Solo se cancelan citas pendientes
        if (cita.getEstado() != EstadoCita.PENDIENTE) {
            throw new ConflictoException("Solo se pueden cancelar citas pendientes");
        }

        cita.setEstado(EstadoCita.CANCELADA);
        return citaRepository.save(cita);
    }

    @Transactional(readOnly = true)
    public List<CitaResponse> listarDePaciente(String nombreUsuario) {
        Usuario usuario = usuarioRepository.findByNombreUsuario(nombreUsuario)
                .orElseThrow(() -> new AccesoDenegadoException("Usuario no válido"));

        Paciente paciente = pacienteRepository
                .findByPersonaId(usuario.getPersona().getId())
                .orElseThrow(() -> new AccesoDenegadoException("No eres un paciente"));

        return citaRepository.findByPacienteId(paciente.getId()).stream()
                .map(cita -> new CitaResponse(
                        cita.getId(),
                        cita.getFecha(),
                        cita.getHora(),
                        cita.getMotivo(),
                        cita.getEstado().name(),
                        cita.getMedico().getId(),
                        cita.getMedico().getPersona().getNombre(),
                        cita.getMedico().getEspecialidad().getNombre()))
                .toList();
    }

        @Transactional(readOnly = true)
        public List<CitaAdminResponse> listarTodas() {
        return citaRepository.findAll().stream()
                .map(cita -> new CitaAdminResponse(
                        cita.getId(),
                        cita.getFecha(),
                        cita.getHora(),
                        cita.getMotivo(),
                        cita.getEstado().name(),
                        cita.getPaciente().getPersona().getNombre(),
                        cita.getMedico().getPersona().getNombre(),
                        cita.getMedico().getEspecialidad().getNombre()))
                .toList();
    }
}