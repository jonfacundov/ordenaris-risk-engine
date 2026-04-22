package com.ordenaris.riskengine.controller;

import com.ordenaris.riskengine.dto.EvaluacionResumenDto;
import com.ordenaris.riskengine.model.Empresa;
import com.ordenaris.riskengine.model.EvaluacionRiesgo;
import com.ordenaris.riskengine.model.ProductoFinanciero;
import com.ordenaris.riskengine.model.SolicitudRiesgo;
import com.ordenaris.riskengine.repository.EmpresaRepository;
import com.ordenaris.riskengine.repository.EvaluacionRepository;
import com.ordenaris.riskengine.repository.SolicitudRepository;
import com.ordenaris.riskengine.service.EvaluacionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Controlador MVC que gestiona todas las peticiones HTTP de la aplicacion.
 *
 * Solo maneja la capa HTTP: parsea parametros, llama al servicio y elige la vista.
 * La logica de negocio y la coordinacion de persistencia viven en EvaluacionService.
 */
@Controller
public class SolicitudController {

    private static final Logger logger = LoggerFactory.getLogger(SolicitudController.class);

    private final EvaluacionService evaluacionService;
    private final EmpresaRepository empresaRepository;
    private final SolicitudRepository solicitudRepository;
    private final EvaluacionRepository evaluacionRepository;

    public SolicitudController(EvaluacionService evaluacionService,
                                EmpresaRepository empresaRepository,
                                SolicitudRepository solicitudRepository,
                                EvaluacionRepository evaluacionRepository) {
        this.evaluacionService = evaluacionService;
        this.empresaRepository = empresaRepository;
        this.solicitudRepository = solicitudRepository;
        this.evaluacionRepository = evaluacionRepository;
    }

    /**
     * Muestra el dashboard principal con estadisticas y evaluaciones recientes.
     *
     * @param modelo modelo Spring MVC para pasar datos a la vista JSP
     * @return nombre de la vista JSP del dashboard
     */
    @GetMapping("/")
    public String index(Model modelo) {
        List<EvaluacionResumenDto> resumen = evaluacionRepository.obtenerResumenRecientes(10);
        Map<String, Long> estadisticas = evaluacionRepository.contarPorNivelRiesgo();

        modelo.addAttribute("resumen", resumen);
        modelo.addAttribute("estadisticas", estadisticas);

        return "index";
    }

    /**
     * Muestra el formulario para crear una nueva solicitud de evaluacion.
     * Carga la lista de empresas disponibles para el selector del formulario.
     *
     * @param modelo modelo Spring MVC para pasar datos a la vista JSP
     * @return nombre de la vista JSP del formulario de nueva solicitud
     */
    @GetMapping("/nueva-solicitud")
    public String nuevaSolicitud(Model modelo) {
        List<Empresa> empresas = empresaRepository.obtenerTodas();
        modelo.addAttribute("empresas", empresas);
        modelo.addAttribute("productos", ProductoFinanciero.values());
        modelo.addAttribute("fechaHoy", LocalDate.now().toString());
        return "nueva-solicitud";
    }

    /**
     * Procesa el formulario de evaluacion: persiste la solicitud, ejecuta el motor
     * de riesgo, persiste la evaluacion y redirige al resultado.
     *
     * @param empresaId          identificador de la empresa seleccionada
     * @param montoSolicitado    monto del credito solicitado como cadena
     * @param productoFinanciero tipo de producto financiero seleccionado
     * @param fechaSolicitud     fecha de la solicitud en formato ISO (yyyy-MM-dd)
     * @param modelo             modelo Spring MVC para mensajes de error
     * @return redireccion a la pagina de resultado o de vuelta al formulario con error
     */
    @PostMapping("/evaluar")
    public String evaluar(@RequestParam String empresaId,
                          @RequestParam String montoSolicitado,
                          @RequestParam String productoFinanciero,
                          @RequestParam String fechaSolicitud,
                          Model modelo) {
        try {
            EvaluacionRiesgo evaluacion = evaluacionService.procesarSolicitud(
                    empresaId,
                    new BigDecimal(montoSolicitado),
                    ProductoFinanciero.valueOf(productoFinanciero),
                    LocalDate.parse(fechaSolicitud)
            );
            return "redirect:/resultado/" + evaluacion.getId();

        } catch (IllegalStateException ex) {
            logger.error("Datos insuficientes para evaluar empresa {}: {}", empresaId, ex.getMessage());
            modelo.addAttribute("error", ex.getMessage());
            modelo.addAttribute("empresas", empresaRepository.obtenerTodas());
            modelo.addAttribute("productos", ProductoFinanciero.values());
            modelo.addAttribute("fechaHoy", LocalDate.now().toString());
            return "nueva-solicitud";

        } catch (Exception ex) {
            logger.error("Error al procesar la evaluacion de riesgo: {}", ex.getMessage(), ex);
            modelo.addAttribute("error", "Ocurrio un error al procesar la solicitud. Intente de nuevo.");
            modelo.addAttribute("empresas", empresaRepository.obtenerTodas());
            modelo.addAttribute("productos", ProductoFinanciero.values());
            modelo.addAttribute("fechaHoy", LocalDate.now().toString());
            return "nueva-solicitud";
        }
    }

    /**
     * Muestra el resultado detallado de una evaluacion especifica.
     * Carga tanto la evaluacion como la solicitud original para mostrar contexto.
     *
     * @param id     identificador de la evaluacion a visualizar
     * @param modelo modelo Spring MVC para pasar datos a la vista JSP
     * @return nombre de la vista JSP de resultado, o redireccion al inicio si no existe
     */
    @GetMapping("/resultado/{id}")
    public String resultado(@PathVariable Long id, Model modelo) {
        EvaluacionRiesgo evaluacion = evaluacionRepository.buscarPorId(id);

        if (evaluacion == null) {
            return "redirect:/";
        }

        SolicitudRiesgo solicitud = solicitudRepository.buscarPorId(evaluacion.getSolicitudId());

        modelo.addAttribute("evaluacion", evaluacion);
        modelo.addAttribute("solicitud", solicitud);
        return "resultado";
    }

    /**
     * Elimina todos los registros transaccionales: solicitudes, evaluaciones y
     * resultados de reglas. Los datos de empresas y catalogo se conservan para
     * que el motor pueda seguir evaluando tras la limpieza.
     *
     * @param atributos atributos de redireccion para mostrar mensaje flash en el dashboard
     * @return redireccion al dashboard con mensaje de confirmacion o de error
     */
    @PostMapping("/limpiar-bd")
    public String limpiarBd(RedirectAttributes atributos) {
        try {
            evaluacionService.limpiarTransacciones();
            atributos.addFlashAttribute("mensajeLimpieza",
                    "La base de datos fue limpiada correctamente. Los datos de empresas se conservaron.");
        } catch (Exception ex) {
            logger.error("Error al limpiar la base de datos: {}", ex.getMessage(), ex);
            atributos.addFlashAttribute("errorLimpieza",
                    "Ocurrio un error al limpiar la base de datos. Intente de nuevo.");
        }
        return "redirect:/";
    }

    /**
     * Muestra el historial completo de evaluaciones realizadas.
     *
     * @param modelo modelo Spring MVC para pasar datos a la vista JSP
     * @return nombre de la vista JSP del historial
     */
    @GetMapping("/historial")
    public String historial(Model modelo) {
        List<EvaluacionResumenDto> resumen = evaluacionRepository.obtenerResumenRecientes(50);
        modelo.addAttribute("resumen", resumen);
        return "historial";
    }
}
