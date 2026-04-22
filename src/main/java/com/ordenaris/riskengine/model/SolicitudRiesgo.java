package com.ordenaris.riskengine.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Representa la solicitud de evaluacion de riesgo crediticio enviada al motor.
 *
 * Contiene los campos obligatorios que el cliente debe proporcionar
 * para iniciar una evaluacion. Una vez evaluada, se genera una
 * EvaluacionRiesgo asociada a esta solicitud.
 */
public class SolicitudRiesgo {

    /** Identificador interno autogenerado por la base de datos. */
    private Long id;

    /** Identificador unico de la empresa solicitante. */
    private String empresaId;

    /** Nombre de la empresa para presentacion (cargado por join). */
    private String nombreEmpresa;

    /** Monto total del credito solicitado en pesos mexicanos. */
    private BigDecimal montoSolicitado;

    /** Tipo de producto financiero solicitado. */
    private ProductoFinanciero productoFinanciero;

    /** Fecha en que se realizo la solicitud formalmente. */
    private LocalDate fechaSolicitud;

    /** Momento en que se registro la solicitud en el sistema. */
    private LocalDateTime fechaRegistro;

    public SolicitudRiesgo() {
    }

    public SolicitudRiesgo(String empresaId, BigDecimal montoSolicitado,
                           ProductoFinanciero productoFinanciero, LocalDate fechaSolicitud) {
        this.empresaId = empresaId;
        this.montoSolicitado = montoSolicitado;
        this.productoFinanciero = productoFinanciero;
        this.fechaSolicitud = fechaSolicitud;
        this.fechaRegistro = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmpresaId() {
        return empresaId;
    }

    public void setEmpresaId(String empresaId) {
        this.empresaId = empresaId;
    }

    public String getNombreEmpresa() {
        return nombreEmpresa;
    }

    public void setNombreEmpresa(String nombreEmpresa) {
        this.nombreEmpresa = nombreEmpresa;
    }

    public BigDecimal getMontoSolicitado() {
        return montoSolicitado;
    }

    public void setMontoSolicitado(BigDecimal montoSolicitado) {
        this.montoSolicitado = montoSolicitado;
    }

    public ProductoFinanciero getProductoFinanciero() {
        return productoFinanciero;
    }

    public void setProductoFinanciero(ProductoFinanciero productoFinanciero) {
        this.productoFinanciero = productoFinanciero;
    }

    public LocalDate getFechaSolicitud() {
        return fechaSolicitud;
    }

    public void setFechaSolicitud(LocalDate fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }
}
