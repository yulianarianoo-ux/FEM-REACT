package com.sena.fem.repository;

import com.sena.fem.model.Afiliacion;
import com.sena.fem.model.Aporte;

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
 * Es el Repositorio (acceso a datos) del Módulo 3.2 (Fondo, afiliaciones y aportes: RF-05..RF-07).
 *
 * QUÉ HACE:
 * Ejecuta consultas SQL con JdbcTemplate sobre las tablas 'afiliacion' y 'aporte' (listar afiliados,
 * crear afiliación, registrar aporte y sumar el valor al saldo de ahorro).
 */
@Repository
public class FondoRepository {

    private final JdbcTemplate jdbc;

    private static final RowMapper<Afiliacion> AFILIACION_MAPPER = (rs, rowNum) -> {
        Afiliacion a = new Afiliacion();
        a.setIdAfiliacion(rs.getInt("id_afiliacion"));
        a.setIdEmpleado(rs.getInt("id_empleado"));
        a.setEmpleadoNombre(rs.getString("empleado_nombre"));
        a.setEmpleadoDocumento(rs.getString("documento"));
        a.setFechaAfiliacion(rs.getDate("fecha_afiliacion").toLocalDate());
        a.setAporteMensual(rs.getBigDecimal("aporte_mensual"));
        a.setSaldoAhorro(rs.getBigDecimal("saldo_ahorro"));
        a.setActivo(rs.getBoolean("activo"));
        return a;
    };

    private static final RowMapper<Aporte> APORTE_MAPPER = (rs, rowNum) -> {
        Aporte ap = new Aporte();
        ap.setIdAporte(rs.getInt("id_aporte"));
        ap.setIdAfiliacion(rs.getInt("id_afiliacion"));
        ap.setPeriodo(rs.getString("periodo"));
        ap.setMonto(rs.getBigDecimal("monto"));
        ap.setFechaAporte(rs.getDate("fecha_aporte").toLocalDate());
        ap.setObservacion(rs.getString("observacion"));
        return ap;
    };

    public FondoRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Afiliacion> listarAfiliaciones() {
        String sql = """
                SELECT a.id_afiliacion, a.id_empleado,
                       CONCAT(e.nombres, ' ', e.apellidos) AS empleado_nombre,
                       e.documento, a.fecha_afiliacion, a.aporte_mensual, a.saldo_ahorro, a.activo
                FROM afiliacion a
                INNER JOIN empleado e ON e.id_empleado = a.id_empleado
                ORDER BY e.apellidos, e.nombres
                """;
        return jdbc.query(sql, AFILIACION_MAPPER);
    }

    public Optional<Afiliacion> buscarPorEmpleado(Integer idEmpleado) {
        String sql = """
                SELECT a.id_afiliacion, a.id_empleado,
                       CONCAT(e.nombres, ' ', e.apellidos) AS empleado_nombre,
                       e.documento, a.fecha_afiliacion, a.aporte_mensual, a.saldo_ahorro, a.activo
                FROM afiliacion a
                INNER JOIN empleado e ON e.id_empleado = a.id_empleado
                WHERE a.id_empleado = ?
                """;
        return jdbc.query(sql, AFILIACION_MAPPER, idEmpleado).stream().findFirst();
    }

    public Optional<Afiliacion> buscarPorId(Integer idAfiliacion) {
        String sql = """
                SELECT a.id_afiliacion, a.id_empleado,
                       CONCAT(e.nombres, ' ', e.apellidos) AS empleado_nombre,
                       e.documento, a.fecha_afiliacion, a.aporte_mensual, a.saldo_ahorro, a.activo
                FROM afiliacion a
                INNER JOIN empleado e ON e.id_empleado = a.id_empleado
                WHERE a.id_afiliacion = ?
                """;
        return jdbc.query(sql, AFILIACION_MAPPER, idAfiliacion).stream().findFirst();
    }

    public Integer crearAfiliacion(Afiliacion a) {
        String sql = """
                INSERT INTO afiliacion (id_empleado, fecha_afiliacion, aporte_mensual, saldo_ahorro, activo)
                VALUES (?, ?, ?, ?, TRUE)
                """;
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, a.getIdEmpleado());
            ps.setDate(2, Date.valueOf(a.getFechaAfiliacion()));
            ps.setBigDecimal(3, a.getAporteMensual());

            ps.setBigDecimal(4, a.getSaldoAhorro() != null ? a.getSaldoAhorro() : BigDecimal.ZERO);
            return ps;
        }, kh);
        return kh.getKey().intValue();
    }

    public Integer registrarAporte(Aporte ap) {
        String sql = """
                INSERT INTO aporte (id_afiliacion, periodo, monto, fecha_aporte, observacion)
                VALUES (?, ?, ?, ?, ?)
                """;
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, ap.getIdAfiliacion());
            ps.setString(2, ap.getPeriodo());
            ps.setBigDecimal(3, ap.getMonto());
            ps.setDate(4, Date.valueOf(ap.getFechaAporte()));
            ps.setString(5, ap.getObservacion());
            return ps;
        }, kh);
        return kh.getKey().intValue();
    }

    public void sumarSaldoAhorro(Integer idAfiliacion, BigDecimal monto) {
        jdbc.update("UPDATE afiliacion SET saldo_ahorro = saldo_ahorro + ? WHERE id_afiliacion = ?",
                monto, idAfiliacion);
    }

    public List<Aporte> listarAportesPorAfiliacion(Integer idAfiliacion) {
        return jdbc.query(
                "SELECT id_aporte, id_afiliacion, periodo, monto, fecha_aporte, observacion FROM aporte WHERE id_afiliacion = ? ORDER BY fecha_aporte DESC, id_aporte DESC",
                APORTE_MAPPER, idAfiliacion);
    }
}
