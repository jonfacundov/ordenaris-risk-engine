package com.ordenaris.riskengine.provider;

import com.ordenaris.riskengine.model.VerificacionLegal;

/**
 * Contrato para el proveedor de verificacion legal y judicial.
 *
 * Define la operacion de consulta del estado legal de una empresa,
 * incluyendo procesos judiciales activos, embargos y demandas.
 *
 * Las implementaciones pueden conectarse al Poder Judicial Federal,
 * servicios del SAT, registros publicos de comercio u otras fuentes
 * de informacion legal empresarial.
 */
public interface VerificacionLegalProvider {

    /**
     * Obtiene la situacion legal actual de la empresa especificada.
     *
     * @param empresaId identificador unico de la empresa solicitante
     * @return objeto VerificacionLegal con el estado de procesos judiciales
     * @throws RuntimeException si no se puede completar la verificacion
     */
    VerificacionLegal obtener(String empresaId);
}
