package com.sena.fem.controller;

import com.sena.fem.model.Cargo;

import com.sena.fem.model.Empleado;

import com.sena.fem.service.EmpleadoService;

import org.springframework.http.HttpStatus;

import org.springframework.web.bind.annotation.*;

import java.util.List;

import java.util.Map;

/**
 * PARA QUÉ SIRVE ESTA CLASE:
 * Es el Controlador REST que actúa como puerta de entrada HTTP entre el frontend React y el backend Java.
 *
 * QUÉ HACE:
 * Expone las rutas bajo '/api' (/api/cargos y /api/empleados), recibe las peticiones JSON del navegador
 * (GET, POST, PATCH), delega el trabajo a EmpleadoService y devuelve las respuestas en formato JSON.
 */
@RestController

@RequestMapping("/api")
public class EmpleadoController {

    private final EmpleadoService service;

    public EmpleadoController(EmpleadoService service) {
        this.service = service;
    }

    // RF-02: Lista los cargos disponibles para asignar al empleado
    @GetMapping("/cargos")
    public List<Cargo> listarCargos() {
        return service.listarCargos();
    }

    // RF-03: Lista y busca empleados por documento o apellido
    @GetMapping("/empleados")
    public List<Empleado> listar(

            @RequestParam(required = false) String q,

            @RequestParam(defaultValue = "false") boolean incluirInactivos) {
        return service.listar(q, incluirInactivos);
    }

    @GetMapping("/empleados/{id}")
    public Empleado obtener(@PathVariable Integer id) {
        return service.obtenerPorId(id);
    }

    // RF-01 y RF-02: Registra un nuevo empleado con sus datos personales, cargo y salario
    @PostMapping("/empleados")

    @ResponseStatus(HttpStatus.CREATED)
    public Empleado crear(@RequestBody Empleado empleado) {
        return service.crear(empleado);
    }

    // RF-04: Inactiva o reactiva un empleado (borrado lógico sin eliminar de la BD)
    @PatchMapping("/empleados/{id}/estado")
    public Map<String, Object> cambiarEstado(@PathVariable Integer id, @RequestBody Map<String, Boolean> body) {

        boolean activo = Boolean.TRUE.equals(body.get("activo"));

        service.cambiarEstado(id, activo);

        return Map.of("idEmpleado", id, "activo", activo,
                "mensaje", activo ? "Empleado reactivado correctamente" : "Empleado inactivado (borrado lógico)");
    }
}
