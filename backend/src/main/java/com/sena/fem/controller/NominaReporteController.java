package com.sena.fem.controller;

import com.sena.fem.service.NominaReporteService;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController

@RequestMapping("/api")
public class NominaReporteController {

    private final NominaReporteService service;

    public NominaReporteController(NominaReporteService service) {
        this.service = service;
    }

    @PostMapping("/nomina/generar")
    public Map<String, Object> generar(@RequestBody Map<String, String> body) {
        return service.generarNominaPeriodo(body.get("periodo"));
    }

    @GetMapping("/nomina")
    public Map<String, Object> consultar(@RequestParam String periodo) {
        return service.obtenerReporteNomina(periodo, null);
    }

    @GetMapping("/reportes/prestamos")
    public List<Map<String, Object>> reportePrestamos() {
        return service.reportePrestamosPorTipoYEstado();
    }

    @GetMapping("/reportes/endeudamiento")
    public List<Map<String, Object>> reporteEndeudamiento() {
        return service.reporteEndeudamientoEmpleados();
    }
}
