package com.ordenaris.riskengine.provider.impl;

import com.ordenaris.riskengine.model.DatosContables;
import com.ordenaris.riskengine.provider.DatosContablesProvider;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Implementacion de DatosContablesProvider que consulta la base de datos SQLite
 * mediante JDBC a traves de JdbcTemplate de Spring.
 *
 * Realiza un JOIN entre las tablas datos_contables y empresa para obtener
 * tanto los datos financieros como la fecha de constitucion en una sola consulta.
 */
@Component
public class DatosContablesProviderJdbc implements DatosContablesProvider {

    private final JdbcTemplate jdbcTemplate;

    public DatosContablesProviderJdbc(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Consulta los datos contables mas recientes de la empresa especificada.
     * Obtiene la fecha de constitucion mediante JOIN con la tabla empresa.
     *
     * @param empresaId identificador de la empresa a consultar
     * @return datos contables con ventas, pasivos, activos y fecha de constitucion
     */
    @Override
    public DatosContables obtener(String empresaId) {
        String consulta = "SELECT dc.empresa_id, dc.ventas_promedio_mensual, " +
                "dc.pasivos_totales, dc.activos_totales, dc.periodo, " +
                "e.fecha_constitucion " +
                "FROM datos_contables dc " +
                "JOIN empresa e ON dc.empresa_id = e.empresa_id " +
                "WHERE dc.empresa_id = ? " +
                "ORDER BY dc.fecha_actualizacion DESC " +
                "LIMIT 1";

        // se captura y se relanza con un mensaje de negocio claro para el motor y los logs.
        try {
            return jdbcTemplate.queryForObject(consulta, (rs, rowNum) -> {
                DatosContables datos = new DatosContables();
                datos.setEmpresaId(rs.getString("empresa_id"));
                datos.setVentasPromedioMensual(rs.getBigDecimal("ventas_promedio_mensual"));
                datos.setPasivosTotales(rs.getBigDecimal("pasivos_totales"));
                datos.setActivosTotales(rs.getBigDecimal("activos_totales"));
                datos.setPeriodo(rs.getString("periodo"));
                datos.setFechaConstitucion(LocalDate.parse(rs.getString("fecha_constitucion")));
                return datos;
            }, empresaId);
        } catch (EmptyResultDataAccessException ex) {
            throw new IllegalStateException(
                    "No se encontraron datos contables para la empresa: " + empresaId, ex);
        }
    }
}
