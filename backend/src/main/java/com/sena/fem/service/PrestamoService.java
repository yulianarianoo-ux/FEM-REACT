package com.sena.fem.service;

import com.sena.fem.exception.RecursoNoEncontradoException;
import com.sena.fem.exception.ReglaNegocioException;

import com.sena.fem.model.*;

import com.sena.fem.repository.EmpleadoRepository;
import com.sena.fem.repository.FondoRepository;
import com.sena.fem.repository.PrestamoRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * PARA QUÉ SIRVE ESTA CLASE:
 * Es la capa de Servicio (lógica de negocio) del Módulo 3.3 (Préstamos y Amortización: RF-08..RF-12).
 *
 * QUÉ HACE:
 * 1. RF-08: Parametriza monto máximo, plazo máximo y tasa de cada tipo de préstamo.
 * 2. RF-09: Calcula la cuota mensual fija con la fórmula de amortización francesa.
 * 3. RF-10: Valida capacidad de endeudamiento (aporte + cuotas vigentes + nueva cuota <= 50% del salario).
 * 4. RF-11: Genera y guarda el plan de pagos mes a mes.
 * 5. RF-12: Permite activar o desactivar el descuento por nómina (libranza).
 */
@Service
public class PrestamoService {

    private final PrestamoRepository prestamoRepo;
    private final EmpleadoRepository empleadoRepo;
    private final FondoRepository fondoRepo;

    public PrestamoService(PrestamoRepository prestamoRepo, EmpleadoRepository empleadoRepo, FondoRepository fondoRepo) {
        this.prestamoRepo = prestamoRepo;
        this.empleadoRepo = empleadoRepo;
        this.fondoRepo = fondoRepo;
    }

    // RF-08: Lista las 4 líneas de crédito parametrizadas
    public List<TipoPrestamo> listarTipos() {
        return prestamoRepo.listarTipos();
    }

