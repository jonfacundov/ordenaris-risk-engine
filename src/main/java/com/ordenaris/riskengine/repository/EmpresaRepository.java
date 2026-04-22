package com.ordenaris.riskengine.repository;

import com.ordenaris.riskengine.model.Empresa;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repositorio de acceso a datos para la entidad Empresa.
 *
 * Utiliza JdbcTemplate de Spring para ejecutar consultas SQL sobre
 * la base de datos SQLite embebida, siguiendo el patron Repository
 * para desacoplar la logica de negocio del acceso a datos.
 */
@Repository
public class EmpresaRepository {

    private final JdbcTemplate jdbcTemplate;

    public EmpresaRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Obtiene todas las empresas registradas ordenadas alfabeticamente por nombre.
     * Se usa para poblar el selector de empresas en el formulario de solicitud.
     *
     * @return lista de todas las empresas disponibles en el sistema
     */
    public List<Empresa> obtenerTodas() {
        String consulta = "SELECT empresa_id, nombre, fecha_constitucion, sector " +
                "FROM empresa ORDER BY nombre ASC";

        return jdbcTemplate.query(consulta, (rs, rowNum) -> {
            Empresa empresa = new Empresa();
            empresa.setEmpresaId(rs.getString("empresa_id"));
            empresa.setNombre(rs.getString("nombre"));
            empresa.setFechaConstitucion(LocalDate.parse(rs.getString("fecha_constitucion")));
            empresa.setSector(rs.getString("sector"));
            return empresa;
        });
    }

    /**
     * Busca una empresa por su identificador unico.
     *
     * @param empresaId identificador de la empresa
     * @return empresa encontrada, o null si no existe
     */
    public Empresa buscarPorId(String empresaId) {
        String consulta = "SELECT empresa_id, nombre, fecha_constitucion, sector " +
                "FROM empresa WHERE empresa_id = ?";

        List<Empresa> resultados = jdbcTemplate.query(consulta, new Object[]{empresaId},
                (rs, rowNum) -> {
                    Empresa empresa = new Empresa();
                    empresa.setEmpresaId(rs.getString("empresa_id"));
                    empresa.setNombre(rs.getString("nombre"));
                    empresa.setFechaConstitucion(LocalDate.parse(rs.getString("fecha_constitucion")));
                    empresa.setSector(rs.getString("sector"));
                    return empresa;
                });

        return resultados.isEmpty() ? null : resultados.get(0);
    }
}
