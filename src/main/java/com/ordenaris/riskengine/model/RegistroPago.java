package com.ordenaris.riskengine.model;

import java.time.YearMonth;

/**
 * Registro de comportamiento de pago para un mes especifico.
 *
 * Cada instancia representa el comportamiento de pago de una empresa
 * en un mes y anio determinados ante un acreedor especifico.
 */
public class RegistroPago {

    /** Mes del registro (1-12). */
    private int mes;

    /** Anio del registro (ej: 2024). */
    private int anio;

    /**
     * Indica si el pago del periodo se realizo en la fecha acordada.
     * Verdadero significa pago puntual, falso significa pago tardio o incumplimiento.
     */
    private boolean pagadoEnTiempo;

    /**
     * Indica si en este periodo se negocio un refinanciamiento de la deuda.
     * La presencia de refinanciamientos afecta negativamente la regla de historial excelente.
     */
    private boolean huboRefinanciamiento;

    /** Cantidad de dias de retraso en el pago. Cero si fue puntual. */
    private int diasMora;

    /** Nombre del acreedor al que corresponde este registro de pago. */
    private String acreedor;

    public RegistroPago() {
    }

    public RegistroPago(int mes, int anio, boolean pagadoEnTiempo,
                        boolean huboRefinanciamiento, int diasMora, String acreedor) {
        this.mes = mes;
        this.anio = anio;
        this.pagadoEnTiempo = pagadoEnTiempo;
        this.huboRefinanciamiento = huboRefinanciamiento;
        this.diasMora = diasMora;
        this.acreedor = acreedor;
    }

    /**
     * Devuelve el periodo como YearMonth para facilitar ordenamiento cronologico.
     *
     * @return periodo en formato YearMonth
     */
    public YearMonth getYearMonth() {
        return YearMonth.of(anio, mes);
    }

    public int getMes() {
        return mes;
    }

    public void setMes(int mes) {
        this.mes = mes;
    }

    public int getAnio() {
        return anio;
    }

    public void setAnio(int anio) {
        this.anio = anio;
    }

    public boolean isPagadoEnTiempo() {
        return pagadoEnTiempo;
    }

    public void setPagadoEnTiempo(boolean pagadoEnTiempo) {
        this.pagadoEnTiempo = pagadoEnTiempo;
    }

    public boolean isHuboRefinanciamiento() {
        return huboRefinanciamiento;
    }

    public void setHuboRefinanciamiento(boolean huboRefinanciamiento) {
        this.huboRefinanciamiento = huboRefinanciamiento;
    }

    public int getDiasMora() {
        return diasMora;
    }

    public void setDiasMora(int diasMora) {
        this.diasMora = diasMora;
    }

    public String getAcreedor() {
        return acreedor;
    }

    public void setAcreedor(String acreedor) {
        this.acreedor = acreedor;
    }
}
