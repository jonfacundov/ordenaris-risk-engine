package com.ordenaris.riskengine.provider.impl;

import com.ordenaris.riskengine.model.HistorialPagos;
import com.ordenaris.riskengine.model.RegistroPago;
import com.ordenaris.riskengine.provider.HistorialPagosProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Implementacion de HistorialPagosProvider que consulta el historial
 * de pagos desde la base de datos SQLite via JdbcTemplate.
 *
 * Recupera todos los registros de pago disponibles para la empresa
 * y el estado actual de deuda vencida, que es consultado por separado.
 */
@Component
public class HistorialPagosProviderJdbc implements HistorialPagosProvider {

    private final JdbcTemplate jdbcTemplate;

    public HistorialPagosProviderJdbc(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Consulta el historial de pagos y la deuda vencida de la empresa indicada.
     * Los registros se devuelven ordenados cronologicamente de mas antiguo a mas reciente.
     *
     * @param empresaId identificador de la empresa a consultar
     * @return historial con todos los registros de pago y dias de deuda vencida
     */
    @Override
    public HistorialPagos obtener(String empresaId) {
        // Consultar registros de pago ordenados por periodo
        String consultaRegistros = "SELECT mes, anio, pagado_en_tiempo, " +
                "hubo_refinanciamiento, dias_mora, acreedor " +
                "FROM historial_pagos " +
                "WHERE empresa_id = ? " +
                "ORDER BY anio ASC, mes ASC";

        List<RegistroPago> registros = jdbcTemplate.query(
                consultaRegistros,
                (rs, rowNum) -> {
                    RegistroPago registro = new RegistroPago();
                    registro.setMes(rs.getInt("mes"));
                    registro.setAnio(rs.getInt("anio"));
                    registro.setPagadoEnTiempo(rs.getInt("pagado_en_tiempo") == 1);
                    registro.setHuboRefinanciamiento(rs.getInt("hubo_refinanciamiento") == 1);
                    registro.setDiasMora(rs.getInt("dias_mora"));
                    registro.setAcreedor(rs.getString("acreedor"));
                    return registro;
                },
                empresaId
        );

        // Consultar los dias de deuda vencida actual (el maximo registrado)
        String consultaDeuda = "SELECT COALESCE(MAX(dias_mora), 0) " +
                "FROM historial_pagos " +
                "WHERE empresa_id = ? AND pagado_en_tiempo = 0";

        Integer diasDeudaVencida = jdbcTemplate.queryForObject(
                consultaDeuda, Integer.class, empresaId
        );

        int diasVencidos = diasDeudaVencida != null ? diasDeudaVencida : 0;

        return new HistorialPagos(empresaId, diasVencidos, registros);
    }
}
