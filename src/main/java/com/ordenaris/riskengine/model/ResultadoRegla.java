package com.ordenaris.riskengine.model;

/**
 * Resultado de la evaluacion de una regla de riesgo especifica.
 *
 * Cada instancia registra si la regla fue activada (aplicada),
 * la descripcion del resultado, el nivel de riesgo sugerido y si
 * la evaluacion debe detenerse por ser un resultado terminal.
 *
 * La lista de ResultadoRegla forma parte del resultado final
 * de EvaluacionRiesgo y se persiste en base de datos para auditoria.
 */
public class ResultadoRegla {

    /** Identificador autogenerado al persistir en base de datos. */
    private Long id;

    /** Identificador de la evaluacion padre a la que pertenece este resultado. */
    private Long evaluacionId;

    /** Nombre unico y descriptivo de la regla evaluada. */
    private String nombreRegla;

    /**
     * Indica si la condicion de la regla se cumplio en esta evaluacion.
     * Cuando es falso, la regla no genera ningun impacto en el nivel de riesgo.
     */
    private boolean aplicada;

    /**
     * Descripcion legible del resultado de la evaluacion.
     * Explica por que la regla fue o no aplicada y con que valores.
     */
    private String descripcion;

    /**
     * Nivel de riesgo que esta regla sugiere aplicar.
     * Puede ser nulo si la regla no fue aplicada o si solo ajusta relativamente.
     */
    private String nivelSugerido;

    /**
     * Indica si este resultado debe detener la evaluacion de reglas subsecuentes.
     * Solo la regla Deuda Activa produce un resultado terminal cuando es aplicada.
     */
    private boolean esTerminal;

    public ResultadoRegla() {
    }

    public ResultadoRegla(String nombreRegla, boolean aplicada, String descripcion,
                          String nivelSugerido, boolean esTerminal) {
        this.nombreRegla = nombreRegla;
        this.aplicada = aplicada;
        this.descripcion = descripcion;
        this.nivelSugerido = nivelSugerido;
        this.esTerminal = esTerminal;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getEvaluacionId() {
        return evaluacionId;
    }

    public void setEvaluacionId(Long evaluacionId) {
        this.evaluacionId = evaluacionId;
    }

    public String getNombreRegla() {
        return nombreRegla;
    }

    public void setNombreRegla(String nombreRegla) {
        this.nombreRegla = nombreRegla;
    }

    public boolean isAplicada() {
        return aplicada;
    }

    public void setAplicada(boolean aplicada) {
        this.aplicada = aplicada;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getNivelSugerido() {
        return nivelSugerido;
    }

    public void setNivelSugerido(String nivelSugerido) {
        this.nivelSugerido = nivelSugerido;
    }

    public boolean isEsTerminal() {
        return esTerminal;
    }

    public void setEsTerminal(boolean esTerminal) {
        this.esTerminal = esTerminal;
    }
}
