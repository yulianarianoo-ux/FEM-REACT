package com.sena.fem.repository;

import com.sena.fem.model.PlanPago;
import com.sena.fem.model.Prestamo;
import com.sena.fem.model.TipoPrestamo;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

/**
 * PARA QUÉ SIRVE ESTA CLASE:
 * Es el Repositorio (acceso a datos) del Módulo 3.3 (Préstamos, Tipos y Plan de Pagos: RF-08..RF-12).
 *
 * QUÉ HACE:
 * Ejecuta consultas SQL con JdbcTemplate sobre 'tipo_prestamo', 'prestamo' y 'plan_pago':
 * lista/actualiza líneas de crédito, inserta préstamos y sus cuotas, suma cuotas vigentes y actualiza libranza.
 */
@Repository
public class PrestamoRepository {

    private final JdbcTemplate jdbc;

    private static final RowMapper<TipoPrestamo> TIPO_MAPPER = (rs, rowNum) -> {
        TipoPrestamo t = new TipoPrestamo();
        t.setIdTipo(rs.getInt("id_tipo"));
        t.setNombre(rs.getString("nombre"));
        t.setMontoMax(rs.getBigDecimal("monto_max"));
        t.setPlazoMax(rs.getInt("plazo_max"));
        t.setTasa(rs.getBigDecimal("tasa"));
        return t;
    };

    private static final RowMapper<Prestamo> PRESTAMO_MAPPER = (rs, rowNum) -> {
        Prestamo p = new Prestamo();
        p.setIdPrestamo(rs.getInt("id_prestamo"));
        p.setIdEmpleado(rs.getInt("id_empleado"));
        p.setEmpleadoNombre(rs.getString("empleado_nombre"));
        p.setEmpleadoDocumento(rs.getString("documento"));
        p.setEmpleadoCelular(rs.getString("celular"));
        p.setIdTipo(rs.getInt("id_tipo"));
        p.setTipoNombre(rs.getString("tipo_nombre"));
        p.setMonto(rs.getBigDecimal("monto"));
        p.setPlazoMeses(rs.getInt("plazo_meses"));
        p.setTasa(rs.getBigDecimal("tasa"));
        p.setCuotaMensual(rs.getBigDecimal("cuota_mensual"));
        p.setDescuentaNomina(rs.getBoolean("descuenta_nomina"));
        p.setEstado(rs.getString("estado"));
        p.setFechaSolicitud(rs.getDate("fecha_solicitud").toLocalDate());
        return p;
    };

    private static final RowMapper<PlanPago> PLAN_MAPPER = (rs, rowNum) -> {
        PlanPago pp = new PlanPago();
        pp.setIdPlan(rs.getInt("id_plan"));
        pp.setIdPrestamo(rs.getInt("id_prestamo"));
        pp.setNumeroCuota(rs.getInt("numero_cuota"));
        pp.setFechaVencimiento(rs.getDate("fecha_vencimiento").toLocalDate());
        pp.setCuota(rs.getBigDecimal("cuota"));
        pp.setInteres(rs.getBigDecimal("interes"));
        pp.setAbonoCapital(rs.getBigDecimal("abono_capital"));
        pp.setSaldoRestante(rs.getBigDecimal("saldo_restante"));
        pp.setPagada(rs.getBoolean("pagada"));
        return pp;
    };

    private static final String BASE_PRESTAMO = """
            SELECT p.id_prestamo, p.id_empleado,
                   CONCAT(e.nombres, ' ', e.apellidos) AS empleado_nombre,
                   e.documento, e.celular,
                   p.id_tipo, tp.nombre AS tipo_nombre,
                   p.monto, p.plazo_meses, p.tasa, p.cuota_mensual,
                   p.descuenta_nomina, p.estado, p.fecha_solicitud
            FROM prestamo p
            INNER JOIN empleado e ON e.id_empleado = p.id_empleado
            INNER JOIN tipo_prestamo tp ON tp.id_tipo = p.id_tipo
            """;

    public PrestamoRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<TipoPrestamo> listarTipos() {
        return jdbc.query("SELECT id_tipo, nombre, monto_max, plazo_max, tasa FROM tipo_prestamo ORDER BY id_tipo", TIPO_MAPPER);
    }

    public Optional<TipoPrestamo> buscarTipoPorId(Integer idTipo) {
        return jdbc.query("SELECT id_tipo, nombre, monto_max, plazo_max, tasa FROM tipo_prestamo WHERE id_tipo = ?",
                TIPO_MAPPER, idTipo).stream().findFirst();
    }

