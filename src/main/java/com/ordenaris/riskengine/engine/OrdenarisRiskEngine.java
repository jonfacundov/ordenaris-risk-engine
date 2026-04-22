package com.ordenaris.riskengine.engine;

import com.ordenaris.riskengine.model.*;
import com.ordenaris.riskengine.provider.DatosContablesProvider;
import com.ordenaris.riskengine.provider.HistorialPagosProvider;
import com.ordenaris.riskengine.provider.VerificacionLegalProvider;
import com.ordenaris.riskengine.regla.ReglaRiesgo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Motor principal de evaluacion de riesgo crediticio para Ordenaris Capital.
 *
 * Orquesta la evaluacion completa de una solicitud de credito siguiendo estos pasos:
 * 1. Consultar datos de los tres proveedores de informacion.
 * 2. Construir el contexto de evaluacion con todos los datos.
 * 3. Aplicar cada regla de negocio en orden de prioridad.
 * 4. Calcular el nivel de riesgo final combinando los resultados.
 * 5. Devolver la evaluacion completa con auditoria de reglas.
 *
 * Principio de extension sin modificacion (O de SOLID): agregar nuevas reglas
 * solo requiere crear una clase que implemente ReglaRiesgo y anotarla con @Component.
 * Spring inyecta automaticamente todas las implementaciones en la lista ordenada.
 */
@Service
public class OrdenarisRiskEngine {

    private static final Logger logger = LoggerFactory.getLogger(OrdenarisRiskEngine.class);

    private final DatosContablesProvider datosContablesProvider;
    private final HistorialPagosProvider historialPagosProvider;
    private final VerificacionLegalProvider verificacionLegalProvider;

    /**
     * Lista de reglas inyectada automaticamente por Spring.
     * El orden de evaluacion esta definido por la anotacion @Order en cada implementacion.
     */
    private final List<ReglaRiesgo> reglas;

    /**
     * Constructor con inyeccion de dependencias de los tres proveedores y las reglas.
     * Spring detecta todas las implementaciones de ReglaRiesgo y las inyecta en orden.
     *
     * @param datosContablesProvider  proveedor de datos financieros y contables
     * @param historialPagosProvider  proveedor de historial de comportamiento de pagos
     * @param verificacionLegalProvider proveedor de estado legal y judicial
     * @param reglas                  lista de reglas ordenadas por prioridad
     */
    public OrdenarisRiskEngine(DatosContablesProvider datosContablesProvider,
                                HistorialPagosProvider historialPagosProvider,
                                VerificacionLegalProvider verificacionLegalProvider,
                                List<ReglaRiesgo> reglas) {
        this.datosContablesProvider = datosContablesProvider;
        this.historialPagosProvider = historialPagosProvider;
        this.verificacionLegalProvider = verificacionLegalProvider;
        this.reglas = reglas;
    }

    /**
     * Ejecuta la evaluacion de riesgo crediticio para la solicitud proporcionada.
     *
     * El nivel de riesgo inicial es BAJO y se va ajustando conforme se aplican las reglas.
     * Si una regla terminal se activa (Deuda Activa = RECHAZADO), la evaluacion
     * se detiene de inmediato y se devuelve el resultado sin evaluar reglas posteriores.
     *
     * @param solicitud datos completos de la solicitud de credito a evaluar
     * @return evaluacion con nivel de riesgo, resultados por regla y motivo determinante
     */
    public EvaluacionRiesgo evaluar(SolicitudRiesgo solicitud) {
        logger.info("Iniciando evaluacion de riesgo para empresa: {} | Monto: {} | Producto: {}",
                solicitud.getEmpresaId(), solicitud.getMontoSolicitado(),
                solicitud.getProductoFinanciero());

        // Paso 1: Consultar los tres proveedores de informacion
        DatosContables datosContables = datosContablesProvider.obtener(solicitud.getEmpresaId());
        HistorialPagos historialPagos = historialPagosProvider.obtener(solicitud.getEmpresaId());
        VerificacionLegal verificacionLegal = verificacionLegalProvider.obtener(solicitud.getEmpresaId());

        // Paso 2: Construir el contexto con toda la informacion disponible
        ContextoEvaluacion contexto = new ContextoEvaluacion(
                solicitud, datosContables, historialPagos, verificacionLegal);

        // Paso 3: Aplicar reglas en orden de prioridad
        List<ResultadoRegla> resultados = new ArrayList<>();
        NivelRiesgo nivelActual = NivelRiesgo.BAJO;
        StringBuilder motivoBuilder = new StringBuilder();

        for (ReglaRiesgo regla : reglas) {
            ResultadoRegla resultado = regla.evaluar(contexto);
            resultados.add(resultado);

            logger.debug("Regla '{}': aplicada={}, nivel antes={}",
                    regla.getNombre(), resultado.isAplicada(), nivelActual);

            if (resultado.isAplicada()) {
                NivelRiesgo nivelAnterior = nivelActual;
                nivelActual = regla.ajustarNivel(nivelActual);

                if (!nivelAnterior.equals(nivelActual)) {
                    motivoBuilder.append(resultado.getNombreRegla()).append(". ");
                }

                // Si la regla es terminal, detener la evaluacion inmediatamente
                if (resultado.isEsTerminal()) {
                    logger.info("Regla terminal activada: {}. Evaluacion detenida con nivel: {}",
                            regla.getNombre(), nivelActual);
                    String motivoFinal = resultado.getDescripcion();
                    return new EvaluacionRiesgo(
                            solicitud.getId(), nivelActual, resultados, motivoFinal);
                }
            }
        }

        // Paso 4: Construir el motivo final de la evaluacion
        String motivoFinal = motivoBuilder.length() > 0
                ? motivoBuilder.toString().trim()
                : "Sin factores de riesgo significativos identificados.";

        logger.info("Evaluacion completada para empresa: {}. Nivel final: {}",
                solicitud.getEmpresaId(), nivelActual);

        return new EvaluacionRiesgo(solicitud.getId(), nivelActual, resultados, motivoFinal);
    }
}
