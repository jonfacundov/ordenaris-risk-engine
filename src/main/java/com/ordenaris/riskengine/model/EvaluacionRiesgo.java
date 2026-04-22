package com.ordenaris.riskengine.model;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Resultado completo de una evaluacion de riesgo crediticio generada por el motor.
 *
 * Contiene el nivel de riesgo final determinado, la lista de resultados
 * de cada regla evaluada y el motivo determinante. Es el objeto de salida
 * principal del motor OrdenarisRiskEngine.
 *
 * Esta clase se persiste en la tabla evaluacion_riesgo junto con sus
 * resultados de regla en resultado_regla.
 */
public class EvaluacionRiesgo {

    /** Identificador autogenerado al persistir en base de datos. */
    private Long id;

    /** Referencia a la solicitud que origino esta evaluacion. */
    private Long solicitudId;

    /** Nivel de riesgo final determinado por la combinacion de todas las reglas. */
    private NivelRiesgo nivelRiesgo;

    /**
     * Lista de resultados individuales de cada regla evaluada.
     * Incluye tanto las reglas aplicadas como las no aplicadas para auditoria completa.
     */
    private List<ResultadoRegla> resultadosReglas;

    /**
     * Descripcion del motivo que determino el nivel de riesgo final.
     * Identifica las reglas determinantes o combinacion de ellas.
     */
    private String motivoFinal;

    /** Momento exacto en que se realizo la evaluacion. */
    private LocalDateTime fechaEvaluacion;

    public EvaluacionRiesgo() {
    }

    public EvaluacionRiesgo(Long solicitudId, NivelRiesgo nivelRiesgo,
                            List<ResultadoRegla> resultadosReglas, String motivoFinal) {
        this.solicitudId = solicitudId;
        this.nivelRiesgo = nivelRiesgo;
        this.resultadosReglas = resultadosReglas;
        this.motivoFinal = motivoFinal;
        this.fechaEvaluacion = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getSolicitudId() {
        return solicitudId;
    }

    public void setSolicitudId(Long solicitudId) {
        this.solicitudId = solicitudId;
    }

    public NivelRiesgo getNivelRiesgo() {
        return nivelRiesgo;
    }

    public void setNivelRiesgo(NivelRiesgo nivelRiesgo) {
        this.nivelRiesgo = nivelRiesgo;
    }

    public List<ResultadoRegla> getResultadosReglas() {
        return resultadosReglas;
    }

    public void setResultadosReglas(List<ResultadoRegla> resultadosReglas) {
        this.resultadosReglas = resultadosReglas;
    }

    public String getMotivoFinal() {
        return motivoFinal;
    }

    public void setMotivoFinal(String motivoFinal) {
        this.motivoFinal = motivoFinal;
    }

    public LocalDateTime getFechaEvaluacion() {
        return fechaEvaluacion;
    }

    public void setFechaEvaluacion(LocalDateTime fechaEvaluacion) {
        this.fechaEvaluacion = fechaEvaluacion;
    }
}
