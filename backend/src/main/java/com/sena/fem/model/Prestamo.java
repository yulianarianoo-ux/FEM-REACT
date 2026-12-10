package com.sena.fem.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * PARA QUÉ SIRVE ESTA CLASE:
 * Es el Modelo (entidad) que representa un crédito solicitado por un afiliado (RF-09..RF-12).
 *
 * QUÉ HACE:
 * Almacena el monto, plazo, tasa, cuota mensual calculada, si descuenta por nómina (libranza),
 * el estado (solicitado, aprobado, en_pago, pagado) y los datos del empleado y tipo de préstamo.
 */
public class Prestamo {
    private Integer idPrestamo; // ID único del préstamo
    private Integer idEmpleado; // FK hacia el empleado solicitante
    private String empleadoNombre; // Nombre completo (obtenido por JOIN)
    private String empleadoDocumento; // Cédula del empleado (por JOIN)
    private String empleadoCelular; // Celular WhatsApp para firma OTP (por JOIN)
    private Integer idTipo; // FK hacia tipo_prestamo
    private String tipoNombre; // Nombre de la línea de crédito (por JOIN)
    private BigDecimal monto; // RF-09: Capital solicitado
    private Integer plazoMeses; // RF-09: Número de cuotas mensuales
    private BigDecimal tasa; // Tasa mensual aplicada (%)
    private BigDecimal cuotaMensual; // RF-09: Cuota fija calculada (Sistema Francés)
    private Boolean descuentaNomina; // RF-12: true = marcado para descuento por libranza
    private String estado; // solicitado | aprobado | en_pago | pagado
    private LocalDate fechaSolicitud; // Fecha de creación de la solicitud

    public Integer getIdPrestamo() { return idPrestamo; }
    public void setIdPrestamo(Integer idPrestamo) { this.idPrestamo = idPrestamo; }
    public Integer getIdEmpleado() { return idEmpleado; }
    public void setIdEmpleado(Integer idEmpleado) { this.idEmpleado = idEmpleado; }
    public String getEmpleadoNombre() { return empleadoNombre; }
    public void setEmpleadoNombre(String empleadoNombre) { this.empleadoNombre = empleadoNombre; }
    public String getEmpleadoDocumento() { return empleadoDocumento; }
    public void setEmpleadoDocumento(String empleadoDocumento) { this.empleadoDocumento = empleadoDocumento; }
    public String getEmpleadoCelular() { return empleadoCelular; }
    public void setEmpleadoCelular(String empleadoCelular) { this.empleadoCelular = empleadoCelular; }
    public Integer getIdTipo() { return idTipo; }
    public void setIdTipo(Integer idTipo) { this.idTipo = idTipo; }
    public String getTipoNombre() { return tipoNombre; }
    public void setTipoNombre(String tipoNombre) { this.tipoNombre = tipoNombre; }
    public BigDecimal getMonto() { return monto; }
    public void setMonto(BigDecimal monto) { this.monto = monto; }
    public Integer getPlazoMeses() { return plazoMeses; }
    public void setPlazoMeses(Integer plazoMeses) { this.plazoMeses = plazoMeses; }
    public BigDecimal getTasa() { return tasa; }
    public void setTasa(BigDecimal tasa) { this.tasa = tasa; }
    public BigDecimal getCuotaMensual() { return cuotaMensual; }
    public void setCuotaMensual(BigDecimal cuotaMensual) { this.cuotaMensual = cuotaMensual; }
    public Boolean getDescuentaNomina() { return descuentaNomina; }
    public void setDescuentaNomina(Boolean descuentaNomina) { this.descuentaNomina = descuentaNomina; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public LocalDate getFechaSolicitud() { return fechaSolicitud; }
    public void setFechaSolicitud(LocalDate fechaSolicitud) { this.fechaSolicitud = fechaSolicitud; }
}
