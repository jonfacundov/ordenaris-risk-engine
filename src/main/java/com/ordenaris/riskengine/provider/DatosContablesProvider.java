package com.ordenaris.riskengine.provider;

import com.ordenaris.riskengine.model.DatosContables;

/**
 * Contrato para el proveedor de datos contables y financieros.
 *
 * Define la operacion de consulta de informacion financiera de una empresa.
 * Las implementaciones pueden conectarse a sistemas ERP, APIs externas,
 * bases de datos propias o servicios de buro de credito empresarial.
 *
 * Al definirse como interfaz, cumple con el principio de inversion de
 * dependencias (D de SOLID): el motor depende de la abstraccion,
 * no de la implementacion concreta.
 */
public interface DatosContablesProvider {

    /**
     * Obtiene los datos contables vigentes de la empresa especificada.
     *
     * @param empresaId identificador unico de la empresa solicitante
     * @return objeto DatosContables con la informacion financiera actual
     * @throws RuntimeException si no se encuentran datos para la empresa
     */
    DatosContables obtener(String empresaId);
}
