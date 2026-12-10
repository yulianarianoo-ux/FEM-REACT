package com.sena.fem.controller;

import com.sena.fem.model.Afiliacion;

import com.sena.fem.model.Aporte;

import com.sena.fem.service.FondoService;

import org.springframework.http.HttpStatus;

import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

import java.time.LocalDate;

import java.util.List;

import java.util.Map;

/**
 * PARA QUÉ SIRVE ESTA CLASE:
 * Es el Controlador REST del Módulo 3.2 (Fondo de Ahorro: RF-05, RF-06, RF-07).
 *
 * QUÉ HACE:
 * Expone los endpoints bajo '/api/fondo' para listar afiliaciones, afiliar empleados,
 * registrar aportes mensuales y consultar el estado de cuenta de un afiliado.
 */
@RestController
@RequestMapping("/api/fondo")
public class FondoController {

    private final FondoService service;

    public FondoController(FondoService service) {
        this.service = service;
    }

    // RF-05 y RF-07: Lista todas las afiliaciones con su saldo de ahorro actual
    @GetMapping("/afiliaciones")
    public List<Afiliacion> listarAfiliaciones() {
        return service.listarAfiliaciones();
    }

    // RF-05: Recibe idEmpleado, fechaAfiliacion y aporteMensual para crear la afiliación
    @PostMapping("/afiliaciones")
    @ResponseStatus(HttpStatus.CREATED)
    public Afiliacion afiliar(@RequestBody Map<String, Object> body) {

        Integer idEmpleado = Integer.valueOf(body.get("idEmpleado").toString());

        LocalDate fecha = body.get("fechaAfiliacion") != null
                ? LocalDate.parse(body.get("fechaAfiliacion").toString())
                : LocalDate.now();

        BigDecimal aporteMensual = new BigDecimal(body.get("aporteMensual").toString());

        return service.afiliarEmpleado(idEmpleado, fecha, aporteMensual);
    }

    // RF-06: Registra un aporte mensual y actualiza el saldo de ahorro del afiliado
    @PostMapping("/aportes")
    @ResponseStatus(HttpStatus.CREATED)
    public Aporte registrarAporte(@RequestBody Map<String, Object> body) {

        Integer idAfiliacion = Integer.valueOf(body.get("idAfiliacion").toString());

        String periodo = body.get("periodo") != null ? body.get("periodo").toString() : null;

        BigDecimal monto = body.get("monto") != null && !body.get("monto").toString().isBlank()
                ? new BigDecimal(body.get("monto").toString())
                : null;

        String observacion = body.get("observacion") != null ? body.get("observacion").toString() : null;

        return service.registrarAporte(idAfiliacion, periodo, monto, observacion);
    }

    // RF-07: Devuelve el estado de cuenta completo (ahorro, aportes y préstamos) del empleado
    @GetMapping("/estado-cuenta/{idEmpleado}")
    public Map<String, Object> estadoCuenta(@PathVariable Integer idEmpleado) {
        return service.consultarEstadoCuenta(idEmpleado);
    }
}
