package com.medicita.medicita.service;

import com.medicita.medicita.dto.CrearAdminRequest;
import com.medicita.medicita.dto.UsuarioResponse;
import com.medicita.medicita.entity.Persona;
import com.medicita.medicita.entity.Rol;
import com.medicita.medicita.entity.Usuario;
import com.medicita.medicita.exception.AccesoDenegadoException;
import com.medicita.medicita.exception.ConflictoException;
import com.medicita.medicita.exception.RecursoNoEncontradoException;
import com.medicita.medicita.exception.SolicitudInvalidaException;
import com.medicita.medicita.repository.MedicoRepository;
import com.medicita.medicita.repository.PacienteRepository;
import com.medicita.medicita.repository.PersonaRepository;
import com.medicita.medicita.repository.RolRepository;
import com.medicita.medicita.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PersonaRepository personaRepository;
    private final RolRepository rolRepository;
    private final MedicoRepository medicoRepository;
    private final PacienteRepository pacienteRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return usuarioRepository.listarTodos();
    }

    // Solo crea administradores: médicos y pacientes tienen su propio flujo
    @Transactional
    public UsuarioResponse crearAdmin(CrearAdminRequest request) {
        if (personaRepository.existsByCorreo(request.correo())) {
            throw new ConflictoException("El correo ya está registrado");
        }
        if (personaRepository.existsByNumeroDocumento(request.numeroDocumento())) {
            throw new ConflictoException("El número de documento ya está registrado");
        }
        if (usuarioRepository.existsByNombreUsuario(request.nombreUsuario())) {
            throw new ConflictoException("El nombre de usuario ya está en uso");
        }

        Rol rolAdmin = rolRepository.findByNombreRol("ADMIN")
                .orElseThrow(() -> new IllegalStateException(
                        "Error de configuración: no existe el rol ADMIN"));

        Persona persona = new Persona();
        persona.setNombre(request.nombre());
        persona.setTipoDocumento(request.tipoDocumento());
        persona.setNumeroDocumento(request.numeroDocumento());
        persona.setCorreo(request.correo());
        persona.setCelular(request.celular());
        persona = personaRepository.save(persona);

        Usuario usuario = new Usuario();
        usuario.setPersona(persona);
        usuario.setRol(rolAdmin);
        usuario.setNombreUsuario(request.nombreUsuario());
        usuario.setPassword(passwordEncoder.encode(request.password()));
        usuario = usuarioRepository.save(usuario);

        return aRespuesta(usuario);
    }

    @Transactional
    public UsuarioResponse cambiarRol(Long id, String nombreRol, String quienLoHace) {
        Usuario usuario = buscar(id);

        if (usuario.getNombreUsuario().equals(quienLoHace)) {
            throw new AccesoDenegadoException("No puedes cambiar tu propio rol");
        }

        String nombre = nombreRol.trim().toUpperCase();
        Rol rol = rolRepository.findByNombreRol(nombre)
                .orElseThrow(() -> new SolicitudInvalidaException("El rol no existe"));

        // Pasar a MEDICO o PACIENTE exige que la persona ya tenga su ficha
        Long idPersona = usuario.getPersona().getId();
        if (nombre.equals("MEDICO") && medicoRepository.findByPersonaId(idPersona).isEmpty()) {
            throw new SolicitudInvalidaException("Esta persona no tiene ficha de médico");
        }
        if (nombre.equals("PACIENTE") && pacienteRepository.findByPersonaId(idPersona).isEmpty()) {
            throw new SolicitudInvalidaException("Esta persona no tiene ficha de paciente");
        }

        usuario.setRol(rol);
        return aRespuesta(usuarioRepository.save(usuario));
    }

    @Transactional
    public UsuarioResponse cambiarActivo(Long id, boolean activo, String quienLoHace) {
        Usuario usuario = buscar(id);

        if (!activo && usuario.getNombreUsuario().equals(quienLoHace)) {
            throw new AccesoDenegadoException("No puedes desactivarte a ti mismo");
        }

        usuario.setActivo(activo);
        return aRespuesta(usuarioRepository.save(usuario));
    }

    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("El usuario no existe"));
    }

    private UsuarioResponse aRespuesta(Usuario u) {
        return new UsuarioResponse(
                u.getId(),
                u.getNombreUsuario(),
                u.getPersona().getNombre(),
                u.getPersona().getCorreo(),
                u.getRol().getNombreRol(),
                u.isActivo());
    }
}