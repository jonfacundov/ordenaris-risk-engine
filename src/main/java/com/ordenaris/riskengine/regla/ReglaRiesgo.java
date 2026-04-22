package com.ordenaris.riskengine.regla;

import com.ordenaris.riskengine.model.ContextoEvaluacion;
import com.ordenaris.riskengine.model.NivelRiesgo;
import com.ordenaris.riskengine.model.ResultadoRegla;

/**
 * Contrato que deben cumplir todas las reglas de negocio del motor de riesgo.
 *
 * Sigue el principio abierto/cerrado (O de SOLID): el motor esta abierto
 * para extension (agregar nuevas reglas implementando esta interfaz) y
 * cerrado para modificacion (no se cambia el core al agregar reglas).
 *
 * Cada regla tiene tres responsabilidades:
 * 1. Reportar su nombre identificador.
 * 2. Evaluar el contexto y producir un ResultadoRegla.
 * 3. Ajustar el nivel de riesgo actual cuando es aplicada.
 */
public interface ReglaRiesgo {

    /**
     * Devuelve el nombre unico y descriptivo de la regla.
     * Se usa para auditoria, logs y presentacion en la interfaz.
     *
     * @return nombre de la regla de negocio
     */
    String getNombre();

    /**
     * Evalua el contexto de la solicitud y determina si la condicion
     * de esta regla se cumple.
     *
     * @param contexto datos completos de la solicitud, empresa y fuentes externas
     * @return resultado con indicador de aplicacion, descripcion y nivel sugerido
     */
    ResultadoRegla evaluar(ContextoEvaluacion contexto);

    /**
     * Calcula el nuevo nivel de riesgo cuando la regla ha sido aplicada.
     * Este metodo solo debe invocarse cuando evaluar() devuelve aplicada=true.
     *
     * Cada regla implementa su propia logica de ajuste:
     * algunas establecen un nivel absoluto, otras ajustan relativamente.
     *
     * @param nivelActual nivel de riesgo calculado hasta este punto
     * @return nivel de riesgo resultante de aplicar esta regla
     */
    NivelRiesgo ajustarNivel(NivelRiesgo nivelActual);
}
