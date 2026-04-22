package com.ordenaris.riskengine.model;

/**
 * Estado de la situacion legal y judicial de una empresa solicitante.
 *
 * Contiene los indicadores de riesgo legal consultados por el
 * VerificacionLegalProvider desde registros publicos y fuentes judiciales.
 *
 * La regla Demanda Legal Abierta utiliza el campo tieneJuicioMercantil
 * para clasificar automaticamente la solicitud como riesgo ALTO.
 */
public class VerificacionLegal {

    /** Identificador de la empresa verificada. */
    private String empresaId;

    /**
     * Indica si la empresa tiene un juicio mercantil en curso.
     * Un valor verdadero activa automaticamente el nivel de riesgo ALTO.
     */
    private boolean tieneJuicioMercantil;

    /**
     * Indica si la empresa tiene bienes embargados por orden judicial.
     * Representa compromiso patrimonial que puede afectar la capacidad de pago.
     */
    private boolean tieneEmbargo;

    /**
     * Indica si la empresa enfrenta demandas civiles activas.
     * Puede representar pasivos contingentes no reflejados en contabilidad.
     */
    private boolean tieneDemandaCivil;

    /**
     * Descripcion detallada de los procesos legales encontrados.
     * Nula si no se encontraron procesos activos.
     */
    private String descripcion;

    public VerificacionLegal() {
    }

    public VerificacionLegal(String empresaId, boolean tieneJuicioMercantil,
                             boolean tieneEmbargo, boolean tieneDemandaCivil,
                             String descripcion) {
        this.empresaId = empresaId;
        this.tieneJuicioMercantil = tieneJuicioMercantil;
        this.tieneEmbargo = tieneEmbargo;
        this.tieneDemandaCivil = tieneDemandaCivil;
        this.descripcion = descripcion;
    }

    public String getEmpresaId() {
        return empresaId;
    }

    public void setEmpresaId(String empresaId) {
        this.empresaId = empresaId;
    }

    public boolean isTieneJuicioMercantil() {
        return tieneJuicioMercantil;
    }

    public void setTieneJuicioMercantil(boolean tieneJuicioMercantil) {
        this.tieneJuicioMercantil = tieneJuicioMercantil;
    }

    public boolean isTieneEmbargo() {
        return tieneEmbargo;
    }

    public void setTieneEmbargo(boolean tieneEmbargo) {
        this.tieneEmbargo = tieneEmbargo;
    }

    public boolean isTieneDemandaCivil() {
        return tieneDemandaCivil;
    }

    public void setTieneDemandaCivil(boolean tieneDemandaCivil) {
        this.tieneDemandaCivil = tieneDemandaCivil;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}
