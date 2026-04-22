package com.ordenaris.riskengine.regla.impl;

import com.ordenaris.riskengine.model.ContextoEvaluacion;
import com.ordenaris.riskengine.model.NivelRiesgo;
import com.ordenaris.riskengine.model.ResultadoRegla;
import com.ordenaris.riskengine.regla.ReglaRiesgo;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Regla de negocio: Deuda Activa Vencida.
 *
 * Condicion: Si la empresa posee una deuda vencida mayor a 90 dias,
 * la solicitud se clasifica como RECHAZADO de forma inmediata y definitiva.
 *
 * Esta es la unica regla terminal del motor: cuando se activa, detiene
 * la evaluacion de las demas reglas porque el resultado es absoluto.
 *
 * Prioridad de evaluacion: 1 (se evalua primero para fallar rapido).
 */
@Component
@Order(1)
public class ReglaDeudaActiva implements ReglaRiesgo {

    /** Nombre identificador de la regla para auditoria y presentacion. */
    private static final String NOMBRE = "Deuda Activa Vencida";

    /** Umbral de dias de mora que activa el rechazo automatico. */
    private static final int DIAS_LIMITE_DEUDA_VENCIDA = 90;

    @Override
    public String getNombre() {
        return NOMBRE;
    }

    /**
     * Verifica si la empresa tiene deuda vencida superior al umbral de 90 dias.
     * Cuando se activa, marca el resultado como terminal para detener la evaluacion.
     *
     * @param contexto datos de evaluacion con historial de pagos
     * @return resultado indicando si la deuda vencida supera los 90 dias
     */
    @Override
    public ResultadoRegla evaluar(ContextoEvaluacion contexto) {
        int diasDeudaVencida = contexto.getHistorialPagos().getDiasDeudaVencida();
        boolean aplicada = diasDeudaVencida > DIAS_LIMITE_DEUDA_VENCIDA;

        String descripcion;
        String nivelSugerido;

        if (aplicada) {
            descripcion = String.format(
                    "La empresa registra deuda vencida de %d dias, superando el limite de %d dias. " +
                    "La solicitud es rechazada de forma definitiva.",
                    diasDeudaVencida, DIAS_LIMITE_DEUDA_VENCIDA);
            nivelSugerido = NivelRiesgo.RECHAZADO.name();
        } else {
            descripcion = String.format(
                    "La empresa no presenta deuda vencida mayor a %d dias. " +
                    "Dias de mora actuales: %d.",
                    DIAS_LIMITE_DEUDA_VENCIDA, diasDeudaVencida);
            nivelSugerido = null;
        }

        // esTerminal=true solo cuando la regla se activa, ya que RECHAZADO es absoluto
        return new ResultadoRegla(NOMBRE, aplicada, descripcion, nivelSugerido, aplicada);
    }

    /**
     * Cuando esta regla aplica, el nivel siempre es RECHAZADO sin excepcion.
     *
     * @param nivelActual ignorado, el resultado es siempre RECHAZADO
     * @return NivelRiesgo.RECHAZADO de forma absoluta
     */
    @Override
    public NivelRiesgo ajustarNivel(NivelRiesgo nivelActual) {
        return NivelRiesgo.RECHAZADO;
    }
}
