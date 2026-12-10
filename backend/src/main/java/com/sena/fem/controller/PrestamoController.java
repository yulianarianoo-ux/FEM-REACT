package com.sena.fem.controller;

import com.sena.fem.model.PlanPago;
import com.sena.fem.model.Prestamo;
import com.sena.fem.model.TipoPrestamo;

import com.sena.fem.service.PdfService;

import com.sena.fem.service.PrestamoService;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

import java.util.List;
import java.util.Map;

/**
 * PARA QUÉ SIRVE ESTA CLASE:
 * Es el Controlador REST del Módulo 3.3 (Préstamos: RF-08..RF-12) y exportación PDF (RF-24).
 *
 * QUÉ HACE:
 * Expone las rutas bajo '/api/prestamos' para parametrizar tipos, simular cuotas, solicitar préstamos,
 * consultar la tabla de amortización, marcar libranza y descargar el pagaré firmado en PDF.
 */
@RestController

@RequestMapping("/api/prestamos")
public class PrestamoController {

    private final PrestamoService service;

    private final PdfService pdfService;

    public PrestamoController(PrestamoService service, PdfService pdfService) {
        this.service = service;
        this.pdfService = pdfService;
    }

    // RF-08: Lista los tipos de préstamo parametrizados
    @GetMapping("/tipos")
    public List<TipoPrestamo> listarTipos() {
        return service.listarTipos();
    }

    // RF-08: Actualiza los topes y tasa de un tipo de préstamo
    @PutMapping("/tipos/{idTipo}")
    public TipoPrestamo actualizarTipo(@PathVariable Integer idTipo, @RequestBody Map<String, Object> body) {

        BigDecimal montoMax = new BigDecimal(body.get("montoMax").toString());
        Integer plazoMax = Integer.valueOf(body.get("plazoMax").toString());
        BigDecimal tasa = new BigDecimal(body.get("tasa").toString());

        return service.actualizarTipo(idTipo, montoMax, plazoMax, tasa);
    }

    @GetMapping
    public List<Prestamo> listar() {
        return service.listarTodos();
    }

    @GetMapping("/{id}")
    public Prestamo obtener(@PathVariable Integer id) {
        return service.obtenerPorId(id);
    }

    // RF-11: Devuelve el plan de pagos (amortización) del préstamo indicado
    @GetMapping("/{id}/plan-pagos")
    public List<PlanPago> planPagos(@PathVariable Integer id) {
        return service.obtenerPlanPago(id);
    }

    // RF-09: Simula en tiempo real el valor de la cuota mensual sin guardar en BD
    @PostMapping("/simular-cuota")
    public Map<String, Object> simularCuota(@RequestBody Map<String, Object> body) {

        BigDecimal monto = new BigDecimal(body.get("monto").toString());
        BigDecimal tasa = new BigDecimal(body.get("tasa").toString());
        Integer plazo = Integer.valueOf(body.get("plazoMeses").toString());

        BigDecimal cuota = service.calcularCuotaMensual(monto, tasa, plazo);

        return Map.of("cuotaMensual", cuota);
    }

    // RF-09, RF-10 y RF-11: Registra un nuevo préstamo validando topes y capacidad de endeudamiento
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Prestamo solicitar(@RequestBody Map<String, Object> body) {

        Integer idEmpleado = Integer.valueOf(body.get("idEmpleado").toString());
        Integer idTipo = Integer.valueOf(body.get("idTipo").toString());
        BigDecimal monto = new BigDecimal(body.get("monto").toString());
        Integer plazoMeses = Integer.valueOf(body.get("plazoMeses").toString());

        Boolean descuentaNomina = body.get("descuentaNomina") != null
                ? Boolean.valueOf(body.get("descuentaNomina").toString())
                : Boolean.TRUE;

        return service.solicitarPrestamo(idEmpleado, idTipo, monto, plazoMeses, descuentaNomina);
    }

    // RF-12: Marca o desmarca el préstamo para descuento por nómina (libranza)
    @PatchMapping("/{id}/libranza")
    public Map<String, Object> marcarLibranza(@PathVariable Integer id, @RequestBody Map<String, Boolean> body) {
        boolean descuenta = Boolean.TRUE.equals(body.get("descuentaNomina"));
        service.marcarLibranza(id, descuenta);
        return Map.of("idPrestamo", id, "descuentaNomina", descuenta);
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> descargarPdf(@PathVariable Integer id) {

        byte[] pdf = pdfService.generarPdfPrestamoFirmado(id);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=pagare_prestamo_" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
