package com.sena.fem.repository;

import com.sena.fem.model.DescuentoNomina;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

@Repository
public class NominaRepository {

    private final JdbcTemplate jdbc;

    private static final RowMapper<DescuentoNomina> MAPPER = (rs, rowNum) -> {
        DescuentoNomina d = new DescuentoNomina();
        d.setIdDescuento(rs.getInt("id_descuento"));
        d.setIdEmpleado(rs.getInt("id_empleado"));
        d.setEmpleadoNombre(rs.getString("empleado_nombre"));
        d.setEmpleadoDocumento(rs.getString("documento"));

        int pId = rs.getInt("prestamo_id");
        d.setPrestamoId(rs.wasNull() ? null : pId);
        d.setPeriodo(rs.getString("periodo"));
        d.setTipoDescuento(rs.getString("tipo_descuento"));
        d.setValor(rs.getBigDecimal("valor"));
        d.setFechaGeneracion(rs.getTimestamp("fecha_generacion").toLocalDateTime());
        return d;
    };

    public NominaRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public boolean existeDescuentoPeriodo(String periodo) {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM descuento_nomina WHERE periodo = ?", Integer.class, periodo);
        return count != null && count > 0;
    }

    public void insertarDescuento(DescuentoNomina d) {
        String sql = """
                INSERT INTO descuento_nomina (id_empleado, prestamo_id, periodo, tipo_descuento, valor, fecha_generacion)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        jdbc.update(sql,
                d.getIdEmpleado(),
                d.getPrestamoId(),
                d.getPeriodo(),
                d.getTipoDescuento(),
                d.getValor(),
                Timestamp.valueOf(d.getFechaGeneracion()));
    }

    public List<DescuentoNomina> listarPorPeriodo(String periodo) {
        String sql = """
                SELECT d.id_descuento, d.id_empleado,
                       CONCAT(e.nombres, ' ', e.apellidos) AS empleado_nombre,
                       e.documento, d.prestamo_id, d.periodo, d.tipo_descuento, d.valor, d.fecha_generacion
                FROM descuento_nomina d
                INNER JOIN empleado e ON e.id_empleado = d.id_empleado
                WHERE d.periodo = ?
                ORDER BY e.apellidos, e.nombres, d.tipo_descuento
                """;
        return jdbc.query(sql, MAPPER, periodo);
    }

    public List<Map<String, Object>> reporteConsolidadoPorPeriodo(String periodo) {
        String sql = """
                SELECT
                    d.periodo,
                    e.id_empleado,
                    e.documento,
                    CONCAT(e.nombres, ' ', e.apellidos) AS empleado,
                    SUM(CASE WHEN d.tipo_descuento = 'aporte_fondo' THEN d.valor ELSE 0 END) AS total_aporte,
                    SUM(CASE WHEN d.tipo_descuento = 'cuota_prestamo' THEN d.valor ELSE 0 END) AS total_cuotas,
                    SUM(d.valor) AS total_descuento
                FROM descuento_nomina d
                INNER JOIN empleado e ON e.id_empleado = d.id_empleado
                WHERE d.periodo = ?
                GROUP BY d.periodo, e.id_empleado, e.documento, e.nombres, e.apellidos
                ORDER BY e.apellidos, e.nombres
                """;
        return jdbc.queryForList(sql, periodo);
    }

    public List<Map<String, Object>> reportePrestamosPorTipoYEstado() {
        String sql = """
                SELECT
                    tp.nombre AS tipo_prestamo,
                    p.estado,
                    COUNT(p.id_prestamo) AS cantidad,
                    COALESCE(SUM(p.monto), 0) AS monto_total,
                    COALESCE(SUM(p.cuota_mensual), 0) AS cuotas_mensuales
                FROM tipo_prestamo tp
                LEFT JOIN prestamo p ON p.id_tipo = tp.id_tipo
                GROUP BY tp.id_tipo, tp.nombre, p.estado
                ORDER BY tp.id_tipo, p.estado
                """;
        return jdbc.queryForList(sql);
    }

    public List<Map<String, Object>> reporteEndeudamientoEmpleados() {
        String sql = """
                SELECT
                    e.id_empleado,
                    e.documento,
                    CONCAT(e.nombres, ' ', e.apellidos) AS empleado,
                    e.salario,
                    COALESCE(a.aporte_mensual, 0) AS aporte_mensual,
                    COALESCE(SUM(CASE WHEN p.estado IN ('aprobado', 'en_pago') THEN p.cuota_mensual ELSE 0 END), 0) AS total_cuotas,
                    ROUND(
                        (COALESCE(a.aporte_mensual, 0) + COALESCE(SUM(CASE WHEN p.estado IN ('aprobado', 'en_pago') THEN p.cuota_mensual ELSE 0 END), 0))
                        / e.salario * 100, 2
                    ) AS porcentaje_salario
                FROM empleado e
                LEFT JOIN afiliacion a ON a.id_empleado = e.id_empleado AND a.activo = TRUE
                LEFT JOIN prestamo p ON p.id_empleado = e.id_empleado
                WHERE e.activo = TRUE
                GROUP BY e.id_empleado, e.documento, e.nombres, e.apellidos, e.salario, a.aporte_mensual
                ORDER BY porcentaje_salario DESC
                """;
        return jdbc.queryForList(sql);
    }
}
