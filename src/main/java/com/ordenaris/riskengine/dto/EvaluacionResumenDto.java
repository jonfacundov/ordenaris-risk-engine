package com.ordenaris.riskengine.dto;

import com.ordenaris.riskengine.model.NivelRiesgo;
import com.ordenaris.riskengine.model.ProductoFinanciero;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO de vista que combina en un solo objeto los datos de evaluacion y solicitud.
 */
public class EvaluacionResumenDto {

    private Long evaluacionId;
    private Long solicitudId;
    private String empresaId;
    private String nombreEmpresa;
    private BigDecimal montoSolicitado;
    private ProductoFinanciero productoFinanciero;
    private LocalDate fechaSolicitud;
    private NivelRiesgo nivelRiesgo;
    private String motivoFinal;

    public Long getEvaluacionId() { return evaluacionId; }
    public void setEvaluacionId(Long evaluacionId) { this.evaluacionId = evaluacionId; }

    public Long getSolicitudId() { return solicitudId; }
    public void setSolicitudId(Long solicitudId) { this.solicitudId = solicitudId; }

    public String getEmpresaId() { return empresaId; }
    public void setEmpresaId(String empresaId) { this.empresaId = empresaId; }

    public String getNombreEmpresa() { return nombreEmpresa; }
    public void setNombreEmpresa(String nombreEmpresa) { this.nombreEmpresa = nombreEmpresa; }

    public BigDecimal getMontoSolicitado() { return montoSolicitado; }
    public void setMontoSolicitado(BigDecimal montoSolicitado) { this.montoSolicitado = montoSolicitado; }

    public ProductoFinanciero getProductoFinanciero() { return productoFinanciero; }
    public void setProductoFinanciero(ProductoFinanciero productoFinanciero) { this.productoFinanciero = productoFinanciero; }

    public LocalDate getFechaSolicitud() { return fechaSolicitud; }
    public void setFechaSolicitud(LocalDate fechaSolicitud) { this.fechaSolicitud = fechaSolicitud; }

    public NivelRiesgo getNivelRiesgo() { return nivelRiesgo; }
    public void setNivelRiesgo(NivelRiesgo nivelRiesgo) { this.nivelRiesgo = nivelRiesgo; }

    public String getMotivoFinal() { return motivoFinal; }
    public void setMotivoFinal(String motivoFinal) { this.motivoFinal = motivoFinal; }
}
