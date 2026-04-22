package com.ordenaris.riskengine.model;

/**
 * Enumeracion que define los productos financieros disponibles
 * en el catalogo de Ordenaris Capital.
 *
 * El producto seleccionado influye directamente en la evaluacion
 * de riesgo, especialmente ARRENDAMIENTO_FINANCIERO que aplica
 * un incremento automatico de nivel de riesgo.
 */
public enum ProductoFinanciero {

    /** Linea de credito para capital de trabajo operativo. */
    LINEA_OPERATIVA("Linea Operativa"),

    /** Linea de credito que se puede reutilizar conforme se paga. */
    CREDITO_REVOLVENTE("Credito Revolvente"),

    /**
     * Financiamiento de activos mediante arrendamiento.
     * Producto estricto: incrementa el nivel de riesgo en 1 punto
     * por la naturaleza de los activos comprometidos.
     */
    ARRENDAMIENTO_FINANCIERO("Arrendamiento Financiero");

    /** Etiqueta legible para presentacion en interfaz de usuario. */
    private final String etiqueta;

    ProductoFinanciero(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