    public void actualizarTipo(TipoPrestamo tp) {
        jdbc.update("UPDATE tipo_prestamo SET monto_max = ?, plazo_max = ?, tasa = ? WHERE id_tipo = ?",
                tp.getMontoMax(), tp.getPlazoMax(), tp.getTasa(), tp.getIdTipo());
    }

    public List<Prestamo> listarTodos() {
        return jdbc.query(BASE_PRESTAMO + " ORDER BY p.id_prestamo DESC", PRESTAMO_MAPPER);
    }

    public List<Prestamo> listarPorEmpleado(Integer idEmpleado) {
        return jdbc.query(BASE_PRESTAMO + " WHERE p.id_empleado = ? ORDER BY p.id_prestamo DESC", PRESTAMO_MAPPER, idEmpleado);
    }

    public List<Prestamo> listarAprobadosParaNomina() {
        return jdbc.query(BASE_PRESTAMO + " WHERE p.estado IN ('aprobado', 'en_pago') AND p.descuenta_nomina = TRUE",
                PRESTAMO_MAPPER);
    }

    public Optional<Prestamo> buscarPorId(Integer idPrestamo) {
        return jdbc.query(BASE_PRESTAMO + " WHERE p.id_prestamo = ?", PRESTAMO_MAPPER, idPrestamo).stream().findFirst();
    }

    public BigDecimal sumarCuotasVigentesEmpleado(Integer idEmpleado) {
        String sql = """
                SELECT COALESCE(SUM(cuota_mensual), 0)
                FROM prestamo
                WHERE id_empleado = ? AND estado IN ('solicitado', 'aprobado', 'en_pago')
                """;
        BigDecimal total = jdbc.queryForObject(sql, BigDecimal.class, idEmpleado);
        return total != null ? total : BigDecimal.ZERO;
    }

    public Integer insertarPrestamo(Prestamo p) {
        String sql = """
                INSERT INTO prestamo (id_empleado, id_tipo, monto, plazo_meses, tasa, cuota_mensual, descuenta_nomina, estado, fecha_solicitud)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, p.getIdEmpleado());
            ps.setInt(2, p.getIdTipo());
            ps.setBigDecimal(3, p.getMonto());
            ps.setInt(4, p.getPlazoMeses());
            ps.setBigDecimal(5, p.getTasa());
            ps.setBigDecimal(6, p.getCuotaMensual());
            ps.setBoolean(7, p.getDescuentaNomina() != null ? p.getDescuentaNomina() : true);
            ps.setString(8, p.getEstado());
            ps.setDate(9, Date.valueOf(p.getFechaSolicitud()));
            return ps;
        }, kh);
        return kh.getKey().intValue();
    }

    public void insertarPlanPagos(List<PlanPago> cuotas) {
        String sql = """
                INSERT INTO plan_pago (id_prestamo, numero_cuota, fecha_vencimiento, cuota, interes, abono_capital, saldo_restante, pagada)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        jdbc.batchUpdate(sql, cuotas, cuotas.size(), (ps, pp) -> {
            ps.setInt(1, pp.getIdPrestamo());
            ps.setInt(2, pp.getNumeroCuota());
            ps.setDate(3, Date.valueOf(pp.getFechaVencimiento()));
            ps.setBigDecimal(4, pp.getCuota());
            ps.setBigDecimal(5, pp.getInteres());
            ps.setBigDecimal(6, pp.getAbonoCapital());
            ps.setBigDecimal(7, pp.getSaldoRestante());
            ps.setBoolean(8, Boolean.TRUE.equals(pp.getPagada()));
        });
    }

    public List<PlanPago> listarPlanPago(Integer idPrestamo) {
        return jdbc.query(
                "SELECT id_plan, id_prestamo, numero_cuota, fecha_vencimiento, cuota, interes, abono_capital, saldo_restante, pagada FROM plan_pago WHERE id_prestamo = ? ORDER BY numero_cuota",
                PLAN_MAPPER, idPrestamo);
    }

    public void actualizarEstado(Integer idPrestamo, String estado) {
        jdbc.update("UPDATE prestamo SET estado = ? WHERE id_prestamo = ?", estado, idPrestamo);
    }

    public void actualizarLibranza(Integer idPrestamo, boolean descuentaNomina) {
        jdbc.update("UPDATE prestamo SET descuenta_nomina = ? WHERE id_prestamo = ?", descuentaNomina, idPrestamo);
    }
}
