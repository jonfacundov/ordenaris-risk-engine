package com.ordenaris.riskengine.model;

import java.time.LocalDate;

/**
 * Representa una empresa registrada en el sistema de Ordenaris Capital.
 *
 * Contiene la informacion basica de identificacion y constitucion
 * que se usa para calcular la antiguedad en la regla de empresa nueva.
 */
public class Empresa {

    /** Identificador unico de la empresa (clave primaria). */
    private String empresaId;

    /** Razon social o nombre comercial registrado. */
    private String nombre;

    /**
     * Fecha en que se constituyo legalmente la empresa.
     * Utilizada para calcular los meses de existencia en la evaluacion.
     */
    private LocalDate fechaConstitucion;

    /** Sector economico al que pertenece la empresa. */
    private String sector;

    public Empresa() {
    }

    public Empresa(String empresaId, String nombre, LocalDate fechaConstitucion, String sector) {
        this.empresaId = empresaId;
        this.nombre = nombre;
        this.fechaConstitucion = fechaConstitucion;
        this.sector = sector;
    }

    public String getEmpresaId() {
        return empresaId;
    }

    public void setEmpresaId(String empresaId) {
        this.empresaId = empresaId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public LocalDate getFechaConstitucion() {
        return fechaConstitucion;
    }

    public void setFechaConstitucion(LocalDate fechaConstitucion) {
        this.fechaConstitucion = fechaConstitucion;
    }

    public String getSector() {
        return sector;
    }

    public void setSector(String sector) {
        this.sector = sector;
    }
}
