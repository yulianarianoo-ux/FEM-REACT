package com.sena.fem.model;

import java.math.BigDecimal;

import java.time.LocalDateTime;

public class DescuentoNomina {

    private Integer idDescuento;

    private Integer idEmpleado;

    private String empleadoNombre;

    private String empleadoDocumento;

    private Integer prestamoId;

    private String periodo;

    private String tipoDescuento;

    private BigDecimal valor;

    private LocalDateTime fechaGeneracion;

    public Integer getIdDescuento() { return idDescuento; }

    public void setIdDescuento(Integer idDescuento) { this.idDescuento = idDescuento; }

    public Integer getIdEmpleado() { return idEmpleado; }

    public void setIdEmpleado(Integer idEmpleado) { this.idEmpleado = idEmpleado; }

    public String getEmpleadoNombre() { return empleadoNombre; }

    public void setEmpleadoNombre(String empleadoNombre) { this.empleadoNombre = empleadoNombre; }

    public String getEmpleadoDocumento() { return empleadoDocumento; }

    public void setEmpleadoDocumento(String empleadoDocumento) { this.empleadoDocumento = empleadoDocumento; }

    public Integer getPrestamoId() { return prestamoId; }

    public void setPrestamoId(Integer prestamoId) { this.prestamoId = prestamoId; }

    public String getPeriodo() { return periodo; }

    public void setPeriodo(String periodo) { this.periodo = periodo; }

    public String getTipoDescuento() { return tipoDescuento; }

    public void setTipoDescuento(String tipoDescuento) { this.tipoDescuento = tipoDescuento; }

    public BigDecimal getValor() { return valor; }

    public void setValor(BigDecimal valor) { this.valor = valor; }

    public LocalDateTime getFechaGeneracion() { return fechaGeneracion; }

    public void setFechaGeneracion(LocalDateTime fechaGeneracion) { this.fechaGeneracion = fechaGeneracion; }
}
