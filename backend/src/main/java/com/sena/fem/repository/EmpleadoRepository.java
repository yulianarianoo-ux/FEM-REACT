package com.sena.fem.repository;

import com.sena.fem.model.Empleado;

import org.springframework.jdbc.core.JdbcTemplate;

import org.springframework.jdbc.core.RowMapper;

import org.springframework.jdbc.support.GeneratedKeyHolder;

import org.springframework.jdbc.support.KeyHolder;

import org.springframework.stereotype.Repository;

import java.sql.Date;

import java.sql.PreparedStatement;

import java.sql.Statement;

import java.util.List;

import java.util.Optional;

/**
 * PARA QUÉ SIRVE ESTA CLASE:
 * Es el Repositorio (capa de acceso a datos) encargado de comunicarse directamente con MySQL.
 *
 * QUÉ HACE:
 * Ejecuta las sentencias SQL (SELECT, INSERT, UPDATE) sobre la tabla 'empleado' usando JdbcTemplate
 * y convierte cada fila de la base de datos en un objeto Java Empleado mediante MAPPER (RowMapper).
 */
@Repository
public class EmpleadoRepository {

    private final JdbcTemplate jdbc;

    private static final RowMapper<Empleado> MAPPER = (rs, rowNum) -> {

        Empleado e = new Empleado();

        e.setIdEmpleado(rs.getInt("id_empleado"));

        e.setDocumento(rs.getString("documento"));

        e.setNombres(rs.getString("nombres"));

        e.setApellidos(rs.getString("apellidos"));

        e.setCelular(rs.getString("celular"));

        e.setCorreo(rs.getString("correo"));

        e.setDireccion(rs.getString("direccion"));

        Date fn = rs.getDate("fecha_nacimiento");

        e.setFechaNacimiento(fn != null ? fn.toLocalDate() : null);

        e.setCargoId(rs.getInt("cargo_id"));

        e.setCargoNombre(rs.getString("cargo_nombre"));

        e.setSalario(rs.getBigDecimal("salario"));

        e.setActivo(rs.getBoolean("activo"));

        return e;
    };

    private static final String BASE_SELECT = """
            SELECT e.id_empleado, e.documento, e.nombres, e.apellidos, e.celular,
                   e.correo, e.direccion, e.fecha_nacimiento, e.cargo_id,
                   c.nombre AS cargo_nombre, e.salario, e.activo
            FROM empleado e
            INNER JOIN cargo c ON c.id_cargo = e.cargo_id
            """;

    public EmpleadoRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // RF-03: Consulta empleados con JOIN a 'cargo' y filtro opcional por documento/apellido
    public List<Empleado> listar(String filtro, boolean incluirInactivos) {

        StringBuilder sql = new StringBuilder(BASE_SELECT + " WHERE 1=1 ");

        if (!incluirInactivos) {
            sql.append(" AND e.activo = TRUE ");
        }

        if (filtro != null && !filtro.isBlank()) {

            sql.append(" AND (e.documento LIKE ? OR e.apellidos LIKE ? OR e.nombres LIKE ?) ");

            String pattern = "%" + filtro.trim() + "%";

            sql.append(" ORDER BY e.apellidos, e.nombres");

            return jdbc.query(sql.toString(), MAPPER, pattern, pattern, pattern);
        }

        sql.append(" ORDER BY e.apellidos, e.nombres");

        return jdbc.query(sql.toString(), MAPPER);
    }

    public Optional<Empleado> buscarPorId(Integer id) {

        List<Empleado> lista = jdbc.query(BASE_SELECT + " WHERE e.id_empleado = ?", MAPPER, id);

        return lista.stream().findFirst();
    }

    public boolean existeDocumento(String documento, Integer excluirId) {

        String sql = excluirId == null
                ? "SELECT COUNT(*) FROM empleado WHERE documento = ?"
                : "SELECT COUNT(*) FROM empleado WHERE documento = ? AND id_empleado <> ?";

        Integer count = excluirId == null
                ? jdbc.queryForObject(sql, Integer.class, documento)
                : jdbc.queryForObject(sql, Integer.class, documento, excluirId);

        return count != null && count > 0;
    }

    public boolean existeCelular(String celular, Integer excluirId) {

        String sql = excluirId == null
                ? "SELECT COUNT(*) FROM empleado WHERE celular = ?"
                : "SELECT COUNT(*) FROM empleado WHERE celular = ? AND id_empleado <> ?";

        Integer count = excluirId == null
                ? jdbc.queryForObject(sql, Integer.class, celular)
                : jdbc.queryForObject(sql, Integer.class, celular, excluirId);

        return count != null && count > 0;
    }

    public Integer insertar(Empleado e) {

        String sql = """
                INSERT INTO empleado (documento, nombres, apellidos, celular, correo, direccion, fecha_nacimiento, cargo_id, salario, activo)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, TRUE)
                """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbc.update(con -> {

            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            ps.setString(1, e.getDocumento());
            ps.setString(2, e.getNombres());
            ps.setString(3, e.getApellidos());
            ps.setString(4, e.getCelular());
            ps.setString(5, e.getCorreo());
            ps.setString(6, e.getDireccion());

            ps.setDate(7, Date.valueOf(e.getFechaNacimiento()));
            ps.setInt(8, e.getCargoId());
            ps.setBigDecimal(9, e.getSalario());

            return ps;
        }, keyHolder);

        return keyHolder.getKey().intValue();
    }

    public void actualizar(Empleado e) {

        String sql = """
                UPDATE empleado
                SET nombres = ?, apellidos = ?, celular = ?, correo = ?, direccion = ?, cargo_id = ?, salario = ?
                WHERE id_empleado = ?
                """;

        jdbc.update(sql, e.getNombres(), e.getApellidos(), e.getCelular(),
                e.getCorreo(), e.getDireccion(), e.getCargoId(), e.getSalario(), e.getIdEmpleado());
    }

    public void cambiarEstadoActivo(Integer idEmpleado, boolean activo) {

        jdbc.update("UPDATE empleado SET activo = ? WHERE id_empleado = ?", activo, idEmpleado);
    }
}
