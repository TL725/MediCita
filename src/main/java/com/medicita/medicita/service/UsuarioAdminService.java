package com.medicita.medicita.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.medicita.medicita.dto.UsuarioEditarRequest;
import com.medicita.medicita.dto.UsuarioListadoResponse;
import com.medicita.medicita.entity.Usuario;
import com.medicita.medicita.exception.ConflictoException;
import com.medicita.medicita.exception.RecursoNoEncontradoException;
import com.medicita.medicita.exception.SolicitudInvalidaException;
import com.medicita.medicita.repository.UsuarioRepository;
import com.medicita.medicita.repository.CitaRepository;
import com.medicita.medicita.repository.PacienteRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UsuarioAdminService {

    private final PacienteRepository pacienteRepository;
    private final CitaRepository citaRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public List<UsuarioListadoResponse> listar() {
        return usuarioRepository.findAll().stream()
                .map(this::aRespuesta)
                .toList();
    }

    @Transactional
    public UsuarioListadoResponse editar(Long id, UsuarioEditarRequest request) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        String nuevo = request.getNombreUsuario() == null ? "" : request.getNombreUsuario().trim();
        if (nuevo.isEmpty()) {
            throw new SolicitudInvalidaException("El nombre de usuario es obligatorio");
        }
        if (!nuevo.equals(usuario.getNombreUsuario()) && usuarioRepository.existsByNombreUsuario(nuevo)) {
            throw new ConflictoException("Ese nombre de usuario ya existe");
        }

        usuario.setNombreUsuario(nuevo);
        return aRespuesta(usuario);
    }

    @Transactional
    public void eliminar(Long id, String nombreUsuarioActual) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        if (usuario.getNombreUsuario().equals(nombreUsuarioActual)) {
            throw new ConflictoException("No puedes eliminar tu propia cuenta");
        }

        boolean tieneCitas = pacienteRepository.findByPersonaId(usuario.getPersona().getId())
            .map(p -> !citaRepository.findByPacienteId(p.getId()).isEmpty())
            .orElse(false);
        if (tieneCitas) {
            throw new ConflictoException("No se puede eliminar: el paciente tiene citas registradas");
        }

        usuarioRepository.delete(usuario);
    }

    private UsuarioListadoResponse aRespuesta(Usuario usuario) {
        return new UsuarioListadoResponse(
                usuario.getId(),
                usuario.getNombreUsuario(),
                usuario.getPersona().getNombre(),
                usuario.getRol().getNombreRol());
    }
}