package com.medicita.medicita.controller;

import com.medicita.medicita.dto.CambiarActivoRequest;
import com.medicita.medicita.dto.CambiarRolRequest;
import com.medicita.medicita.dto.CrearAdminRequest;
import com.medicita.medicita.dto.UsuarioResponse;
import com.medicita.medicita.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/usuarios")
@RequiredArgsConstructor
public class UsuarioAdminController {

    private final UsuarioService service;

    @GetMapping
    public List<UsuarioResponse> listar() {
        return service.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse crearAdmin(@Valid @RequestBody CrearAdminRequest request) {
        return service.crearAdmin(request);
    }

    @PutMapping("/{id}/rol")
    public UsuarioResponse cambiarRol(@PathVariable Long id,
                                      @Valid @RequestBody CambiarRolRequest request,
                                      Authentication auth) {
        return service.cambiarRol(id, request.rol(), auth.getName());
    }

    @PutMapping("/{id}/activo")
    public UsuarioResponse cambiarActivo(@PathVariable Long id,
                                         @Valid @RequestBody CambiarActivoRequest request,
                                         Authentication auth) {
        return service.cambiarActivo(id, request.activo(), auth.getName());
    }
}