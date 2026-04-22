package com.ordenaris.riskengine.engine;

import com.ordenaris.riskengine.model.*;
import com.ordenaris.riskengine.provider.DatosContablesProvider;
import com.ordenaris.riskengine.provider.HistorialPagosProvider;
import com.ordenaris.riskengine.provider.VerificacionLegalProvider;
import com.ordenaris.riskengine.regla.ReglaRiesgo;
import com.ordenaris.riskengine.regla.impl.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias del motor OrdenarisRiskEngine.
 *
 * Cubre los cuatro perfiles de riesgo representados por las empresas semilla:
 * - EMP-001: Perfil BAJO (empresa madura, historial excelente, sin riesgos)
 * - EMP-002: Perfil RECHAZADO (deuda vencida mayor a 90 dias)
 * - EMP-003: Perfil ALTO (empresa nueva, solicitud alta vs ventas)
 * - EMP-004: Perfil ALTO (juicio mercantil activo, arrendamiento)
 *
 * Utiliza proveedores simulados (stubs) para evitar dependencia de la base de datos.
 */
@DisplayName("Motor OrdenarisRiskEngine - Pruebas de integracion de reglas")
class OrdenarisRiskEngineTest {

    /** Lista de reglas del motor en orden de prioridad. */
    private List<ReglaRiesgo> reglas;

    /**
     * Inicializa la lista de reglas antes de cada prueba.
     * El orden debe coincidir con la anotacion @Order de cada implementacion.
     */
    @BeforeEach
    void configurarReglas() {
        reglas = Arrays.asList(
                new ReglaDeudaActiva(),
                new ReglaAltaSolicitudVsVentas(),
                new ReglaEmpresaNueva(),
                new ReglaDemandaLegalAbierta(),
                new ReglaHistorialExcelente(),
                new ReglaProductoEstricto()
        );
    }

    // ============================================================
    // Caso 1: Empresa madura con historial perfecto -> BAJO
    // ============================================================

    @Test
    @DisplayName("Empresa madura con historial excelente debe resultar en BAJO")
    void empresaMaduraHistorialExcelente_debeResultarBajo() {
        // Preparacion: empresa con 5 anios de existencia, ventas solidas, historial perfecto
        SolicitudRiesgo solicitud = new SolicitudRiesgo(
                "EMP-001",
                new BigDecimal("500000"),
                ProductoFinanciero.LINEA_OPERATIVA,
                LocalDate.of(2025, 1, 15)
        );
        solicitud.setId(1L);

        DatosContables datos = crearDatosContables(
                "EMP-001",
                new BigDecimal("850000"),
                LocalDate.of(2019, 3, 15)
        );

        HistorialPagos historial = crearHistorialPerfecto("EMP-001");
        VerificacionLegal legal = crearVerificacionLimpia("EMP-001");

        OrdenarisRiskEngine motor = crearMotor(datos, historial, legal);

        // Ejecucion
        EvaluacionRiesgo resultado = motor.evaluar(solicitud);

        // Verificacion
        assertEquals(NivelRiesgo.BAJO, resultado.getNivelRiesgo(),
                "Empresa madura con historial perfecto y sin riesgos debe obtener BAJO");
        assertEquals(6, resultado.getResultadosReglas().size(),
                "Deben evaluarse las 6 reglas del motor");
        assertFalse(resultado.getResultadosReglas().get(0).isAplicada(),
                "La regla de deuda activa no debe aplicarse");
    }

    // ============================================================
    // Caso 2: Empresa con deuda vencida de 120 dias -> RECHAZADO
    // ============================================================

