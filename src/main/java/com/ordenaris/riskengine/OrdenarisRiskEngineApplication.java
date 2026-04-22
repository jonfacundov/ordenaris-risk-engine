package com.ordenaris.riskengine;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.event.EventListener;

/**
 * Clase principal de arranque de la aplicacion OrdenarisRiskEngine.
 *
 * Extiende SpringBootServletInitializer para permitir el despliegue
 * tanto como WAR externo como con el servidor Tomcat embebido.
 *
 * Para ejecutar en desarrollo, usar: mvn spring-boot:run
 */
@SpringBootApplication
public class OrdenarisRiskEngineApplication extends SpringBootServletInitializer {

    /**
     * Punto de entrada principal de la JVM.
     *
     * @param args argumentos de la linea de comandos
     */
    public static void main(String[] args) {
        SpringApplication.run(OrdenarisRiskEngineApplication.class, args);
    }

    /**
     * Configura la aplicacion para despliegue en contenedor externo.
     *
     * @param builder constructor de la aplicacion Spring Boot
     * @return builder configurado con la clase fuente principal
     */
    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
        return builder.sources(OrdenarisRiskEngineApplication.class);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onReady() {
        System.out.println("\n========================================");
        System.out.println("  Ordenaris Risk Engine - LISTO");
        System.out.println("  Accede a local host 8080: http://localhost:8080");
        System.out.println("========================================\n");
    }
}
