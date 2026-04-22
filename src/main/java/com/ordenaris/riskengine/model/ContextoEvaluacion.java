package com.ordenaris.riskengine.model;

/**
 * Contexto de evaluacion que agrupa todos los datos necesarios
 * para que las reglas de riesgo realicen su evaluacion.
 *
 * Se construye en el motor antes de invocar cada regla y
 * es inmutable una vez creado para garantizar consistencia.
 *
 * Sigue el patron Parameter Object: encapsula multiples datos
 * relacionados en un solo objeto para evitar listas de parametros largas.
 */
public class ContextoEvaluacion {

    /** Solicitud que origino esta evaluacion. */
    private final SolicitudRiesgo solicitud;

    /** Datos financieros y contables de la empresa solicitante. */
    private final DatosContables datosContables;

    /** Historial de comportamiento de pagos de la empresa. */
    private final HistorialPagos historialPagos;

    /** Estado legal y judicial actual de la empresa. */
    private final VerificacionLegal verificacionLegal;

    /**
     * Construye un contexto completo de evaluacion.
     *
     * @param solicitud       solicitud de riesgo a evaluar
     * @param datosContables  datos financieros de la empresa
     * @param historialPagos  historial de pagos de la empresa
     * @param verificacionLegal estado legal de la empresa
     */
    public ContextoEvaluacion(SolicitudRiesgo solicitud,
                               DatosContables datosContables,
                               HistorialPagos historialPagos,
                               VerificacionLegal verificacionLegal) {
        this.solicitud = solicitud;
        this.datosContables = datosContables;
        this.historialPagos = historialPagos;
        this.verificacionLegal = verificacionLegal;
    }

    public SolicitudRiesgo getSolicitud() {
        return solicitud;
    }

    public DatosContables getDatosContables() {
        return datosContables;
    }

    public HistorialPagos getHistorialPagos() {
        return historialPagos;
    }

    public VerificacionLegal getVerificacionLegal() {
        return verificacionLegal;
    }
}