    // RF-08: Actualiza monto máximo, plazo máximo y tasa de interés de un tipo de préstamo
    public TipoPrestamo actualizarTipo(Integer idTipo, BigDecimal montoMax, Integer plazoMax, BigDecimal tasa) {
        TipoPrestamo tp = prestamoRepo.buscarTipoPorId(idTipo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Tipo de préstamo no encontrado"));

        if (montoMax == null || montoMax.doubleValue() <= 0 || plazoMax == null || plazoMax <= 0 || tasa == null || tasa.doubleValue() <= 0) {
            throw new ReglaNegocioException("Monto máximo, plazo máximo y tasa deben ser valores positivos");
        }
        tp.setMontoMax(montoMax);
        tp.setPlazoMax(plazoMax);
        tp.setTasa(tasa);
        prestamoRepo.actualizarTipo(tp);
        return tp;
    }

    public List<Prestamo> listarTodos() {
        return prestamoRepo.listarTodos();
    }

    public Prestamo obtenerPorId(Integer id) {
        return prestamoRepo.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Préstamo no encontrado con ID " + id));
    }

    // RF-11: Consulta la tabla de amortización (plan de pagos) de un préstamo
    public List<PlanPago> obtenerPlanPago(Integer idPrestamo) {
        obtenerPorId(idPrestamo);
        return prestamoRepo.listarPlanPago(idPrestamo);
    }

    // RF-09: Calcula la cuota mensual fija usando la fórmula del Sistema Francés
    public BigDecimal calcularCuotaMensual(BigDecimal monto, BigDecimal tasaMensualPorcentaje, int plazoMeses) {
        double p = monto.doubleValue();
        double i = tasaMensualPorcentaje.doubleValue() / 100.0;
        double cuota = p * i / (1.0 - Math.pow(1.0 + i, -plazoMeses));

        return BigDecimal.valueOf(cuota).setScale(2, RoundingMode.HALF_UP);
    }

    // RF-09, RF-10 y RF-11: Valida afiliado, topes y capacidad de endeudamiento (50%), crea préstamo y genera plan
    @Transactional
    public Prestamo solicitarPrestamo(Integer idEmpleado, Integer idTipo, BigDecimal monto, Integer plazoMeses, Boolean descuentaNomina) {

        Empleado emp = empleadoRepo.buscarPorId(idEmpleado)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empleado no encontrado"));

        if (!Boolean.TRUE.equals(emp.getActivo())) {
            throw new ReglaNegocioException("El empleado está inactivo y no puede solicitar préstamos");
        }
        Afiliacion afiliacion = fondoRepo.buscarPorEmpleado(idEmpleado)
                .filter(a -> Boolean.TRUE.equals(a.getActivo()))
                .orElseThrow(() -> new ReglaNegocioException("El empleado no está afiliado al fondo FEM o su afiliación está inactiva"));

        TipoPrestamo tipo = prestamoRepo.buscarTipoPorId(idTipo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Tipo de préstamo no encontrado"));

        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ReglaNegocioException("El monto del préstamo debe ser mayor a cero");
        }
        if (plazoMeses == null || plazoMeses <= 0) {
            throw new ReglaNegocioException("El plazo en meses debe ser mayor a cero");
        }

        if (monto.compareTo(tipo.getMontoMax()) > 0) {
            throw new ReglaNegocioException("El monto solicitado ($" + monto + ") supera el máximo permitido para "
                    + tipo.getNombre() + " ($" + tipo.getMontoMax() + ")");
        }
        if (plazoMeses > tipo.getPlazoMax()) {
            throw new ReglaNegocioException("El plazo solicitado (" + plazoMeses + " meses) supera el máximo permitido para "
                    + tipo.getNombre() + " (" + tipo.getPlazoMax() + " meses)");
        }

        BigDecimal cuota = calcularCuotaMensual(monto, tipo.getTasa(), plazoMeses);

        BigDecimal cuotasActuales = prestamoRepo.sumarCuotasVigentesEmpleado(idEmpleado);
        BigDecimal totalComprometido = afiliacion.getAporteMensual().add(cuotasActuales).add(cuota);
        BigDecimal limite50 = emp.getSalario().multiply(BigDecimal.valueOf(0.50)).setScale(2, RoundingMode.HALF_UP);

        if (totalComprometido.compareTo(limite50) > 0) {
            throw new ReglaNegocioException(String.format(
                    "Capacidad de endeudamiento superada. Aporte ($%s) + cuotas vigentes ($%s) + nueva cuota ($%s) = $%s, supera el 50%% del salario ($%s).",
                    afiliacion.getAporteMensual(), cuotasActuales, cuota, totalComprometido, limite50));
        }

        Prestamo nuevo = new Prestamo();
        nuevo.setIdEmpleado(idEmpleado);
        nuevo.setIdTipo(idTipo);
        nuevo.setMonto(monto.setScale(2, RoundingMode.HALF_UP));
        nuevo.setPlazoMeses(plazoMeses);
        nuevo.setTasa(tipo.getTasa());
        nuevo.setCuotaMensual(cuota);
        nuevo.setDescuentaNomina(descuentaNomina != null ? descuentaNomina : true);
        nuevo.setEstado("solicitado");
        nuevo.setFechaSolicitud(LocalDate.now());

        Integer idPrestamo = prestamoRepo.insertarPrestamo(nuevo);

        List<PlanPago> plan = generarPlanPagos(idPrestamo, monto, tipo.getTasa(), plazoMeses, cuota, nuevo.getFechaSolicitud());
        prestamoRepo.insertarPlanPagos(plan);

        return obtenerPorId(idPrestamo);
    }

    // RF-12: Activa o desactiva la marca de descuento por nómina (libranza)
    public void marcarLibranza(Integer idPrestamo, boolean descuentaNomina) {
        obtenerPorId(idPrestamo);
        prestamoRepo.actualizarLibranza(idPrestamo, descuentaNomina);
    }

    private List<PlanPago> generarPlanPagos(Integer idPrestamo, BigDecimal monto, BigDecimal tasaPct,
                                            int plazoMeses, BigDecimal cuotaFija, LocalDate fechaBase) {
        List<PlanPago> cuotas = new ArrayList<>();
        BigDecimal saldo = monto.setScale(2, RoundingMode.HALF_UP);

        BigDecimal i = tasaPct.divide(BigDecimal.valueOf(100), 8, RoundingMode.HALF_UP);

        for (int mes = 1; mes <= plazoMeses; mes++) {

            BigDecimal interes = saldo.multiply(i).setScale(2, RoundingMode.HALF_UP);
            BigDecimal abono = cuotaFija.subtract(interes).setScale(2, RoundingMode.HALF_UP);
            BigDecimal cuotaMes = cuotaFija;

            if (mes == plazoMeses || abono.compareTo(saldo) > 0) {
                abono = saldo;
                cuotaMes = abono.add(interes).setScale(2, RoundingMode.HALF_UP);
            }
            saldo = saldo.subtract(abono).setScale(2, RoundingMode.HALF_UP);
            if (saldo.compareTo(BigDecimal.ZERO) < 0) {
                saldo = BigDecimal.ZERO;
            }

            PlanPago pp = new PlanPago();
            pp.setIdPrestamo(idPrestamo);
            pp.setNumeroCuota(mes);
            pp.setFechaVencimiento(fechaBase.plusMonths(mes));
            pp.setCuota(cuotaMes);
            pp.setInteres(interes);
            pp.setAbonoCapital(abono);
            pp.setSaldoRestante(saldo);
            pp.setPagada(false);
            cuotas.add(pp);
        }
        return cuotas;
    }
}
