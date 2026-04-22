package com.ordenaris.riskengine.provider;

import com.ordenaris.riskengine.model.HistorialPagos;

/**
 * Contrato para el proveedor de historial de comportamiento de pagos.
 *
 * Define la operacion de consulta del comportamiento historico de pagos
 * de una empresa tanto con Ordenaris Capital como con otros acreedores.
 *
 * Las implementaciones pueden conectarse al sistema interno de cartera,
 * al buro de credito empresarial u otras fuentes de historial crediticio.
 */
public interface HistorialPagosProvider {

    /**
     * Obtiene el historial de pagos de la empresa especificada.
     *
     * @param empresaId identificador unico de la empresa solicitante
     * @return objeto HistorialPagos con registros mensuales y estado de deuda
     * @throws RuntimeException si no se encuentran registros para la empresa
     */
    HistorialPagos obtener(String empresaId);
}
