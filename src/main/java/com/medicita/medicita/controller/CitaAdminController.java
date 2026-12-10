package com.medicita.medicita.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.medicita.medicita.dto.CitaAdminResponse;
import com.medicita.medicita.service.CitaService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/citas")
@RequiredArgsConstructor
public class CitaAdminController {

    private final CitaService citaService;

    @GetMapping
    public List<CitaAdminResponse> listar() {
        return citaService.listarTodas();
    }
}