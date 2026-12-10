package com.sena.fem.model;

import java.math.BigDecimal;

/**
 * PARA QUÉ SIRVE ESTA CLASE:
 * Es el Modelo (entidad) que representa una línea o tipo de préstamo parametrizable (RF-08).
 *
 * QUÉ HACE:
 * Guarda el nombre de la línea (Vehículo, Libre destinación, Educativo, Libranza), su monto máximo,
 * su plazo máximo en meses y su tasa de interés mensual.
 */
public class TipoPrestamo {

    private Integer idTipo; // ID único del tipo de préstamo

    private String nombre; // Nombre de la línea de crédito

    private BigDecimal montoMax; // Tope máximo permitido a prestar

    private Integer plazoMax; // Plazo máximo en meses

    private BigDecimal tasa; // Tasa de interés mensual (%)

    public Integer getIdTipo() { return idTipo; }

    public void setIdTipo(Integer idTipo) { this.idTipo = idTipo; }

    public String getNombre() { return nombre; }

    public void setNombre(String nombre) { this.nombre = nombre; }

    public BigDecimal getMontoMax() { return montoMax; }

    public void setMontoMax(BigDecimal montoMax) { this.montoMax = montoMax; }

    public Integer getPlazoMax() { return plazoMax; }

    public void setPlazoMax(Integer plazoMax) { this.plazoMax = plazoMax; }

    public BigDecimal getTasa() { return tasa; }

    public void setTasa(BigDecimal tasa) { this.tasa = tasa; }
}
