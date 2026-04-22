package com.ordenaris.riskengine.repository;

import com.ordenaris.riskengine.dto.EvaluacionResumenDto;
import com.ordenaris.riskengine.model.EvaluacionRiesgo;
import com.ordenaris.riskengine.model.NivelRiesgo;
import com.ordenaris.riskengine.model.ProductoFinanciero;
import com.ordenaris.riskengine.model.ResultadoRegla;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Repositorio de acceso a datos para EvaluacionRiesgo y ResultadoRegla.
 *
 * Gestiona la persistencia de las evaluaciones completas incluyendo
 * el resultado de cada regla individual para trazabilidad y auditoria.
 */
@Repository
public class EvaluacionRepository {

    private final JdbcTemplate jdbcTemplate;

    /*
     * Mapper extraido como constante para eliminar duplicacion entre buscarPorId
     * y obtenerRecientes, ambos construyen la misma proyeccion de EvaluacionRiesgo.
     */
    private static final RowMapper<EvaluacionRiesgo> EVALUACION_MAPPER = (rs, rowNum) -> {
        EvaluacionRiesgo evaluacion = new EvaluacionRiesgo();
        evaluacion.setId(rs.getLong("id"));
        evaluacion.setSolicitudId(rs.getLong("solicitud_id"));
        evaluacion.setNivelRiesgo(NivelRiesgo.valueOf(rs.getString("nivel_riesgo")));
        evaluacion.setMotivoFinal(rs.getString("motivo_final"));
        evaluacion.setFechaEvaluacion(LocalDateTime.parse(rs.getString("fecha_evaluacion")));
        return evaluacion;
    };

    public EvaluacionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Persiste una evaluacion completa de riesgo con todos sus resultados de reglas.
     * Opera en dos pasos: primero inserta la evaluacion y obtiene su ID,
     * luego inserta cada ResultadoRegla referenciando el ID obtenido.
     *
     * @param evaluacion evaluacion a persistir con su lista de resultados de reglas
     * @return evaluacion con el ID asignado por la base de datos
     */
    public EvaluacionRiesgo guardar(EvaluacionRiesgo evaluacion) {
        // Insertar la evaluacion principal
        String insercionEvaluacion = "INSERT INTO evaluacion_riesgo " +
                "(solicitud_id, nivel_riesgo, motivo_final, fecha_evaluacion) " +
                "VALUES (?, ?, ?, ?)";

        jdbcTemplate.update(insercionEvaluacion,
                evaluacion.getSolicitudId(),
                evaluacion.getNivelRiesgo().name(),
                evaluacion.getMotivoFinal(),
                LocalDateTime.now().toString());

        Long evaluacionId = jdbcTemplate.queryForObject("SELECT last_insert_rowid()", Long.class);
        evaluacion.setId(evaluacionId);

        // Insertar cada resultado de regla con referencia a la evaluacion padre
        String insercionRegla = "INSERT INTO resultado_regla " +
                "(evaluacion_id, nombre_regla, aplicada, descripcion, nivel_sugerido) " +
                "VALUES (?, ?, ?, ?, ?)";

        for (ResultadoRegla resultado : evaluacion.getResultadosReglas()) {
            resultado.setEvaluacionId(evaluacionId);
            jdbcTemplate.update(insercionRegla,
                    evaluacionId,
                    resultado.getNombreRegla(),
                    resultado.isAplicada() ? 1 : 0,
                    resultado.getDescripcion(),
                    resultado.getNivelSugerido());
        }

        return evaluacion;
    }

    /**
     * Busca una evaluacion por su identificador, incluyendo todos los resultados de reglas.
     *
     * @param id identificador de la evaluacion
     * @return evaluacion completa con resultados de reglas, o null si no existe
     */
    public EvaluacionRiesgo buscarPorId(Long id) {
        String consultaEvaluacion = "SELECT id, solicitud_id, nivel_riesgo, motivo_final, " +
                "fecha_evaluacion FROM evaluacion_riesgo WHERE id = ?";

        List<EvaluacionRiesgo> evaluaciones = jdbcTemplate.query(
                consultaEvaluacion, EVALUACION_MAPPER, id);

        if (evaluaciones.isEmpty()) {
            return null;
        }

        EvaluacionRiesgo evaluacion = evaluaciones.get(0);

        // Cargar los resultados de reglas asociados
        String consultaReglas = "SELECT id, evaluacion_id, nombre_regla, aplicada, " +
                "descripcion, nivel_sugerido FROM resultado_regla " +
                "WHERE evaluacion_id = ? ORDER BY id ASC";

        List<ResultadoRegla> resultados = jdbcTemplate.query(
                consultaReglas, (rs, rowNum) -> {
                    ResultadoRegla resultado = new ResultadoRegla();
                    resultado.setId(rs.getLong("id"));
                    resultado.setEvaluacionId(rs.getLong("evaluacion_id"));
                    resultado.setNombreRegla(rs.getString("nombre_regla"));
                    resultado.setAplicada(rs.getInt("aplicada") == 1);
                    resultado.setDescripcion(rs.getString("descripcion"));
                    resultado.setNivelSugerido(rs.getString("nivel_sugerido"));
                    return resultado;
                }, id);

        evaluacion.setResultadosReglas(resultados);
        return evaluacion;
    }

