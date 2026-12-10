package com.medicita.medicita.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.medicita.medicita.dto.ReporteCitaResponse;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.util.List;

@Service
public class ReportePdfService {

    public byte[] generarPdfCitas(List<ReporteCitaResponse> citas) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4.rotate());
            PdfWriter.getInstance(document, out);
            document.open();

            Font tituloFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, Color.DARK_GRAY);
            Paragraph titulo = new Paragraph("Reporte de Citas - MediCita", tituloFont);
            titulo.setAlignment(Element.ALIGN_CENTER);
            titulo.setSpacingAfter(15);
            document.add(titulo);

            PdfPTable tabla = new PdfPTable(7);
            tabla.setWidthPercentage(100);
            tabla.setWidths(new float[]{1f, 2f, 1.5f, 2f, 3f, 3f, 2.5f});

            String[] encabezados = {"ID", "Fecha", "Hora", "Estado", "Paciente", "Médico", "Especialidad"};
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);

            for (String col : encabezados) {
                PdfPCell cell = new PdfPCell(new Phrase(col, headerFont));
                cell.setBackgroundColor(new Color(13, 110, 253));
                cell.setPadding(6);
                tabla.addCell(cell);
            }

            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 9);
            for (ReporteCitaResponse c : citas) {
                tabla.addCell(new Phrase(String.valueOf(c.id()), bodyFont));
                tabla.addCell(new Phrase(String.valueOf(c.fecha()), bodyFont));
                tabla.addCell(new Phrase(String.valueOf(c.hora()), bodyFont));
                tabla.addCell(new Phrase(String.valueOf(c.estado()), bodyFont));
                tabla.addCell(new Phrase(c.nombrePaciente(), bodyFont));
                tabla.addCell(new Phrase(c.nombreMedico(), bodyFont));
                tabla.addCell(new Phrase(c.especialidad(), bodyFont));
            }

            document.add(tabla);
            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error al generar el PDF del reporte", e);
        }
    }
}