package com.ordenaris.riskengine.regla.impl;

import com.ordenaris.riskengine.model.ContextoEvaluacion;
import com.ordenaris.riskengine.model.NivelRiesgo;
import com.ordenaris.riskengine.model.ResultadoRegla;
import com.ordenaris.riskengine.regla.ReglaRiesgo;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Regla de negocio: Alta Solicitud vs Ventas.
 *
 * Condicion: Si el monto solicitado es mayor a 8 veces el promedio mensual
 * de ventas de la empresa, el nivel de riesgo se clasifica como ALTO.
 *
 * Esta regla detecta solicitudes sobredimensionadas respecto a la capacidad
 * de generacion de flujo de la empresa, lo que representa un riesgo elevado
 * de impago por insuficiencia de ingresos para cubrir la deuda.
 *
 * Prioridad de evaluacion: 2.
 */
@Component
@Order(2)
public class ReglaAltaSolicitudVsVentas implements ReglaRiesgo {

    private static final String NOMBRE = "Alta Solicitud vs Ventas";

    /** Multiplicador maximo permitido del monto respecto a ventas mensuales. */
    private static final int MULTIPLICADOR_MAXIMO_VENTAS = 8;

    @Override
    public String getNombre() {
        return NOMBRE;
    }

    /**
     * Compara el monto solicitado contra 8 veces las ventas promedio mensuales.
     *
     * @param contexto datos con monto solicitado y datos contables de la empresa
     * @return resultado indicando si el monto excede el umbral permitido
     */
    @Override
    public ResultadoRegla evaluar(ContextoEvaluacion contexto) {
        BigDecimal montoSolicitado = contexto.getSolicitud().getMontoSolicitado();
        BigDecimal ventasPromedioMensual = contexto.getDatosContables().getVentasPromedioMensual();

        // Calcular el limite: 8 veces las ventas promedio mensuales
        BigDecimal limitePermitido = ventasPromedioMensual.multiply(
                BigDecimal.valueOf(MULTIPLICADOR_MAXIMO_VENTAS));

        boolean aplicada = montoSolicitado.compareTo(limitePermitido) > 0;

        String descripcion;
        String nivelSugerido;

        if (aplicada) {
            descripcion = String.format(
                    "El monto solicitado ($%.2f) supera %d veces las ventas promedio mensuales " +
                    "($%.2f). Limite permitido: $%.2f. Riesgo clasificado como ALTO.",
                    montoSolicitado, MULTIPLICADOR_MAXIMO_VENTAS,
                    ventasPromedioMensual, limitePermitido);
            nivelSugerido = NivelRiesgo.ALTO.name();
        } else {
            descripcion = String.format(
                    "El monto solicitado ($%.2f) no supera el limite de %d veces las ventas " +
                    "promedio mensuales. Limite permitido: $%.2f.",
                    montoSolicitado, MULTIPLICADOR_MAXIMO_VENTAS, limitePermitido);
            nivelSugerido = null;
        }

        return new ResultadoRegla(NOMBRE, aplicada, descripcion, nivelSugerido, false);
    }

    /**
     * Establece el nivel minimo en ALTO, tomando el maximo entre el nivel actual y ALTO.
     *
     * @param nivelActual nivel de riesgo calculado hasta este punto
     * @return nivel resultante que nunca sera menor a ALTO
     */
    @Override
    public NivelRiesgo ajustarNivel(NivelRiesgo nivelActual) {
        return nivelActual.maximoCon(NivelRiesgo.ALTO);
    }
}
