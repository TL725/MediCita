package com.medicita.medicita.controller;

import com.medicita.medicita.dto.CitaResponse;
import com.medicita.medicita.service.CitaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/paciente/citas")
@RequiredArgsConstructor
public class CitaPacienteController {

    private final CitaService citaService;

    @GetMapping
    public ResponseEntity<List<CitaResponse>> listar(Authentication auth) {
        return ResponseEntity.ok(citaService.listarDePaciente(auth.getName()));
    }
}