package com.sena.fem.controller;

import com.sena.fem.model.ActualizacionEmpleado;

import com.sena.fem.model.Firma;

import com.sena.fem.service.FirmaService;

import org.springframework.http.HttpStatus;

import org.springframework.web.bind.annotation.*;

import java.util.List;

import java.util.Map;

@RestController

@RequestMapping("/api/firmas")
public class FirmaController {

    private final FirmaService service;

    public FirmaController(FirmaService service) {
        this.service = service;
    }

    @GetMapping("/actualizaciones")
    public List<ActualizacionEmpleado> listarActualizaciones() {
        return service.listarActualizaciones();
    }

    @PostMapping("/actualizaciones")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> solicitarActualizacion(@RequestBody ActualizacionEmpleado req) {
        return service.solicitarActualizacionDatos(req);
    }

    @PostMapping("/actualizaciones/{id}/firmar")
    public Map<String, Object> firmarActualizacion(@PathVariable Integer id, @RequestBody Map<String, String> body) {
        return service.firmarActualizacionDatos(id, body.get("codigoOtp"));
    }

    @GetMapping("/documento/{docTipo}/{referenciaId}")
    public List<Firma> listarFirmasDocumento(@PathVariable String docTipo, @PathVariable Integer referenciaId) {
        return service.listarFirmasDocumento(docTipo, referenciaId);
    }

    @PostMapping("/prestamos/{idPrestamo}/enviar-otp")
    public Map<String, Object> enviarOtpPrestamo(@PathVariable Integer idPrestamo, @RequestBody Map<String, String> body) {
        return service.enviarOtpPrestamo(idPrestamo, body.get("firmante"));
    }

    @PostMapping("/prestamos/{idPrestamo}/firmar")
    public Map<String, Object> firmarPrestamo(@PathVariable Integer idPrestamo, @RequestBody Map<String, String> body) {
        return service.firmarPrestamo(idPrestamo, body.get("firmante"), body.get("codigoOtp"));
    }
}
