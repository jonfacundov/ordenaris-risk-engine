package com.ordenaris.riskengine.regla.impl;

import com.ordenaris.riskengine.model.ContextoEvaluacion;
import com.ordenaris.riskengine.model.NivelRiesgo;
import com.ordenaris.riskengine.model.ResultadoRegla;
import com.ordenaris.riskengine.regla.ReglaRiesgo;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Regla de negocio: Demanda Legal Abierta.
 *
 * Condicion: Si existe un juicio mercantil en curso contra la empresa,
 * el nivel de riesgo se clasifica automaticamente como ALTO.
 *
 * Un juicio mercantil activo representa un pasivo contingente no cuantificado
 * que puede derivar en embargo de bienes, afectando la capacidad de pago y
 * la viabilidad del negocio durante la duracion del proceso judicial.
 *
 * Prioridad de evaluacion: 4.
 */
@Component
@Order(4)
public class ReglaDemandaLegalAbierta implements ReglaRiesgo {

    private static final String NOMBRE = "Demanda Legal Abierta";

    @Override
    public String getNombre() {
        return NOMBRE;
    }

    /**
     * Verifica si la empresa tiene un juicio mercantil en proceso activo.
     *
     * @param contexto datos con el estado de verificacion legal de la empresa
     * @return resultado indicando si existe juicio mercantil en curso
     */
    @Override
    public ResultadoRegla evaluar(ContextoEvaluacion contexto) {
        boolean tieneJuicioMercantil = contexto.getVerificacionLegal().isTieneJuicioMercantil();

        String descripcion;
        String nivelSugerido;

        if (tieneJuicioMercantil) {
            String detalleLegal = contexto.getVerificacionLegal().getDescripcion();
            descripcion = String.format(
                    "La empresa tiene un juicio mercantil en curso. " +
                    "Detalle: %s. El nivel de riesgo se clasifica automaticamente como ALTO.",
                    detalleLegal != null ? detalleLegal : "Sin descripcion adicional.");
            nivelSugerido = NivelRiesgo.ALTO.name();
        } else {
            descripcion = "La empresa no presenta juicios mercantiles activos en sus registros legales.";
            nivelSugerido = null;
        }

        return new ResultadoRegla(NOMBRE, tieneJuicioMercantil, descripcion, nivelSugerido, false);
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
