package com.medicita.medicita.controller;

import com.medicita.medicita.entity.EstadoCita;
import com.medicita.medicita.repository.EspecialidadRepository;
import com.medicita.medicita.repository.MedicoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/reportes")
@RequiredArgsConstructor
public class ReporteVistaController {

    private final MedicoRepository medicoRepository;
    private final EspecialidadRepository especialidadRepository;

    @GetMapping
    public String vistaReportes(Model model) {
        model.addAttribute("medicos", medicoRepository.findAll());
        model.addAttribute("especialidades", especialidadRepository.findAll());
        model.addAttribute("estados", EstadoCita.values());
        return "reportes";
    }
}