package com.medicita.medicita.controller;

import com.medicita.medicita.dto.PacienteEditarRequest;
import com.medicita.medicita.dto.PacienteResponse;
import com.medicita.medicita.service.PacienteService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/pacientes")
public class PacienteController {

    private final PacienteService service;

    public PacienteController(PacienteService service) {
        this.service = service;
    }

    @GetMapping
    public java.util.List<com.medicita.medicita.dto.PacienteListadoResponse> listar() {
        return service.listar();
    }

    @PutMapping("/{id}")
    public PacienteResponse editar(@PathVariable Long id,
            @Valid @RequestBody PacienteEditarRequest request) {
        return service.editar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}