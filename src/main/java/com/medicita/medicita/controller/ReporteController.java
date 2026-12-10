package com.medicita.medicita.controller;

import com.medicita.medicita.dto.ReporteCitaResponse;
import com.medicita.medicita.entity.EstadoCita;
import com.medicita.medicita.service.ReportePdfService;
import com.medicita.medicita.service.ReporteService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
public class ReporteController {

    private final ReporteService service;
    private final ReportePdfService reportePdfService;

    @GetMapping("/citas")
    public List<ReporteCitaResponse> citas(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false) Long idMedico,
            @RequestParam(required = false) Long idEspecialidad,
            @RequestParam(required = false) EstadoCita estado,
            Authentication auth) {

        String rol = auth.getAuthorities().iterator().next()
                .getAuthority().replace("ROLE_", "");

        return service.citas(auth.getName(), rol, desde, hasta,
                idMedico, idEspecialidad, estado);
    }

    @GetMapping("/citas/pdf")
    public ResponseEntity<byte[]> descargarPdf(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false) Long idMedico,
            @RequestParam(required = false) Long idEspecialidad,
            @RequestParam(required = false) EstadoCita estado,
            Authentication auth) {

        String rol = auth.getAuthorities().iterator().next()
                .getAuthority().replace("ROLE_", "");

        List<ReporteCitaResponse> citas = service.citas(
                auth.getName(), rol, desde, hasta, idMedico, idEspecialidad, estado);

        byte[] pdfBytes = reportePdfService.generarPdfCitas(citas);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=reporte-citas.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }
}