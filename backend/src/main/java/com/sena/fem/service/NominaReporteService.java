package com.sena.fem.service;

import com.sena.fem.exception.ReglaNegocioException;

import com.sena.fem.model.Afiliacion;
import com.sena.fem.model.DescuentoNomina;
import com.sena.fem.model.Prestamo;

import com.sena.fem.repository.FondoRepository;
import com.sena.fem.repository.NominaRepository;
import com.sena.fem.repository.PrestamoRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class NominaReporteService {

    private final NominaRepository nominaRepo;
    private final FondoRepository fondoRepo;
    private final PrestamoRepository prestamoRepo;

    public NominaReporteService(NominaRepository nominaRepo, FondoRepository fondoRepo, PrestamoRepository prestamoRepo) {
        this.nominaRepo = nominaRepo;
        this.fondoRepo = fondoRepo;
        this.prestamoRepo = prestamoRepo;
    }

    @Transactional
    public Map<String, Object> generarNominaPeriodo(String periodo) {

        if (periodo == null || !periodo.matches("\\d{4}-\\d{2}")) {
            throw new ReglaNegocioException("El período debe tener formato YYYY-MM (ejemplo: 2026-12)");
        }

        if (nominaRepo.existeDescuentoPeriodo(periodo)) {
            throw new ReglaNegocioException("Los descuentos por nómina para el período " + periodo + " ya fueron generados");
        }

        LocalDateTime ahora = LocalDateTime.now();
        int totalRegistros = 0;

        List<Afiliacion> afiliaciones = fondoRepo.listarAfiliaciones();
        for (Afiliacion af : afiliaciones) {
            if (Boolean.TRUE.equals(af.getActivo())) {
                DescuentoNomina d = new DescuentoNomina();
                d.setIdEmpleado(af.getIdEmpleado());
                d.setPrestamoId(null);
                d.setPeriodo(periodo);
                d.setTipoDescuento("aporte_fondo");
                d.setValor(af.getAporteMensual());
                d.setFechaGeneracion(ahora);
                nominaRepo.insertarDescuento(d);
                totalRegistros++;
            }
        }

        List<Prestamo> prestamosAprobados = prestamoRepo.listarAprobadosParaNomina();
        for (Prestamo p : prestamosAprobados) {
            DescuentoNomina d = new DescuentoNomina();
            d.setIdEmpleado(p.getIdEmpleado());
            d.setPrestamoId(p.getIdPrestamo());
            d.setPeriodo(periodo);
            d.setTipoDescuento("cuota_prestamo");
            d.setValor(p.getCuotaMensual());
            d.setFechaGeneracion(ahora);
            nominaRepo.insertarDescuento(d);
            totalRegistros++;

            if ("aprobado".equalsIgnoreCase(p.getEstado())) {
                prestamoRepo.actualizarEstado(p.getIdPrestamo(), "en_pago");
            }
        }

        return obtenerReporteNomina(periodo, totalRegistros);
    }

    public Map<String, Object> obtenerReporteNomina(String periodo, Integer registrosGenerados) {

        List<DescuentoNomina> detalle = nominaRepo.listarPorPeriodo(periodo);
        List<Map<String, Object>> consolidado = nominaRepo.reporteConsolidadoPorPeriodo(periodo);

        BigDecimal totalRecaudado = detalle.stream()
                .map(DescuentoNomina::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return Map.of(
                "periodo", periodo,
                "registrosGenerados", registrosGenerados != null ? registrosGenerados : detalle.size(),
                "totalRecaudado", totalRecaudado,
                "consolidadoPorEmpleado", consolidado,
                "detalle", detalle
        );
    }

    public List<Map<String, Object>> reportePrestamosPorTipoYEstado() {
        return nominaRepo.reportePrestamosPorTipoYEstado();
    }

    public List<Map<String, Object>> reporteEndeudamientoEmpleados() {
        return nominaRepo.reporteEndeudamientoEmpleados();
    }
}
