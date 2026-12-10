package com.sena.fem.service;

import com.sena.fem.exception.RecursoNoEncontradoException;
import com.sena.fem.exception.ReglaNegocioException;

import com.sena.fem.model.Afiliacion;
import com.sena.fem.model.Aporte;
import com.sena.fem.model.Empleado;
import com.sena.fem.model.Prestamo;

import com.sena.fem.repository.EmpleadoRepository;
import com.sena.fem.repository.FondoRepository;
import com.sena.fem.repository.PrestamoRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * PARA QUÉ SIRVE ESTA CLASE:
 * Es la capa de Servicio (lógica de negocio) del Módulo 3.2 (Afiliación y Ahorro: RF-05, RF-06, RF-07).
 *
 * QUÉ HACE:
 * Valida que el empleado exista y esté activo, evita afiliaciones duplicadas, controla que el aporte
 * no supere el 50% del salario, registra aportes sumando al saldo y arma el estado de cuenta completo.
 */
@Service
public class FondoService {

    private final FondoRepository fondoRepo;
    private final EmpleadoRepository empleadoRepo;
    private final PrestamoRepository prestamoRepo;

    public FondoService(FondoRepository fondoRepo, EmpleadoRepository empleadoRepo, PrestamoRepository prestamoRepo) {
        this.fondoRepo = fondoRepo;
        this.empleadoRepo = empleadoRepo;
        this.prestamoRepo = prestamoRepo;
    }

    public List<Afiliacion> listarAfiliaciones() {
        return fondoRepo.listarAfiliaciones();
    }

    // RF-05: Afilia a un empleado al fondo validando estado activo, unicidad y tope del 50% del salario
    public Afiliacion afiliarEmpleado(Integer idEmpleado, LocalDate fechaAfiliacion, BigDecimal aporteMensual) {

        Empleado emp = empleadoRepo.buscarPorId(idEmpleado)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empleado no encontrado"));

        if (!Boolean.TRUE.equals(emp.getActivo())) {
            throw new ReglaNegocioException("No se puede afiliar un empleado inactivo");
        }

        if (fondoRepo.buscarPorEmpleado(idEmpleado).isPresent()) {
            throw new ReglaNegocioException("El empleado ya se encuentra afiliado al fondo FEM");
        }

        if (aporteMensual == null || aporteMensual.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ReglaNegocioException("El aporte mensual debe ser mayor a cero");
        }

        if (aporteMensual.compareTo(emp.getSalario().multiply(BigDecimal.valueOf(0.5))) > 0) {
            throw new ReglaNegocioException("El aporte mensual no puede superar el 50% del salario del empleado");
        }

        Afiliacion af = new Afiliacion();
        af.setIdEmpleado(idEmpleado);
        af.setFechaAfiliacion(fechaAfiliacion != null ? fechaAfiliacion : LocalDate.now());
        af.setAporteMensual(aporteMensual);
        af.setSaldoAhorro(BigDecimal.ZERO);
        Integer id = fondoRepo.crearAfiliacion(af);

        return fondoRepo.buscarPorId(id).orElseThrow();
    }

    // RF-06: Registra un aporte mensual en 'aporte' y suma el valor al saldo_ahorro (transaccional)
    @Transactional
    public Aporte registrarAporte(Integer idAfiliacion, String periodo, BigDecimal monto, String observacion) {

        Afiliacion af = fondoRepo.buscarPorId(idAfiliacion)
                .orElseThrow(() -> new RecursoNoEncontradoException("Afiliación no encontrada"));
        if (!Boolean.TRUE.equals(af.getActivo())) {
            throw new ReglaNegocioException("La afiliación no está activa");
        }

        BigDecimal valor = (monto != null && monto.compareTo(BigDecimal.ZERO) > 0) ? monto : af.getAporteMensual();
        Aporte ap = new Aporte();
        ap.setIdAfiliacion(idAfiliacion);

        ap.setPeriodo(periodo != null && !periodo.isBlank() ? periodo : LocalDate.now().toString().substring(0, 7));
        ap.setMonto(valor);
        ap.setFechaAporte(LocalDate.now());
        ap.setObservacion(observacion != null ? observacion : "Aporte mensual al fondo FEM");

        Integer id = fondoRepo.registrarAporte(ap);
        fondoRepo.sumarSaldoAhorro(idAfiliacion, valor);
        ap.setIdAporte(id);
        return ap;
    }

    // RF-07: Arma el estado de cuenta devolviendo empleado, afiliación, últimos aportes y préstamos vigentes
    public Map<String, Object> consultarEstadoCuenta(Integer idEmpleado) {

        Empleado emp = empleadoRepo.buscarPorId(idEmpleado)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empleado no encontrado"));
        Afiliacion af = fondoRepo.buscarPorEmpleado(idEmpleado)
                .orElseThrow(() -> new ReglaNegocioException("El empleado no está afiliado al fondo FEM"));

        List<Aporte> aportes = fondoRepo.listarAportesPorAfiliacion(af.getIdAfiliacion());
        List<Prestamo> prestamos = prestamoRepo.listarPorEmpleado(idEmpleado);

        return Map.of(
                "empleado", emp,
                "afiliacion", af,
                "aportes", aportes,
                "prestamos", prestamos
        );
    }
}