    @Test
    @DisplayName("Empresa con deuda vencida mayor a 90 dias debe resultar en RECHAZADO")
    void empresaConDeudaVencida_debeResultarRechazado() {
        // Preparacion: empresa con deuda vencida de 120 dias
        SolicitudRiesgo solicitud = new SolicitudRiesgo(
                "EMP-002",
                new BigDecimal("1000000"),
                ProductoFinanciero.CREDITO_REVOLVENTE,
                LocalDate.of(2025, 1, 15)
        );
        solicitud.setId(2L);

        DatosContables datos = crearDatosContables(
                "EMP-002",
                new BigDecimal("350000"),
                LocalDate.of(2015, 7, 22)
        );

        // Historial con 120 dias de mora (supera el umbral de 90 dias)
        HistorialPagos historial = new HistorialPagos("EMP-002", 120, new ArrayList<>());
        VerificacionLegal legal = crearVerificacionLimpia("EMP-002");

        OrdenarisRiskEngine motor = crearMotor(datos, historial, legal);

        // Ejecucion
        EvaluacionRiesgo resultado = motor.evaluar(solicitud);

        // Verificacion
        assertEquals(NivelRiesgo.RECHAZADO, resultado.getNivelRiesgo(),
                "Deuda vencida de 120 dias debe resultar en RECHAZADO");
        assertTrue(resultado.getResultadosReglas().get(0).isAplicada(),
                "La regla de deuda activa debe haberse aplicado");
        // Solo se evalua la primera regla (terminal), el resto no se agrega
        assertEquals(1, resultado.getResultadosReglas().size(),
                "Solo debe ejecutarse la regla terminal al detectar deuda vencida");
    }

    // ============================================================
    // Caso 3: Empresa nueva con solicitud alta vs ventas -> ALTO
    // ============================================================

    @Test
    @DisplayName("Empresa nueva con solicitud mayor a 8 veces sus ventas debe resultar en ALTO")
    void empresaNuevaConSolicitudAlta_debeResultarAlto() {
        // Preparacion: empresa con 7 meses de existencia, solicitud muy alta vs ventas
        SolicitudRiesgo solicitud = new SolicitudRiesgo(
                "EMP-003",
                new BigDecimal("1500000"),  // 16.6 veces las ventas promedio de 90,000
                ProductoFinanciero.LINEA_OPERATIVA,
                LocalDate.of(2025, 1, 15)
        );
        solicitud.setId(3L);

        DatosContables datos = crearDatosContables(
                "EMP-003",
                new BigDecimal("90000"),
                LocalDate.of(2024, 6, 1)   // 7 meses de existencia
        );

        List<RegistroPago> tresRegistros = crearRegistrosPago(3);
        HistorialPagos historial = new HistorialPagos("EMP-003", 0, tresRegistros);
        VerificacionLegal legal = crearVerificacionLimpia("EMP-003");

        OrdenarisRiskEngine motor = crearMotor(datos, historial, legal);

        // Ejecucion
        EvaluacionRiesgo resultado = motor.evaluar(solicitud);

        // Verificacion
        assertEquals(NivelRiesgo.ALTO, resultado.getNivelRiesgo(),
                "Empresa nueva con solicitud mayor a 8 veces sus ventas debe ser ALTO");

        boolean reglaAltaSolicitudAplico = resultado.getResultadosReglas().stream()
                .anyMatch(r -> r.getNombreRegla().equals("Alta Solicitud vs Ventas") && r.isAplicada());
        assertTrue(reglaAltaSolicitudAplico, "La regla Alta Solicitud vs Ventas debe haberse activado");

        boolean reglaEmpresaNuevaAplico = resultado.getResultadosReglas().stream()
                .anyMatch(r -> r.getNombreRegla().equals("Empresa Nueva") && r.isAplicada());
        assertTrue(reglaEmpresaNuevaAplico, "La regla Empresa Nueva debe haberse activado");
    }

    // ============================================================
    // Caso 4: Empresa con juicio mercantil y arrendamiento -> RECHAZADO por ajustes
    // ============================================================

