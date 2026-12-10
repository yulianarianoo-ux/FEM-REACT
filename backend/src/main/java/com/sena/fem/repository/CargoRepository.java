package com.sena.fem.repository;

import com.sena.fem.model.Cargo;

import org.springframework.jdbc.core.JdbcTemplate;

import org.springframework.jdbc.core.RowMapper;

import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class CargoRepository {

    private final JdbcTemplate jdbc;

    private static final RowMapper<Cargo> MAPPER = (rs, rowNum) -> {
        Cargo c = new Cargo();

        c.setIdCargo(rs.getInt("id_cargo"));

        c.setNombre(rs.getString("nombre"));

        c.setSalario(rs.getBigDecimal("salario"));
        return c;
    };

    public CargoRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Cargo> listarTodos() {
        return jdbc.query("SELECT id_cargo, nombre, salario FROM cargo ORDER BY nombre", MAPPER);
    }

    public Optional<Cargo> buscarPorId(Integer idCargo) {
        List<Cargo> lista = jdbc.query(
                "SELECT id_cargo, nombre, salario FROM cargo WHERE id_cargo = ?",
                MAPPER, idCargo);

        return lista.stream().findFirst();
    }
}
