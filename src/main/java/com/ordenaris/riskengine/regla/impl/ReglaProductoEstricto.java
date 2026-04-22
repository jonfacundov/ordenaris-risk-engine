package com.ordenaris.riskengine.regla.impl;

import com.ordenaris.riskengine.model.ContextoEvaluacion;
import com.ordenaris.riskengine.model.NivelRiesgo;
import com.ordenaris.riskengine.model.ProductoFinanciero;
import com.ordenaris.riskengine.model.ResultadoRegla;
import com.ordenaris.riskengine.regla.ReglaRiesgo;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Regla de negocio: Producto Estricto.
 *
 * Condicion: Si el producto financiero solicitado es ARRENDAMIENTO_FINANCIERO,
 * el nivel de riesgo se incrementa en 1 punto.
 *
 * El arrendamiento financiero involucra activos fisicos de alto valor, contratos
 * de largo plazo y obligaciones legales adicionales, lo que aumenta la complejidad
 * operativa y el riesgo de recuperacion en caso de incumplimiento.
 *
 * Se evalua al final (prioridad 6) para aplicar sobre el nivel ya ajustado.
 */
@Component
@Order(6)
public class ReglaProductoEstricto implements ReglaRiesgo {

    private static final String NOMBRE = "Producto Estricto";

    @Override
    public String getNombre() {
        return NOMBRE;
    }

    /**
     * Verifica si el producto solicitado es ARRENDAMIENTO_FINANCIERO.
     *
     * @param contexto datos con el tipo de producto financiero solicitado
     * @return resultado indicando si aplica el incremento por tipo de producto
     */
    @Override
    public ResultadoRegla evaluar(ContextoEvaluacion contexto) {
        ProductoFinanciero producto = contexto.getSolicitud().getProductoFinanciero();
        boolean esArrendamiento = ProductoFinanciero.ARRENDAMIENTO_FINANCIERO.equals(producto);

        String descripcion;
        String nivelSugerido;

        if (esArrendamiento) {
            descripcion = "El producto solicitado es Arrendamiento Financiero, " +
                    "el cual requiere evaluacion estricta por la naturaleza de los activos " +
                    "involucrados. El nivel de riesgo se incrementa en 1 punto.";
            nivelSugerido = "INCREMENTO_UN_NIVEL";
        } else {
            descripcion = String.format(
                    "El producto solicitado es '%s', el cual no requiere incremento " +
                    "adicional de riesgo por tipo de producto.",
                    producto.getEtiqueta());
            nivelSugerido = null;
        }

        return new ResultadoRegla(NOMBRE, esArrendamiento, descripcion, nivelSugerido, false);
    }

    /**
     * Incrementa el nivel de riesgo en 1 punto.
     * RECHAZADO es el limite superior y no puede superarse.
     *
     * @param nivelActual nivel de riesgo calculado hasta este punto
     * @return nivel de riesgo inmediato superior
     */
    @Override
    public NivelRiesgo ajustarNivel(NivelRiesgo nivelActual) {
        return nivelActual.subirNivel();
    }
}
