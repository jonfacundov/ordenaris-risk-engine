package com.ordenaris.riskengine.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Datos contables y financieros de una empresa solicitante.
 *
 * Contiene informacion del estado financiero que el proveedor
 * DatosContablesProvider consulta desde sus fuentes de datos.
 * Incluye la fecha de constitucion para calcular la antiguedad.
 */
public class DatosContables {

    /** Identificador de la empresa a la que pertenecen estos datos. */
    private String empresaId;

    /**
     * Promedio mensual de ventas en el periodo mas reciente.
     * Utilizado en la regla Alta Solicitud vs Ventas.
     */
    private BigDecimal ventasPromedioMensual;

    /** Suma total de pasivos (deudas y obligaciones) de la empresa. */
    private BigDecimal pasivosTotales;

    /** Suma total de activos (bienes y derechos) de la empresa. */
    private BigDecimal activosTotales;

    /**
     * Fecha en que se constituyo legalmente la empresa.
     * Utilizada por la regla Empresa Nueva para calcular meses de existencia.
     */
    private LocalDate fechaConstitucion;

    /** Periodo contable al que corresponden los datos (ej: "2024-Q3"). */
    private String periodo;

    public DatosContables() {
    }

    public DatosContables(String empresaId, BigDecimal ventasPromedioMensual,
                          BigDecimal pasivosTotales, BigDecimal activosTotales,
                          LocalDate fechaConstitucion, String periodo) {
        this.empresaId = empresaId;
        this.ventasPromedioMensual = ventasPromedioMensual;
        this.pasivosTotales = pasivosTotales;
        this.activosTotales = activosTotales;
        this.fechaConstitucion = fechaConstitucion;
        this.periodo = periodo;
    }

    public String getEmpresaId() {
        return empresaId;
    }

    public void setEmpresaId(String empresaId) {
        this.empresaId = empresaId;
    }

    public BigDecimal getVentasPromedioMensual() {
        return ventasPromedioMensual;
    }

    public void setVentasPromedioMensual(BigDecimal ventasPromedioMensual) {
        this.ventasPromedioMensual = ventasPromedioMensual;
    }

    public BigDecimal getPasivosTotales() {
        return pasivosTotales;
    }

    public void setPasivosTotales(BigDecimal pasivosTotales) {
        this.pasivosTotales = pasivosTotales;
    }

    public BigDecimal getActivosTotales() {
        return activosTotales;
    }

    public void setActivosTotales(BigDecimal activosTotales) {
        this.activosTotales = activosTotales;
    }

    public LocalDate getFechaConstitucion() {
        return fechaConstitucion;
    }

    public void setFechaConstitucion(LocalDate fechaConstitucion) {
        this.fechaConstitucion = fechaConstitucion;
    }

    public String getPeriodo() {
        return periodo;
    }

    public void setPeriodo(String periodo) {
        this.periodo = periodo;
    }
}
