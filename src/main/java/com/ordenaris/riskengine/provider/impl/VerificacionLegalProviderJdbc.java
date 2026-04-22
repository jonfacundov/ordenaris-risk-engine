package com.ordenaris.riskengine.provider.impl;

import com.ordenaris.riskengine.model.VerificacionLegal;
import com.ordenaris.riskengine.provider.VerificacionLegalProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Implementacion de VerificacionLegalProvider que consulta el estado
 * legal de la empresa desde la base de datos SQLite via JdbcTemplate.
 *
 * En un entorno productivo, esta implementacion podria sustituirse por
 * una que consulte APIs del Poder Judicial Federal o servicios del SAT,
 * sin necesidad de modificar el motor de evaluacion.
 */
@Component
public class VerificacionLegalProviderJdbc implements VerificacionLegalProvider {

    private final JdbcTemplate jdbcTemplate;

    public VerificacionLegalProviderJdbc(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Consulta el estado legal mas reciente de la empresa indicada.
     * Si no existe registro, devuelve una verificacion limpia sin procesos activos.
     *
     * @param empresaId identificador de la empresa a verificar
     * @return estado legal con indicadores de juicios, embargos y demandas
     */
    @Override
    public VerificacionLegal obtener(String empresaId) {
        String consulta = "SELECT empresa_id, tiene_juicio_mercantil, tiene_embargo, " +
                "tiene_demanda_civil, descripcion " +
                "FROM verificacion_legal " +
                "WHERE empresa_id = ? " +
                "ORDER BY fecha_verificacion DESC " +
                "LIMIT 1";

        List<VerificacionLegal> resultados = jdbcTemplate.query(
                consulta,
                (rs, rowNum) -> {
                    VerificacionLegal verificacion = new VerificacionLegal();
                    verificacion.setEmpresaId(rs.getString("empresa_id"));
                    verificacion.setTieneJuicioMercantil(rs.getInt("tiene_juicio_mercantil") == 1);
                    verificacion.setTieneEmbargo(rs.getInt("tiene_embargo") == 1);
                    verificacion.setTieneDemandaCivil(rs.getInt("tiene_demanda_civil") == 1);
                    verificacion.setDescripcion(rs.getString("descripcion"));
                    return verificacion;
                },
                empresaId
        );

        // Si no hay registro legal, se asume empresa sin antecedentes judiciales
        if (resultados.isEmpty()) {
            return new VerificacionLegal(empresaId, false, false, false,
                    "Sin registros legales en el sistema.");
        }

        return resultados.get(0);
    }
}
