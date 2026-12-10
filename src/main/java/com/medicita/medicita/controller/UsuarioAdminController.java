package com.medicita.medicita.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.medicita.medicita.dto.UsuarioEditarRequest;
import com.medicita.medicita.dto.UsuarioListadoResponse;
import com.medicita.medicita.service.UsuarioAdminService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/usuarios")
@RequiredArgsConstructor
public class UsuarioAdminController {

    private final UsuarioAdminService usuarioAdminService;

    @GetMapping
    public List<UsuarioListadoResponse> listar() {
        return usuarioAdminService.listar();
    }

    @PutMapping("/{id}")
    public UsuarioListadoResponse editar(@PathVariable Long id, @RequestBody UsuarioEditarRequest request) {
        return usuarioAdminService.editar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id, Authentication auth) {
        usuarioAdminService.eliminar(id, auth.getName());
    }
}