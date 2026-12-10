package com.sena.fem.model;

import java.math.BigDecimal;

import java.time.LocalDateTime;

public class ActualizacionEmpleado {

    private Integer idActualizacion;

    private Integer idEmpleado;

    private String empleadoDocumento;

    private String nombresNuevo;

    private String apellidosNuevo;

    private String celularNuevo;

    private String correoNuevo;

    private String direccionNueva;

    private Integer cargoIdNuevo;

    private String cargoNombreNuevo;

    private BigDecimal salarioNuevo;

    private String estado;

    private LocalDateTime creadoEl;

    private LocalDateTime aplicadoEl;

    public Integer getIdActualizacion() { return idActualizacion; }

    public void setIdActualizacion(Integer idActualizacion) { this.idActualizacion = idActualizacion; }

    public Integer getIdEmpleado() { return idEmpleado; }

    public void setIdEmpleado(Integer idEmpleado) { this.idEmpleado = idEmpleado; }

    public String getEmpleadoDocumento() { return empleadoDocumento; }

    public void setEmpleadoDocumento(String empleadoDocumento) { this.empleadoDocumento = empleadoDocumento; }

    public String getNombresNuevo() { return nombresNuevo; }

    public void setNombresNuevo(String nombresNuevo) { this.nombresNuevo = nombresNuevo; }

    public String getApellidosNuevo() { return apellidosNuevo; }

    public void setApellidosNuevo(String apellidosNuevo) { this.apellidosNuevo = apellidosNuevo; }

    public String getCelularNuevo() { return celularNuevo; }

    public void setCelularNuevo(String celularNuevo) { this.celularNuevo = celularNuevo; }

    public String getCorreoNuevo() { return correoNuevo; }

    public void setCorreoNuevo(String correoNuevo) { this.correoNuevo = correoNuevo; }

    public String getDireccionNueva() { return direccionNueva; }

    public void setDireccionNueva(String direccionNueva) { this.direccionNueva = direccionNueva; }

    public Integer getCargoIdNuevo() { return cargoIdNuevo; }

    public void setCargoIdNuevo(Integer cargoIdNuevo) { this.cargoIdNuevo = cargoIdNuevo; }

    public String getCargoNombreNuevo() { return cargoNombreNuevo; }

    public void setCargoNombreNuevo(String cargoNombreNuevo) { this.cargoNombreNuevo = cargoNombreNuevo; }

    public BigDecimal getSalarioNuevo() { return salarioNuevo; }

    public void setSalarioNuevo(BigDecimal salarioNuevo) { this.salarioNuevo = salarioNuevo; }

    public String getEstado() { return estado; }

    public void setEstado(String estado) { this.estado = estado; }

    public LocalDateTime getCreadoEl() { return creadoEl; }

    public void setCreadoEl(LocalDateTime creadoEl) { this.creadoEl = creadoEl; }

    public LocalDateTime getAplicadoEl() { return aplicadoEl; }

    public void setAplicadoEl(LocalDateTime aplicadoEl) { this.aplicadoEl = aplicadoEl; }
}
