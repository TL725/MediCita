package com.medicita.medicita.controller;

import com.medicita.medicita.dto.AgendarCitaRequest;
import com.medicita.medicita.dto.CitaReprogramarRequest;
import com.medicita.medicita.dto.CitaResponse;
import com.medicita.medicita.exception.AccesoDenegadoException;
import com.medicita.medicita.service.CitaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/citas")
public class CitaController {

    private final CitaService citaService;

    public CitaController(CitaService citaService) {
        this.citaService = citaService;
    }

    @PostMapping
    public ResponseEntity<CitaResponse> agendar(
            @Valid @RequestBody AgendarCitaRequest request,
            Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new AccesoDenegadoException("Debes iniciar sesión para agendar una cita");
        }
        CitaResponse respuesta = citaService.agendar(authentication.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CitaResponse> reprogramar(
            @PathVariable Long id,
            @Valid @RequestBody CitaReprogramarRequest request,
            Authentication authentication) {
        boolean esAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        CitaResponse respuesta = citaService.reprogramar(id, authentication.getName(), esAdmin, request);
        return ResponseEntity.ok(respuesta);
    }
}