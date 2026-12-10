package com.sena.fem.service;

import com.sena.fem.exception.RecursoNoEncontradoException;

import com.sena.fem.exception.ReglaNegocioException;

import com.sena.fem.model.Cargo;

import com.sena.fem.model.Empleado;

import com.sena.fem.repository.CargoRepository;

import com.sena.fem.repository.EmpleadoRepository;

import org.springframework.stereotype.Service;

import java.util.List;

/**
 * PARA QUÉ SIRVE ESTA CLASE:
 * Es la capa de Servicio (lógica de negocio) para el módulo de Empleados y Cargos (RF-01..RF-04).
 *
 * QUÉ HACE:
 * Valida que los datos obligatorios estén completos, verifica que no existan documentos ni celulares
 * duplicados, asigna el salario base del cargo si no se envía uno, y coordina las operaciones con el repositorio.
 */
@Service
public class EmpleadoService {

    private final EmpleadoRepository empleadoRepo;

    private final CargoRepository cargoRepo;

    public EmpleadoService(EmpleadoRepository empleadoRepo, CargoRepository cargoRepo) {
        this.empleadoRepo = empleadoRepo;
        this.cargoRepo = cargoRepo;
    }

    // RF-02: Obtiene el catálogo de cargos
    public List<Cargo> listarCargos() {
        return cargoRepo.listarTodos();
    }

    // RF-03: Lista y filtra empleados por documento o apellido
    public List<Empleado> listar(String filtro, boolean incluirInactivos) {
        return empleadoRepo.listar(filtro, incluirInactivos);
    }

    public Empleado obtenerPorId(Integer id) {
        return empleadoRepo.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el empleado con ID " + id));
    }

    // RF-01 y RF-02: Valida datos personales, unicidad (documento/celular) y asigna cargo/salario
    public Empleado crear(Empleado e) {

        validarDatosBasicos(e);

        if (empleadoRepo.existeDocumento(e.getDocumento().trim(), null)) {
            throw new ReglaNegocioException("Ya existe un empleado registrado con el documento " + e.getDocumento());
        }

        if (empleadoRepo.existeCelular(e.getCelular().trim(), null)) {
            throw new ReglaNegocioException("Ya existe un empleado registrado con el celular " + e.getCelular());
        }

        Cargo cargo = cargoRepo.buscarPorId(e.getCargoId())
                .orElseThrow(() -> new ReglaNegocioException("El cargo seleccionado no existe"));

        if (e.getSalario() == null || e.getSalario().doubleValue() <= 0) {
            e.setSalario(cargo.getSalario());
        }

        e.setDocumento(e.getDocumento().trim());
        e.setCelular(e.getCelular().trim());

        Integer id = empleadoRepo.insertar(e);

        return obtenerPorId(id);
    }

    // RF-04: Cambia el estado activo/inactivo (borrado lógico)
    public void cambiarEstado(Integer id, boolean activo) {

        obtenerPorId(id);

        empleadoRepo.cambiarEstadoActivo(id, activo);
    }

    public void validarDatosBasicos(Empleado e) {

        if (e.getDocumento() == null || e.getDocumento().isBlank()) {
            throw new ReglaNegocioException("El documento del empleado es obligatorio");
        }

        if (e.getNombres() == null || e.getNombres().isBlank() || e.getApellidos() == null || e.getApellidos().isBlank()) {
            throw new ReglaNegocioException("Los nombres y apellidos del empleado son obligatorios");
        }

        if (e.getCelular() == null || e.getCelular().isBlank()) {
            throw new ReglaNegocioException("El número de celular (WhatsApp) es obligatorio");
        }

        if (e.getFechaNacimiento() == null) {
            throw new ReglaNegocioException("La fecha de nacimiento es obligatoria");
        }

        if (e.getCargoId() == null) {
            throw new ReglaNegocioException("Debe asignar un cargo al empleado");
        }
    }
}
