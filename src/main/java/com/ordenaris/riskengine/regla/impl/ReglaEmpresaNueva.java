package com.ordenaris.riskengine.regla.impl;

import com.ordenaris.riskengine.model.ContextoEvaluacion;
import com.ordenaris.riskengine.model.NivelRiesgo;
import com.ordenaris.riskengine.model.ResultadoRegla;
import com.ordenaris.riskengine.regla.ReglaRiesgo;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Regla de negocio: Empresa Nueva.
 *
 * Condicion: Si la empresa tiene menos de 18 meses de existencia desde
 * su fecha de constitucion hasta la fecha de solicitud, el nivel de riesgo
 * no puede ser menor a MEDIO.
 *
 * Las empresas jovenes tienen menor historial crediticio, menor estabilidad
 * operativa demostrada y mayor probabilidad de cierre en los primeros anos,
 * por lo que representan un riesgo inherente que justifica un piso de MEDIO.
 *
 * Prioridad de evaluacion: 3.
 */
@Component
@Order(3)
public class ReglaEmpresaNueva implements ReglaRiesgo {

    private static final String NOMBRE = "Empresa Nueva";

    /** Numero minimo de meses de existencia para no activar esta regla. */
    private static final int MESES_MINIMOS_EXISTENCIA = 18;

    @Override
    public String getNombre() {
        return NOMBRE;
    }

    /**
     * Calcula los meses de existencia de la empresa comparando su fecha
     * de constitucion con la fecha de la solicitud de credito.
     *
     * @param contexto datos con fecha de constitucion y fecha de solicitud
     * @return resultado indicando si la empresa tiene menos de 18 meses
     */
    @Override
    public ResultadoRegla evaluar(ContextoEvaluacion contexto) {
        LocalDate fechaConstitucion = contexto.getDatosContables().getFechaConstitucion();
        LocalDate fechaSolicitud = contexto.getSolicitud().getFechaSolicitud();

        long mesesExistencia = ChronoUnit.MONTHS.between(fechaConstitucion, fechaSolicitud);
        boolean aplicada = mesesExistencia < MESES_MINIMOS_EXISTENCIA;

        String descripcion;
        String nivelSugerido;

        if (aplicada) {
            descripcion = String.format(
                    "La empresa tiene %d meses de existencia, lo cual es menor al minimo " +
                    "requerido de %d meses. El nivel de riesgo no puede ser menor a MEDIO.",
                    mesesExistencia, MESES_MINIMOS_EXISTENCIA);
            nivelSugerido = NivelRiesgo.MEDIO.name();
        } else {
            descripcion = String.format(
                    "La empresa tiene %d meses de existencia, superando el minimo " +
                    "de %d meses requerido. Esta regla no aplica.",
                    mesesExistencia, MESES_MINIMOS_EXISTENCIA);
            nivelSugerido = null;
        }

        return new ResultadoRegla(NOMBRE, aplicada, descripcion, nivelSugerido, false);
    }

    /**
     * Establece un nivel minimo de MEDIO si la empresa es nueva.
     * Si el nivel actual ya es mayor a MEDIO, lo conserva.
     *
     * @param nivelActual nivel de riesgo calculado hasta este punto
     * @return nivel resultante que nunca sera menor a MEDIO
     */
    @Override
    public NivelRiesgo ajustarNivel(NivelRiesgo nivelActual) {
        return nivelActual.maximoCon(NivelRiesgo.MEDIO);
    }
}
