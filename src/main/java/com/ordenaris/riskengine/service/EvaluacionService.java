package com.ordenaris.riskengine.service;

import com.ordenaris.riskengine.engine.OrdenarisRiskEngine;
import com.ordenaris.riskengine.model.EvaluacionRiesgo;
import com.ordenaris.riskengine.model.ProductoFinanciero;
import com.ordenaris.riskengine.model.SolicitudRiesgo;
import com.ordenaris.riskengine.repository.EvaluacionRepository;
import com.ordenaris.riskengine.repository.SolicitudRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Servicio que orquesta el flujo completo de evaluacion de riesgo crediticio.
 *
 * Centraliza la logica de negocio que antes vivia en el controlador, separando
 * la coordinacion de aplicacion (persistencia + motor) de la capa HTTP.
 * El uso de @Transactional garantiza que la solicitud y su evaluacion se persistan
 * de forma atomica: si cualquier paso falla, toda la operacion se revierte.
 */
@Service
public class EvaluacionService {

    private static final Logger logger = LoggerFactory.getLogger(EvaluacionService.class);

    private final OrdenarisRiskEngine motor;
    private final SolicitudRepository solicitudRepository;
    private final EvaluacionRepository evaluacionRepository;

    public EvaluacionService(OrdenarisRiskEngine motor,
                              SolicitudRepository solicitudRepository,
                              EvaluacionRepository evaluacionRepository) {
        this.motor = motor;
        this.solicitudRepository = solicitudRepository;
        this.evaluacionRepository = evaluacionRepository;
    }

    /**
     * Persiste la solicitud, ejecuta el motor de riesgo y persiste la evaluacion
     * dentro de una unica transaccion. Si cualquier operacion falla, los INSERT
     * de solicitud_riesgo, evaluacion_riesgo y resultado_regla son revertidos.
     *
     * @param empresaId  identificador de la empresa solicitante
     * @param monto      monto del credito solicitado
     * @param producto   tipo de producto financiero
     * @param fecha      fecha de la solicitud
     * @return evaluacion completa con nivel de riesgo y detalle de reglas
     */
    @Transactional
    public EvaluacionRiesgo procesarSolicitud(String empresaId, BigDecimal monto,
                                               ProductoFinanciero producto, LocalDate fecha) {
        SolicitudRiesgo solicitud = solicitudRepository.guardar(
                new SolicitudRiesgo(empresaId, monto, producto, fecha));

        EvaluacionRiesgo evaluacion = motor.evaluar(solicitud);
        evaluacion.setSolicitudId(solicitud.getId());
        evaluacion = evaluacionRepository.guardar(evaluacion);

        logger.info("Evaluacion procesada. ID: {} | Empresa: {} | Nivel: {}",
                evaluacion.getId(), empresaId, evaluacion.getNivelRiesgo());

        return evaluacion;
    }

    /**
     * Elimina todos los registros transaccionales de forma atomica.
     * Borra evaluaciones (resultado_regla + evaluacion_riesgo) y solicitudes
     * en una sola transaccion para evitar registros huerfanos si ocurre un fallo parcial.
     */
    @Transactional
    public void limpiarTransacciones() {
        evaluacionRepository.limpiarRegistros();
        solicitudRepository.limpiarRegistros();
        logger.info("Transacciones limpiadas: solicitudes, evaluaciones y resultados eliminados.");
    }
}