    @Test
    @DisplayName("Empresa con juicio mercantil y arrendamiento debe resultar en RECHAZADO por acumulacion")
    void empresaConJuicioYArrendamiento_debeSubirNivelAltaAReachazado() {
        // Preparacion: empresa con juicio mercantil activo + arrendamiento financiero
        SolicitudRiesgo solicitud = new SolicitudRiesgo(
                "EMP-004",
                new BigDecimal("2000000"),
                ProductoFinanciero.ARRENDAMIENTO_FINANCIERO,  // sube 1 nivel
                LocalDate.of(2025, 1, 15)
        );
        solicitud.setId(4L);

        DatosContables datos = crearDatosContables(
                "EMP-004",
                new BigDecimal("620000"),
                LocalDate.of(2018, 11, 10)
        );

        // 6 registros con refinanciamiento -> historial excelente no aplica
        List<RegistroPago> seisRegistros = crearRegistrosPago(6);
        HistorialPagos historial = new HistorialPagos("EMP-004", 0, seisRegistros);

        // Juicio mercantil activo -> regla Demanda Legal aplica -> ALTO
        // Arrendamiento -> sube nivel ALTO a RECHAZADO
        VerificacionLegal legal = new VerificacionLegal(
                "EMP-004", true, false, true,
                "Juicio mercantil por incumplimiento de contrato.");

        OrdenarisRiskEngine motor = crearMotor(datos, historial, legal);

        // Ejecucion
        EvaluacionRiesgo resultado = motor.evaluar(solicitud);

        // Verificacion: ALTO (por juicio) + 1 nivel (por arrendamiento) = RECHAZADO
        assertEquals(NivelRiesgo.RECHAZADO, resultado.getNivelRiesgo(),
                "Juicio mercantil (ALTO) + Arrendamiento Financiero (+1 nivel) debe resultar en RECHAZADO");

        boolean reglaDemandaAplico = resultado.getResultadosReglas().stream()
                .anyMatch(r -> r.getNombreRegla().equals("Demanda Legal Abierta") && r.isAplicada());
        assertTrue(reglaDemandaAplico, "La regla Demanda Legal Abierta debe haberse activado");

        boolean reglaProductoAplico = resultado.getResultadosReglas().stream()
                .anyMatch(r -> r.getNombreRegla().equals("Producto Estricto") && r.isAplicada());
        assertTrue(reglaProductoAplico, "La regla Producto Estricto debe haberse activado");
    }

    // ============================================================
    // Metodos auxiliares de construccion de objetos de prueba
    // ============================================================

    /**
     * Construye el motor de riesgo con proveedores stub que devuelven datos predefinidos.
     */
    private OrdenarisRiskEngine crearMotor(DatosContables datos,
                                            HistorialPagos historial,
                                            VerificacionLegal legal) {
        DatosContablesProvider proveedorDatos = empresaId -> datos;
        HistorialPagosProvider proveedorHistorial = empresaId -> historial;
        VerificacionLegalProvider proveedorLegal = empresaId -> legal;
        return new OrdenarisRiskEngine(proveedorDatos, proveedorHistorial, proveedorLegal, reglas);
    }

    /** Crea datos contables con ventas y fecha de constitucion especificadas. */
    private DatosContables crearDatosContables(String empresaId,
                                                BigDecimal ventasMensuales,
                                                LocalDate fechaConstitucion) {
        return new DatosContables(
                empresaId,
                ventasMensuales,
                new BigDecimal("1000000"),
                new BigDecimal("3000000"),
                fechaConstitucion,
                "2024-T3"
        );
    }

    /** Crea un historial con 12 pagos perfectos (puntual, sin refinanciamiento). */
    private HistorialPagos crearHistorialPerfecto(String empresaId) {
        List<RegistroPago> registros = new ArrayList<>();
        for (int mes = 1; mes <= 12; mes++) {
            registros.add(new RegistroPago(mes, 2024, true, false, 0, "ORDENARIS"));
        }
        return new HistorialPagos(empresaId, 0, registros);
    }

    /** Crea una verificacion legal sin procesos activos. */
    private VerificacionLegal crearVerificacionLimpia(String empresaId) {
        return new VerificacionLegal(empresaId, false, false, false,
                "Sin procesos legales activos.");
    }

    /** Crea una lista de registros de pago puntuales para el numero de meses indicado. */
    private List<RegistroPago> crearRegistrosPago(int cantidadMeses) {
        List<RegistroPago> registros = new ArrayList<>();
        for (int i = 0; i < cantidadMeses; i++) {
            registros.add(new RegistroPago(i + 1, 2024, true, false, 0, "ORDENARIS"));
        }
        return registros;
    }
}
