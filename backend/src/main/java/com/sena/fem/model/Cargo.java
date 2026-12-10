package com.sena.fem.model;

import java.math.BigDecimal;

public class Cargo {

    private Integer idCargo;

    private String nombre;

    private BigDecimal salario;

    public Integer getIdCargo() { return idCargo; }

    public void setIdCargo(Integer idCargo) { this.idCargo = idCargo; }

    public String getNombre() { return nombre; }

    public void setNombre(String nombre) { this.nombre = nombre; }

    public BigDecimal getSalario() { return salario; }

    public void setSalario(BigDecimal salario) { this.salario = salario; }
}
