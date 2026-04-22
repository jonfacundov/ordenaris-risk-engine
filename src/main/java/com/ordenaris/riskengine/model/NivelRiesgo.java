package com.ordenaris.riskengine.model;

/**
 * Enumeracion que define los niveles de riesgo crediticio posibles
 * para una evaluacion en el motor OrdenarisRiskEngine.
 *
 * Los niveles estan ordenados de menor a mayor riesgo mediante
 * el campo "orden", lo que permite realizar comparaciones numericas.
 *
 * Orden ascendente: BAJO (1) -> MEDIO (2) -> ALTO (3) -> RECHAZADO (4)
 */
public enum NivelRiesgo {

    /** Riesgo bajo. La empresa presenta condiciones favorables. */
    BAJO(1, "Riesgo Bajo", "text-green-700 bg-green-100"),

    /** Riesgo medio. Existen factores de atencion pero no son criticos. */
    MEDIO(2, "Riesgo Medio", "text-yellow-700 bg-yellow-100"),

    /** Riesgo alto. Factores de riesgo significativos identificados. */
    ALTO(3, "Riesgo Alto", "text-orange-700 bg-orange-100"),

    /** Solicitud rechazada. Deuda vencida mayor a 90 dias o equivalente. */
    RECHAZADO(4, "Rechazado", "text-red-700 bg-red-100");

    /** Valor numerico para comparacion ordinal entre niveles. */
    private final int orden;

    /** Etiqueta legible para presentacion en interfaz. */
    private final String etiqueta;

    /** Clases CSS de Tailwind para colorear el indicador visual. */
    private final String clasesCss;

    NivelRiesgo(int orden, String etiqueta, String clasesCss) {
        this.orden = orden;
        this.etiqueta = etiqueta;
        this.clasesCss = clasesCss;
    }

    public int getOrden() {
        return orden;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public String getClasesCss() {
        return clasesCss;
    }

    /**
     * Obtiene un NivelRiesgo a partir de su valor ordinal numerico.
     *
     * @param orden valor numerico del nivel (1-4)
     * @return nivel de riesgo correspondiente, o BAJO si no se encuentra
     */
    public static NivelRiesgo desdeOrden(int orden) {
        for (NivelRiesgo nivel : values()) {
            if (nivel.orden == orden) {
                return nivel;
            }
        }
        return BAJO;
    }

    /**
     * Sube el nivel de riesgo en un punto. RECHAZADO es el limite superior.
     *
     * @return nivel de riesgo inmediato superior
     */
    public NivelRiesgo subirNivel() {
        int nuevoOrden = Math.min(this.orden + 1, RECHAZADO.orden);
        return desdeOrden(nuevoOrden);
    }

    /**
     * Baja el nivel de riesgo en un punto. BAJO es el limite inferior.
     * No puede bajar un nivel RECHAZADO (deuda vencida es absoluta).
     *
     * @return nivel de riesgo inmediato inferior, o el mismo si ya es BAJO o RECHAZADO
     */
    public NivelRiesgo bajarNivel() {
        if (this == RECHAZADO) {
            return RECHAZADO;
        }
        int nuevoOrden = Math.max(this.orden - 1, BAJO.orden);
        return desdeOrden(nuevoOrden);
    }

    /**
     * Devuelve el nivel mas alto entre este y otro nivel.
     *
     * @param otro nivel a comparar
     * @return el nivel con mayor orden
     */
    public NivelRiesgo maximoCon(NivelRiesgo otro) {
        return this.orden >= otro.orden ? this : otro;
    }

    /**
     * Indica si este nivel es menor que el nivel especificado.
     *
     * @param otro nivel a comparar
     * @return verdadero si este nivel tiene menor orden
     */
    public boolean esMenorQue(NivelRiesgo otro) {
        return this.orden < otro.orden;
    }
}
