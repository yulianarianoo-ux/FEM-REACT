package com.sena.fem.model;

import java.math.BigDecimal;

import java.time.LocalDate;

/**
 * PARA QUÉ SIRVE ESTA CLASE:
 * Es el Modelo (entidad) que representa cada aporte mensual registrado en el Fondo FEM (RF-06).
 *
 * QUÉ HACE:
 * Guarda el período (YYYY-MM), el valor del aporte, la fecha en que se realizó y la observación
 * para llevar el historial de ahorro de cada afiliado.
 */
public class Aporte {

    private Integer idAporte; // ID único del aporte

    private Integer idAfiliacion; // FK hacia la afiliación del empleado

    private String periodo; // RF-06: Período del aporte (ej. 2026-12)

    private BigDecimal monto; // RF-06: Valor aportado al fondo

    private LocalDate fechaAporte; // Fecha exacta de registro

    private String observacion; // Nota o descripción del aporte

    public Integer getIdAporte() { return idAporte; }

    public void setIdAporte(Integer idAporte) { this.idAporte = idAporte; }

    public Integer getIdAfiliacion() { return idAfiliacion; }

    public void setIdAfiliacion(Integer idAfiliacion) { this.idAfiliacion = idAfiliacion; }

    public String getPeriodo() { return periodo; }

    public void setPeriodo(String periodo) { this.periodo = periodo; }

    public BigDecimal getMonto() { return monto; }

    public void setMonto(BigDecimal monto) { this.monto = monto; }

    public LocalDate getFechaAporte() { return fechaAporte; }

    public void setFechaAporte(LocalDate fechaAporte) { this.fechaAporte = fechaAporte; }

    public String getObservacion() { return observacion; }

    public void setObservacion(String observacion) { this.observacion = observacion; }
}
