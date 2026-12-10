package com.sena.fem.model;

import java.math.BigDecimal;

import java.time.LocalDate;

/**
 * PARA QUÉ SIRVE ESTA CLASE:
 * Es el Modelo (entidad) que representa cada cuota dentro de la tabla de amortización (RF-11).
 *
 * QUÉ HACE:
 * Almacena mes a mes el número de cuota, fecha de vencimiento, valor de la cuota, interés,
 * abono a capital y saldo restante del préstamo.
 */
public class PlanPago {

    private Integer idPlan; // ID único de la fila del plan

    private Integer idPrestamo; // FK hacia el préstamo

    private Integer numeroCuota; // Número de cuota (1..plazoMeses)

    private LocalDate fechaVencimiento; // Fecha de vencimiento mensual

    private BigDecimal cuota; // Valor total de la cuota del mes

    private BigDecimal interes; // Parte de la cuota destinada a intereses

    private BigDecimal abonoCapital; // Parte destinada a reducir la deuda

    private BigDecimal saldoRestante; // Capital pendiente después de pagar la cuota

    private Boolean pagada; // Indica si la cuota ya fue pagada

    public Integer getIdPlan() { return idPlan; }

    public void setIdPlan(Integer idPlan) { this.idPlan = idPlan; }

    public Integer getIdPrestamo() { return idPrestamo; }

    public void setIdPrestamo(Integer idPrestamo) { this.idPrestamo = idPrestamo; }

    public Integer getNumeroCuota() { return numeroCuota; }

    public void setNumeroCuota(Integer numeroCuota) { this.numeroCuota = numeroCuota; }

    public LocalDate getFechaVencimiento() { return fechaVencimiento; }

    public void setFechaVencimiento(LocalDate fechaVencimiento) { this.fechaVencimiento = fechaVencimiento; }

    public BigDecimal getCuota() { return cuota; }

    public void setCuota(BigDecimal cuota) { this.cuota = cuota; }

    public BigDecimal getInteres() { return interes; }

    public void setInteres(BigDecimal interes) { this.interes = interes; }

    public BigDecimal getAbonoCapital() { return abonoCapital; }

    public void setAbonoCapital(BigDecimal abonoCapital) { this.abonoCapital = abonoCapital; }

    public BigDecimal getSaldoRestante() { return saldoRestante; }

    public void setSaldoRestante(BigDecimal saldoRestante) { this.saldoRestante = saldoRestante; }

    public Boolean getPagada() { return pagada; }

    public void setPagada(Boolean pagada) { this.pagada = pagada; }
}
