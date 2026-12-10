package com.sena.fem.model;

import java.math.BigDecimal;

import java.time.LocalDate;

/**
 * PARA QUÉ SIRVE ESTA CLASE:
 * Es el Modelo (entidad) que representa la afiliación de un empleado al Fondo FEM (RF-05 y RF-07).
 *
 * QUÉ HACE:
 * Almacena la fecha de afiliación, el aporte mensual pactado, el saldo acumulado de ahorro
 * y los datos del empleado asociado para transportarlos entre MySQL, Java y React.
 */
public class Afiliacion {

    private Integer idAfiliacion; // ID único de la afiliación

    private Integer idEmpleado; // FK hacia el empleado afiliado

    private String empleadoNombre; // Nombre completo (obtenido por JOIN)

    private String empleadoDocumento; // Cédula del empleado (obtenida por JOIN)

    private LocalDate fechaAfiliacion; // RF-05: Fecha de ingreso al fondo

    private BigDecimal aporteMensual; // RF-05: Cuota mensual de ahorro pactada

    private BigDecimal saldoAhorro; // RF-06 y RF-07: Saldo total acumulado de ahorro

    private Boolean activo; // Estado de la afiliación (activa/inactiva)

    public Integer getIdAfiliacion() { return idAfiliacion; }

    public void setIdAfiliacion(Integer idAfiliacion) { this.idAfiliacion = idAfiliacion; }

    public Integer getIdEmpleado() { return idEmpleado; }

    public void setIdEmpleado(Integer idEmpleado) { this.idEmpleado = idEmpleado; }

    public String getEmpleadoNombre() { return empleadoNombre; }

    public void setEmpleadoNombre(String empleadoNombre) { this.empleadoNombre = empleadoNombre; }

    public String getEmpleadoDocumento() { return empleadoDocumento; }

    public void setEmpleadoDocumento(String empleadoDocumento) { this.empleadoDocumento = empleadoDocumento; }

    public LocalDate getFechaAfiliacion() { return fechaAfiliacion; }

    public void setFechaAfiliacion(LocalDate fechaAfiliacion) { this.fechaAfiliacion = fechaAfiliacion; }

    public BigDecimal getAporteMensual() { return aporteMensual; }

    public void setAporteMensual(BigDecimal aporteMensual) { this.aporteMensual = aporteMensual; }

    public BigDecimal getSaldoAhorro() { return saldoAhorro; }

    public void setSaldoAhorro(BigDecimal saldoAhorro) { this.saldoAhorro = saldoAhorro; }

    public Boolean getActivo() { return activo; }

    public void setActivo(Boolean activo) { this.activo = activo; }
}
