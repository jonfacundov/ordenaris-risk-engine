package com.ordenaris.riskengine.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.FileCopyUtils;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * Inicializador de la base de datos SQLite al arranque de la aplicacion.
 *
 * Ejecuta los scripts schema.sql y data.sql la primera vez o cuando
 * sea necesario recrear las tablas. Usa CREATE TABLE IF NOT EXISTS e
 * INSERT OR IGNORE para garantizar idempotencia en multiples arranques.
 *
 * Implementa ApplicationRunner para ejecutarse despues de que el
 * contexto de Spring este completamente inicializado.
 */
@Component
public class DatabaseConfig implements ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseConfig.class);

    private final JdbcTemplate jdbcTemplate;

    public DatabaseConfig(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Ejecuta la inicializacion de esquema y datos semilla al arranque.
     * Lee los archivos SQL del classpath y los ejecuta sentencia por sentencia.
     *
     * @param args argumentos de arranque de la aplicacion (no utilizados)
     */
    @Override
    public void run(ApplicationArguments args) throws Exception {
        logger.info("Iniciando configuracion de la base de datos SQLite...");

        ejecutarScript("schema.sql");
        ejecutarScript("data.sql");

        logger.info("Base de datos inicializada correctamente.");
    }

    /**
     * Lee un archivo SQL del classpath y ejecuta cada sentencia.
     * Las sentencias se separan por punto y coma al final de linea.
     *
     * @param nombreArchivo nombre del archivo SQL en el directorio resources
     */
    private void ejecutarScript(String nombreArchivo) {
        try {
            ClassPathResource recurso = new ClassPathResource(nombreArchivo);
            String contenidoSql = FileCopyUtils.copyToString(
                    new InputStreamReader(recurso.getInputStream(), StandardCharsets.UTF_8));

            // Dividir el script en sentencias individuales y ejecutar cada una
            String[] sentencias = contenidoSql.split(";");
            for (String sentencia : sentencias) {
                String sentenciaLimpia = sentencia.trim();
                String sinComentarios = sentenciaLimpia.replaceAll("(?m)^\\s*--.*$", "").trim();
                if (!sinComentarios.isEmpty()) {
                    jdbcTemplate.execute(sinComentarios);
                }
            }

            logger.debug("Script {} ejecutado correctamente.", nombreArchivo);

        } catch (Exception ex) {
            logger.error("Error al ejecutar el script {}: {}", nombreArchivo, ex.getMessage());
            throw new RuntimeException("Error en inicializacion de base de datos: " + nombreArchivo, ex);
        }
    }
}
