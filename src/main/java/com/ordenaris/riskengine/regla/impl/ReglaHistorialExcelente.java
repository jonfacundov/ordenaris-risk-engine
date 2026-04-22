package com.ordenaris.riskengine.regla.impl;

import com.ordenaris.riskengine.model.ContextoEvaluacion;
import com.ordenaris.riskengine.model.NivelRiesgo;
import com.ordenaris.riskengine.model.RegistroPago;
import com.ordenaris.riskengine.model.ResultadoRegla;
import com.ordenaris.riskengine.regla.ReglaRiesgo;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Regla de negocio: Historial Excelente de Pagos.
 *
 * Condicion: Si los ultimos 12 pagos de la empresa fueron realizados
 * en tiempo y sin refinanciamiento, el nivel de riesgo se reduce en 1 nivel.
 *
 * Esta es la unica regla de bonificacion del motor. Reconoce el comportamiento
 * responsable de pago y reduce el riesgo percibido. No puede reducir el nivel
 * RECHAZADO ya que este es absoluto por deuda vencida.
 *
 * Prioridad de evaluacion: 5 (se aplica antes del ajuste por producto).
 */
@Component
@Order(5)
public class ReglaHistorialExcelente implements ReglaRiesgo {

    private static final String NOMBRE = "Historial Excelente de Pagos";

    /** Numero de pagos consecutivos que deben ser perfectos para activar la regla. */
    private static final int MESES_HISTORIAL_REQUERIDO = 12;

    @Override
    public String getNombre() {
        return NOMBRE;
    }

    /**
     * Analiza los ultimos 12 registros de pago para verificar que todos
     * fueron realizados en tiempo y sin ningun refinanciamiento.
     * Si hay menos de 12 registros disponibles, la regla no aplica.
     *
     * @param contexto datos con el historial de pagos mensuales de la empresa
     * @return resultado indicando si califica para reduccion de nivel de riesgo
     */
    @Override
    public ResultadoRegla evaluar(ContextoEvaluacion contexto) {
        List<RegistroPago> todosLosRegistros = contexto.getHistorialPagos().getRegistros();

        // Validar que exista historial suficiente para evaluar
        if (todosLosRegistros == null || todosLosRegistros.size() < MESES_HISTORIAL_REQUERIDO) {
            String descripcion = String.format(
                    "La empresa no cuenta con %d meses de historial de pagos. " +
                    "Registros disponibles: %d. La regla no puede aplicarse.",
                    MESES_HISTORIAL_REQUERIDO,
                    todosLosRegistros != null ? todosLosRegistros.size() : 0);
            return new ResultadoRegla(NOMBRE, false, descripcion, null, false);
        }

        // Tomar los 12 registros mas recientes ordenados por periodo
        List<RegistroPago> ultimos12 = todosLosRegistros.stream()
                .sorted(Comparator.comparing(RegistroPago::getYearMonth).reversed())
                .limit(MESES_HISTORIAL_REQUERIDO)
                .collect(Collectors.toList());

        boolean todosPagadosEnTiempo = ultimos12.stream().allMatch(RegistroPago::isPagadoEnTiempo);
        boolean sinRefinanciamiento = ultimos12.stream().noneMatch(RegistroPago::isHuboRefinanciamiento);
        boolean historialExcelente = todosPagadosEnTiempo && sinRefinanciamiento;

        String descripcion;
        String nivelSugerido;

        if (historialExcelente) {
            descripcion = String.format(
                    "Los ultimos %d pagos fueron realizados en tiempo y sin refinanciamiento. " +
                    "El nivel de riesgo se reduce en 1 nivel como bonificacion.",
                    MESES_HISTORIAL_REQUERIDO);
            nivelSugerido = "REDUCCION_UN_NIVEL";
        } else {
            String motivoNoAplica = !todosPagadosEnTiempo
                    ? "se encontraron pagos tardios"
                    : "se registraron refinanciamientos";
            descripcion = String.format(
                    "El historial de los ultimos %d meses no califica como excelente: %s. " +
                    "No se aplica reduccion de nivel.",
                    MESES_HISTORIAL_REQUERIDO, motivoNoAplica);
            nivelSugerido = null;
        }

        return new ResultadoRegla(NOMBRE, historialExcelente, descripcion, nivelSugerido, false);
    }

    /**
     * Reduce el nivel de riesgo en 1 punto. RECHAZADO no puede reducirse
     * ya que es resultado de deuda vencida y es absoluto.
     *
     * @param nivelActual nivel de riesgo calculado hasta este punto
     * @return nivel de riesgo inmediato inferior, o RECHAZADO sin cambio
     */
    @Override
    public NivelRiesgo ajustarNivel(NivelRiesgo nivelActual) {
        return nivelActual.bajarNivel();
    }
}
