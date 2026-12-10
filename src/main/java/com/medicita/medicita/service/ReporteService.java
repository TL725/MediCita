package com.medicita.medicita.service;

import com.medicita.medicita.dto.ReporteCitaResponse;
import com.medicita.medicita.dto.ReporteFiltro;
import com.medicita.medicita.entity.EstadoCita;
import com.medicita.medicita.entity.Usuario;
import com.medicita.medicita.exception.AccesoDenegadoException;
import com.medicita.medicita.exception.SolicitudInvalidaException;
import com.medicita.medicita.repository.MedicoRepository;
import com.medicita.medicita.repository.PacienteRepository;
import com.medicita.medicita.repository.ReporteCitaRepository;
import com.medicita.medicita.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReporteService {

    private final ReporteCitaRepository reporteRepository;
    private final UsuarioRepository usuarioRepository;
    private final MedicoRepository medicoRepository;
    private final PacienteRepository pacienteRepository;

    @Transactional(readOnly = true)
    public List<ReporteCitaResponse> citas(String nombreUsuario, String rol,
                                           LocalDate desde, LocalDate hasta,
                                           Long idMedico, Long idEspecialidad,
                                           EstadoCita estado) {

        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new SolicitudInvalidaException(
                    "El rango de fechas no es válido: 'desde' no puede ser posterior a 'hasta'");
        }

        Usuario usuario = usuarioRepository.findByNombreUsuario(nombreUsuario)
                .orElseThrow(() -> new AccesoDenegadoException("Usuario no válido"));
        Long idPersona = usuario.getPersona().getId();

        Long medicoFiltro = idMedico;
        Long pacienteFiltro = null;

        switch (rol) {
            case "ADMIN" -> {
                // El administrador ve todo
            }
            case "MEDICO" -> {
                // Un médico solo ve sus citas, sin importar lo que envíe
                medicoFiltro = medicoRepository.findByPersonaId(idPersona)
                        .orElseThrow(() -> new AccesoDenegadoException("No tienes perfil de médico"))
                        .getId();
            }
            case "PACIENTE" -> {
                // Un paciente solo ve sus citas
                pacienteFiltro = pacienteRepository.findByPersonaId(idPersona)
                        .orElseThrow(() -> new AccesoDenegadoException("No tienes perfil de paciente"))
                        .getId();
            }
            default -> throw new AccesoDenegadoException("Tu rol no puede consultar reportes");
        }

        return reporteRepository.buscar(new ReporteFiltro(
                desde, hasta, medicoFiltro, idEspecialidad, estado, pacienteFiltro));
    }
}