package com.sena.fem.repository;

import com.sena.fem.model.ActualizacionEmpleado;
import com.sena.fem.model.Firma;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class FirmaRepository {

    private final JdbcTemplate jdbc;

    private static final RowMapper<ActualizacionEmpleado> ACT_MAPPER = (rs, rowNum) -> {
        ActualizacionEmpleado a = new ActualizacionEmpleado();
        a.setIdActualizacion(rs.getInt("id_actualizacion"));
        a.setIdEmpleado(rs.getInt("id_empleado"));
        a.setEmpleadoDocumento(rs.getString("documento"));
        a.setNombresNuevo(rs.getString("nombres_nuevo"));
        a.setApellidosNuevo(rs.getString("apellidos_nuevo"));
        a.setCelularNuevo(rs.getString("celular_nuevo"));
        a.setCorreoNuevo(rs.getString("correo_nuevo"));
        a.setDireccionNueva(rs.getString("direccion_nueva"));
        a.setCargoIdNuevo(rs.getInt("cargo_id_nuevo"));
        a.setCargoNombreNuevo(rs.getString("cargo_nombre"));
        a.setSalarioNuevo(rs.getBigDecimal("salario_nuevo"));
        a.setEstado(rs.getString("estado"));
        a.setCreadoEl(rs.getTimestamp("creado_el").toLocalDateTime());

        Timestamp ap = rs.getTimestamp("aplicado_el");
        a.setAplicadoEl(ap != null ? ap.toLocalDateTime() : null);
        return a;
    };

    private static final RowMapper<Firma> FIRMA_MAPPER = (rs, rowNum) -> {
        Firma f = new Firma();
        f.setIdFirma(rs.getInt("id_firma"));
        f.setDocTipo(rs.getString("doc_tipo"));
        f.setReferenciaId(rs.getInt("referencia_id"));
        f.setFirmante(rs.getString("firmante"));
        f.setCodigoOtp(rs.getString("codigo_otp"));
        f.setIntentosFallidos(rs.getInt("intentos_fallidos"));
        f.setEnviadoEl(rs.getTimestamp("enviado_el").toLocalDateTime());

        Timestamp fir = rs.getTimestamp("firmado_el");
        f.setFirmadoEl(fir != null ? fir.toLocalDateTime() : null);
        f.setEstado(rs.getString("estado"));
        return f;
    };

    public FirmaRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Integer crearActualizacion(ActualizacionEmpleado a) {
        String sql = """
                INSERT INTO actualizacion_empleado
                (id_empleado, nombres_nuevo, apellidos_nuevo, celular_nuevo, correo_nuevo, direccion_nueva, cargo_id_nuevo, salario_nuevo, estado, creado_el)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'pendiente', ?)
                """;
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, a.getIdEmpleado());
            ps.setString(2, a.getNombresNuevo());
            ps.setString(3, a.getApellidosNuevo());
            ps.setString(4, a.getCelularNuevo());
            ps.setString(5, a.getCorreoNuevo());
            ps.setString(6, a.getDireccionNueva());
            ps.setInt(7, a.getCargoIdNuevo());
            ps.setBigDecimal(8, a.getSalarioNuevo());
            ps.setTimestamp(9, Timestamp.valueOf(LocalDateTime.now()));
            return ps;
        }, kh);
        return kh.getKey().intValue();
    }

    public List<ActualizacionEmpleado> listarActualizaciones() {
        String sql = """
                SELECT a.*, e.documento, c.nombre AS cargo_nombre
                FROM actualizacion_empleado a
                INNER JOIN empleado e ON e.id_empleado = a.id_empleado
                INNER JOIN cargo c ON c.id_cargo = a.cargo_id_nuevo
                ORDER BY a.id_actualizacion DESC
                """;
        return jdbc.query(sql, ACT_MAPPER);
    }

    public Optional<ActualizacionEmpleado> buscarActualizacionPorId(Integer id) {
        String sql = """
                SELECT a.*, e.documento, c.nombre AS cargo_nombre
                FROM actualizacion_empleado a
                INNER JOIN empleado e ON e.id_empleado = a.id_empleado
                INNER JOIN cargo c ON c.id_cargo = a.cargo_id_nuevo
                WHERE a.id_actualizacion = ?
                """;
        return jdbc.query(sql, ACT_MAPPER, id).stream().findFirst();
    }

    public void marcarActualizacionAplicada(Integer idActualizacion) {
        jdbc.update("UPDATE actualizacion_empleado SET estado = 'aplicado', aplicado_el = ? WHERE id_actualizacion = ?",
                Timestamp.valueOf(LocalDateTime.now()), idActualizacion);
    }

    public Integer crearFirma(Firma f) {
        String sql = """
                INSERT INTO firma (doc_tipo, referencia_id, firmante, codigo_otp, intentos_fallidos, enviado_el, estado)
                VALUES (?, ?, ?, ?, 0, ?, 'pendiente')
                """;
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, f.getDocTipo());
            ps.setInt(2, f.getReferenciaId());
            ps.setString(3, f.getFirmante());
            ps.setString(4, f.getCodigoOtp());
            ps.setTimestamp(5, Timestamp.valueOf(f.getEnviadoEl()));
            return ps;
        }, kh);
        return kh.getKey().intValue();
    }

    public Optional<Firma> buscarUltimaFirma(String docTipo, Integer referenciaId, String firmante) {
        String sql = """
                SELECT * FROM firma
                WHERE doc_tipo = ? AND referencia_id = ? AND firmante = ?
                ORDER BY id_firma DESC LIMIT 1
                """;
        return jdbc.query(sql, FIRMA_MAPPER, docTipo, referenciaId, firmante).stream().findFirst();
    }

    public List<Firma> listarFirmasDocumento(String docTipo, Integer referenciaId) {
        String sql = """
                SELECT * FROM firma
                WHERE doc_tipo = ? AND referencia_id = ?
                ORDER BY id_firma ASC
                """;
        return jdbc.query(sql, FIRMA_MAPPER, docTipo, referenciaId);
    }

    public void incrementarIntentos(Integer idFirma) {
        jdbc.update("UPDATE firma SET intentos_fallidos = intentos_fallidos + 1 WHERE id_firma = ?", idFirma);
    }

    public void marcarEstado(Integer idFirma, String estado, LocalDateTime firmadoEl) {
        jdbc.update("UPDATE firma SET estado = ?, firmado_el = ? WHERE id_firma = ?",
                estado, firmadoEl != null ? Timestamp.valueOf(firmadoEl) : null, idFirma);
    }
}
