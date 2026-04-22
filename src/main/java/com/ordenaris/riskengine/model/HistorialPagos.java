package com.ordenaris.riskengine.model;

import java.util.List;

/**
 * Historial de comportamiento de pagos de una empresa solicitante.
 *
 * Agrupa los registros de pago historicos y el estado de deuda
 * vencida actual. Es consultado por el HistorialPagosProvider.
 *
 * Dos reglas del motor dependen de esta informacion:
 * - Regla Deuda Activa: usa diasDeudaVencida para detectar mora mayor a 90 dias.
 * - Regla Historial Excelente: analiza los registros de los ultimos 12 meses.
 */
public class HistorialPagos {

    /** Identificador de la empresa a la que pertenece el historial. */
    private String empresaId;

    /**
     * Dias que lleva sin pagarse la deuda mas antigua vencida.
     * Un valor mayor a 90 activa la regla Deuda Activa (RECHAZADO).
     */
    private int diasDeudaVencida;

    /**
     * Lista de registros de pago mensual ordenados cronologicamente.
     * La regla Historial Excelente evalua los 12 registros mas recientes.
     */
    private List<RegistroPago> registros;

    public HistorialPagos() {
    }

    public HistorialPagos(String empresaId, int diasDeudaVencida, List<RegistroPago> registros) {
        this.empresaId = empresaId;
        this.diasDeudaVencida = diasDeudaVencida;
        this.registros = registros;
    }

    public String getEmpresaId() {
        return empresaId;
    }

    public void setEmpresaId(String empresaId) {
        this.empresaId = empresaId;
    }

    public int getDiasDeudaVencida() {
        return diasDeudaVencida;
    }

    public void setDiasDeudaVencida(int diasDeudaVencida) {
        this.diasDeudaVencida = diasDeudaVencida;
    }

    public List<RegistroPago> getRegistros() {
        return registros;
    }

    public void setRegistros(List<RegistroPago> registros) {
        this.registros = registros;
    }
}
