package com.sena.fem.model;

import java.math.BigDecimal;

import java.time.LocalDate;

/**
 * PARA QUÉ SIRVE ESTA CLASE:
 * Es el Modelo (entidad) que representa a un empleado dentro del sistema FEM.
 *
 * QUÉ HACE:
 * Define todos los atributos de la tabla 'empleado' en MySQL (datos personales de RF-01,
 * cargo y salario de RF-02, y estado activo/inactivo de RF-04) junto con sus getters y setters
 * para transportar los datos entre la base de datos, Java y el JSON que recibe React.
 */
public class Empleado {

    private Integer idEmpleado;

    // RF-01: Datos personales del empleado
    private String documento;

    private String nombres;

    private String apellidos;

    private String celular;

    private String correo;

    private String direccion;

    private LocalDate fechaNacimiento;

    // RF-02: Cargo asignado y salario del empleado
    private Integer cargoId;

    private String cargoNombre;

    private BigDecimal salario;

    // RF-04: Bandera para borrado lógico (true = activo, false = inactivo)
    private Boolean activo;

    public Integer getIdEmpleado() { return idEmpleado; }

    public void setIdEmpleado(Integer idEmpleado) { this.idEmpleado = idEmpleado; }

    public String getDocumento() { return documento; }

    public void setDocumento(String documento) { this.documento = documento; }

    public String getNombres() { return nombres; }

    public void setNombres(String nombres) { this.nombres = nombres; }

    public String getApellidos() { return apellidos; }

    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public String getCelular() { return celular; }

    public void setCelular(String celular) { this.celular = celular; }

    public String getCorreo() { return correo; }

    public void setCorreo(String correo) { this.correo = correo; }

    public String getDireccion() { return direccion; }

    public void setDireccion(String direccion) { this.direccion = direccion; }

    public LocalDate getFechaNacimiento() { return fechaNacimiento; }

    public void setFechaNacimiento(LocalDate fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }

    public Integer getCargoId() { return cargoId; }

    public void setCargoId(Integer cargoId) { this.cargoId = cargoId; }

    public String getCargoNombre() { return cargoNombre; }

    public void setCargoNombre(String cargoNombre) { this.cargoNombre = cargoNombre; }

    public BigDecimal getSalario() { return salario; }

    public void setSalario(BigDecimal salario) { this.salario = salario; }

    public Boolean getActivo() { return activo; }

    public void setActivo(Boolean activo) { this.activo = activo; }
}