    /**
     * Cuenta el total de evaluaciones agrupadas por nivel de riesgo.
     * Utilizado para mostrar estadisticas en el dashboard principal.
     *
     * @return mapa con clave = nombre del nivel y valor = cantidad de evaluaciones
     */
    public Map<String, Long> contarPorNivelRiesgo() {
        String consulta = "SELECT nivel_riesgo, COUNT(*) as total " +
                "FROM evaluacion_riesgo GROUP BY nivel_riesgo";

        java.util.Map<String, Long> estadisticas = new java.util.HashMap<>();

        // Inicializar todos los niveles en cero
        for (NivelRiesgo nivel : NivelRiesgo.values()) {
            estadisticas.put(nivel.name(), 0L);
        }

        jdbcTemplate.query(consulta, rs -> {
            estadisticas.put(rs.getString("nivel_riesgo"), rs.getLong("total"));
        });

        return estadisticas;
    }

    /**
     * Elimina todos los resultados de reglas y evaluaciones registrados.
     * Se borran primero los resultado_regla para respetar las claves foraneas,
     * luego las evaluaciones principales.
     */
    public void limpiarRegistros() {
        jdbcTemplate.update("DELETE FROM resultado_regla");
        jdbcTemplate.update("DELETE FROM evaluacion_riesgo");
    }

    /**
     * Obtiene las evaluaciones mas recientes con informacion de la solicitud.
     *
     * @param limite cantidad maxima de evaluaciones a retornar
     * @return lista de evaluaciones recientes ordenadas de mas nueva a mas antigua
     */
    public List<EvaluacionRiesgo> obtenerRecientes(int limite) {
        String consulta = "SELECT e.id, e.solicitud_id, e.nivel_riesgo, " +
                "e.motivo_final, e.fecha_evaluacion " +
                "FROM evaluacion_riesgo e " +
                "ORDER BY e.fecha_evaluacion DESC " +
                "LIMIT ?";

        return jdbcTemplate.query(consulta, EVALUACION_MAPPER, limite);
    }

    /**
     * Devuelve las evaluaciones mas recientes con todos los datos de la solicitud
     * y empresa en un unico JOIN. Elimina la necesidad de dos listas separadas en
     * el controlador y el bucle anidado O(n²) en las vistas JSP.
     *
     * Complejidad: O(n) — una sola query con JOIN vs O(n²) anterior en JSP.
     *
     * @param limite cantidad maxima de registros a retornar
     * @return lista de DTOs listos para renderizar directamente en la vista
     */
    public List<EvaluacionResumenDto> obtenerResumenRecientes(int limite) {
        String consulta =
                "SELECT e.id AS evaluacion_id, e.solicitud_id, " +
                "s.empresa_id, em.nombre AS nombre_empresa, " +
                "s.monto_solicitado, s.producto_financiero, s.fecha_solicitud, " +
                "e.nivel_riesgo, e.motivo_final " +
                "FROM evaluacion_riesgo e " +
                "JOIN solicitud_riesgo s ON e.solicitud_id = s.id " +
                "JOIN empresa em ON s.empresa_id = em.empresa_id " +
                "ORDER BY e.fecha_evaluacion DESC " +
                "LIMIT ?";

        return jdbcTemplate.query(consulta, (rs, rowNum) -> {
            EvaluacionResumenDto dto = new EvaluacionResumenDto();
            dto.setEvaluacionId(rs.getLong("evaluacion_id"));
            dto.setSolicitudId(rs.getLong("solicitud_id"));
            dto.setEmpresaId(rs.getString("empresa_id"));
            dto.setNombreEmpresa(rs.getString("nombre_empresa"));
            dto.setMontoSolicitado(rs.getBigDecimal("monto_solicitado"));
            dto.setProductoFinanciero(ProductoFinanciero.valueOf(rs.getString("producto_financiero")));
            dto.setFechaSolicitud(LocalDate.parse(rs.getString("fecha_solicitud")));
            dto.setNivelRiesgo(NivelRiesgo.valueOf(rs.getString("nivel_riesgo")));
            dto.setMotivoFinal(rs.getString("motivo_final"));
            return dto;
        }, limite);
    }
}
