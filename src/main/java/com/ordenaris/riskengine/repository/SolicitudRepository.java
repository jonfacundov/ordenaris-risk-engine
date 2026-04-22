package com.ordenaris.riskengine.repository;

import com.ordenaris.riskengine.model.ProductoFinanciero;
import com.ordenaris.riskengine.model.SolicitudRiesgo;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Repositorio de acceso a datos para la entidad SolicitudRiesgo.
 *
 * Gestiona la persistencia de nuevas solicitudes y la consulta del
 * historial, incluyendo JOIN con empresa para obtener el nombre.
 */
@Repository
public class SolicitudRepository {

    private final JdbcTemplate jdbcTemplate;

    /*
     * Mapper extraido como constante para eliminar duplicacion entre obtenerRecientes
     * y buscarPorId, ambos construyen la misma proyeccion de SolicitudRiesgo con JOIN empresa.
     */
    private static final RowMapper<SolicitudRiesgo> SOLICITUD_MAPPER = (rs, rowNum) -> {
        SolicitudRiesgo solicitud = new SolicitudRiesgo();
        solicitud.setId(rs.getLong("id"));
        solicitud.setEmpresaId(rs.getString("empresa_id"));
        solicitud.setNombreEmpresa(rs.getString("nombre_empresa"));
        solicitud.setMontoSolicitado(rs.getBigDecimal("monto_solicitado"));
        solicitud.setProductoFinanciero(ProductoFinanciero.valueOf(rs.getString("producto_financiero")));
        solicitud.setFechaSolicitud(LocalDate.parse(rs.getString("fecha_solicitud")));
        solicitud.setFechaRegistro(LocalDateTime.parse(rs.getString("fecha_registro")));
        return solicitud;
    };

    public SolicitudRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Persiste una nueva solicitud de riesgo y devuelve el objeto con el ID generado.
     * Utiliza KeyHolder para recuperar la clave primaria autogenerada por SQLite.
     *
     * @param solicitud datos de la solicitud a guardar
     * @return solicitud con el ID asignado por la base de datos
     */
    public SolicitudRiesgo guardar(SolicitudRiesgo solicitud) {
        String insercion = "INSERT INTO solicitud_riesgo " +
                "(empresa_id, monto_solicitado, producto_financiero, fecha_solicitud, fecha_registro) " +
                "VALUES (?, ?, ?, ?, ?)";

        jdbcTemplate.update(insercion,
                solicitud.getEmpresaId(),
                solicitud.getMontoSolicitado(),
                solicitud.getProductoFinanciero().name(),
                solicitud.getFechaSolicitud().toString(),
                LocalDateTime.now().toString());

        Long id = jdbcTemplate.queryForObject("SELECT last_insert_rowid()", Long.class);
        solicitud.setId(id);
        return solicitud;
    }

    /**
     * Elimina todas las solicitudes de evaluacion registradas.
     */
    public void limpiarRegistros() {
        jdbcTemplate.update("DELETE FROM solicitud_riesgo");
    }

    /**
     * Obtiene las ultimas solicitudes registradas con el nombre de la empresa.
     * Ordena de mas reciente a mas antiguo para mostrar en el historial.
     *
     * @param limite cantidad maxima de registros a retornar
     * @return lista de solicitudes recientes con nombre de empresa
     */
    public List<SolicitudRiesgo> obtenerRecientes(int limite) {
        String consulta = "SELECT s.id, s.empresa_id, e.nombre as nombre_empresa, " +
                "s.monto_solicitado, s.producto_financiero, s.fecha_solicitud, s.fecha_registro " +
                "FROM solicitud_riesgo s " +
                "JOIN empresa e ON s.empresa_id = e.empresa_id " +
                "ORDER BY s.fecha_registro DESC " +
                "LIMIT ?";

        return jdbcTemplate.query(consulta, SOLICITUD_MAPPER, limite);
    }

    /**
     * Busca una solicitud especifica por su identificador unico.
     *
     * @param id identificador de la solicitud
     * @return solicitud encontrada, o null si no existe
     */
    public SolicitudRiesgo buscarPorId(Long id) {
        String consulta = "SELECT s.id, s.empresa_id, e.nombre as nombre_empresa, " +
                "s.monto_solicitado, s.producto_financiero, s.fecha_solicitud, s.fecha_registro " +
                "FROM solicitud_riesgo s " +
                "JOIN empresa e ON s.empresa_id = e.empresa_id " +
                "WHERE s.id = ?";

        List<SolicitudRiesgo> resultados = jdbcTemplate.query(consulta, SOLICITUD_MAPPER, id);

        return resultados.isEmpty() ? null : resultados.get(0);
    }
}
