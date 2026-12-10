package com.sena.fem.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import com.sena.fem.exception.RecursoNoEncontradoException;
import com.sena.fem.exception.ReglaNegocioException;

import com.sena.fem.model.Firma;
import com.sena.fem.model.PlanPago;
import com.sena.fem.model.Prestamo;

import com.sena.fem.repository.FirmaRepository;
import com.sena.fem.repository.PrestamoRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Service
public class PdfService {

    private final PrestamoRepository prestamoRepo;
    private final FirmaRepository firmaRepo;

    @Value("${fem.gerente.nombre:Esmeralda Riaño}")
    private String gerenteNombre;

    public PdfService(PrestamoRepository prestamoRepo, FirmaRepository firmaRepo) {
        this.prestamoRepo = prestamoRepo;
        this.firmaRepo = firmaRepo;
    }

    public byte[] generarPdfPrestamoFirmado(Integer idPrestamo) {

        Prestamo p = prestamoRepo.buscarPorId(idPrestamo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Préstamo no encontrado"));

        Firma firmaEmpleado = firmaRepo.buscarUltimaFirma("prestamo", idPrestamo, "empleado")
                .filter(f -> "firmado".equalsIgnoreCase(f.getEstado()))
                .orElseThrow(() -> new ReglaNegocioException("El documento aún no cuenta con la firma del empleado"));

        Firma firmaGerente = firmaRepo.buscarUltimaFirma("prestamo", idPrestamo, "gerente")
                .filter(f -> "firmado".equalsIgnoreCase(f.getEstado()))
                .orElseThrow(() -> new ReglaNegocioException("El documento aún no cuenta con la firma de la gerente"));

        List<PlanPago> plan = prestamoRepo.listarPlanPago(idPrestamo);

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.LETTER, 40, 40, 40, 40);
            PdfWriter.getInstance(doc, baos);
            doc.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, new Color(15, 23, 42));
            Font subFont = FontFactory.getFont(FontFactory.HELVETICA, 10, new Color(71, 85, 105));
            Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, new Color(6, 95, 70));
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 9.5f, Color.BLACK);
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9.5f, Color.BLACK);

            NumberFormat cop = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CO"));
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

            Paragraph header = new Paragraph("FONDO DE EMPLEADOS FEM — SENA CIMM ADSO", titleFont);
            header.setAlignment(Element.ALIGN_CENTER);
            doc.add(header);

            Paragraph sub = new Paragraph("PAGARÉ Y CONTRATO DE CRÉDITO CON FIRMA DIGITAL OTP WHATSAPP", subFont);
            sub.setAlignment(Element.ALIGN_CENTER);
            sub.setSpacingAfter(14);
            doc.add(sub);

            doc.add(new Paragraph("1. INFORMACIÓN DEL CRÉDITO #" + p.getIdPrestamo(), sectionFont));
            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(100);
            infoTable.setSpacingBefore(6);
            infoTable.setSpacingAfter(12);

            agregarCeldaInfo(infoTable, "Deudor (Empleado):", p.getEmpleadoNombre(), boldFont, bodyFont);
            agregarCeldaInfo(infoTable, "Documento:", p.getEmpleadoDocumento(), boldFont, bodyFont);
            agregarCeldaInfo(infoTable, "Línea de Crédito:", p.getTipoNombre(), boldFont, bodyFont);
            agregarCeldaInfo(infoTable, "Estado:", p.getEstado().toUpperCase(), boldFont, bodyFont);
            agregarCeldaInfo(infoTable, "Monto Aprobado:", cop.format(p.getMonto()), boldFont, bodyFont);
            agregarCeldaInfo(infoTable, "Plazo:", p.getPlazoMeses() + " meses", boldFont, bodyFont);
            agregarCeldaInfo(infoTable, "Tasa Mensual:", p.getTasa() + "%", boldFont, bodyFont);
            agregarCeldaInfo(infoTable, "Cuota Mensual Fija:", cop.format(p.getCuotaMensual()), boldFont, bodyFont);
            agregarCeldaInfo(infoTable, "Descuento por Nómina:", Boolean.TRUE.equals(p.getDescuentaNomina()) ? "SÍ (Libranza)" : "NO", boldFont, bodyFont);
            agregarCeldaInfo(infoTable, "Fecha Solicitud:", p.getFechaSolicitud().toString(), boldFont, bodyFont);
            doc.add(infoTable);

            doc.add(new Paragraph("2. PLAN DE PAGOS (TABLA DE AMORTIZACIÓN)", sectionFont));
            PdfPTable planTable = new PdfPTable(6);
            planTable.setWidthPercentage(100);
            planTable.setSpacingBefore(6);
            planTable.setSpacingAfter(14);
            planTable.setWidths(new float[]{1f, 2f, 2f, 2f, 2f, 2f});

            String[] headers = {"Cuota", "Vencimiento", "Valor Cuota", "Interés", "Abono Capital", "Saldo"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.5f, Color.WHITE)));
                cell.setBackgroundColor(new Color(15, 23, 42));
                cell.setPadding(5);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                planTable.addCell(cell);
            }

            Font small = FontFactory.getFont(FontFactory.HELVETICA, 8, Color.BLACK);
            for (PlanPago pp : plan) {
                planTable.addCell(celdaTabla(String.valueOf(pp.getNumeroCuota()), small, Element.ALIGN_CENTER));
                planTable.addCell(celdaTabla(pp.getFechaVencimiento().toString(), small, Element.ALIGN_CENTER));
                planTable.addCell(celdaTabla(cop.format(pp.getCuota()), small, Element.ALIGN_RIGHT));
                planTable.addCell(celdaTabla(cop.format(pp.getInteres()), small, Element.ALIGN_RIGHT));
                planTable.addCell(celdaTabla(cop.format(pp.getAbonoCapital()), small, Element.ALIGN_RIGHT));
                planTable.addCell(celdaTabla(cop.format(pp.getSaldoRestante()), small, Element.ALIGN_RIGHT));
            }
            doc.add(planTable);

            doc.add(new Paragraph("3. CONSTANCIA DE DOBLE FIRMA DIGITAL (WHATSAPP OTP)", sectionFont));
            PdfPTable firmasTable = new PdfPTable(2);
            firmasTable.setWidthPercentage(100);
            firmasTable.setSpacingBefore(6);

            firmasTable.addCell(celdaFirma(
                    "FIRMA DEL EMPLEADO",
                    p.getEmpleadoNombre(),
                    "C.C. " + p.getEmpleadoDocumento(),
                    "Código OTP: " + firmaEmpleado.getCodigoOtp(),
                    "Fecha/Hora: " + firmaEmpleado.getFirmadoEl().format(dtf),
                    boldFont, bodyFont
            ));
            firmasTable.addCell(celdaFirma(
                    "FIRMA DE LA GERENTE FEM",
                    gerenteNombre,
                    "Gerencia General FEM",
                    "Código OTP: " + firmaGerente.getCodigoOtp(),
                    "Fecha/Hora: " + firmaGerente.getFirmadoEl().format(dtf),
                    boldFont, bodyFont
            ));
            doc.add(firmasTable);

            doc.close();
            return baos.toByteArray();
        } catch (Exception ex) {
            throw new RuntimeException("Error al generar el PDF del préstamo: " + ex.getMessage(), ex);
        }
    }

    private void agregarCeldaInfo(PdfPTable table, String label, String value, Font boldFont, Font bodyFont) {
        PdfPCell c1 = new PdfPCell(new Phrase(label, boldFont));
        c1.setBorderColor(new Color(226, 232, 240));
        c1.setBackgroundColor(new Color(248, 250, 252));
        c1.setPadding(5);
        table.addCell(c1);

        PdfPCell c2 = new PdfPCell(new Phrase(value != null ? value : "", bodyFont));
        c2.setBorderColor(new Color(226, 232, 240));
        c2.setPadding(5);
        table.addCell(c2);
    }

    private PdfPCell celdaTabla(String text, Font font, int align) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(4);
        cell.setHorizontalAlignment(align);
        cell.setBorderColor(new Color(226, 232, 240));
        return cell;
    }

    private PdfPCell celdaFirma(String titulo, String nombre, String sub, String otp, String fecha, Font bold, Font body) {
        Paragraph p = new Paragraph();
        p.add(new Chunk(titulo + "\n\n", bold));
        p.add(new Chunk(nombre + "\n", bold));
        p.add(new Chunk(sub + "\n", body));
        p.add(new Chunk(otp + "\n", body));
        p.add(new Chunk(fecha, body));
        PdfPCell cell = new PdfPCell(p);
        cell.setPadding(10);
        cell.setBorderColor(new Color(16, 185, 129));
        cell.setBackgroundColor(new Color(236, 253, 245));
        return cell;
    }
}
