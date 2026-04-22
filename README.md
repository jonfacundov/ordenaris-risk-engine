# 🏦 Ordenaris Risk Engine

<p>
  <img src="https://img.shields.io/badge/Java_11-ED8B00?style=flat-square&logo=openjdk&logoColor=white" />
  <img src="https://img.shields.io/badge/Spring_Boot_2.7-6DB33F?style=flat-square&logo=spring-boot&logoColor=white" />
  <img src="https://img.shields.io/badge/SQLite-003B57?style=flat-square&logo=sqlite&logoColor=white" />
  <img src="https://img.shields.io/badge/Maven-C71A36?style=flat-square&logo=apache-maven&logoColor=white" />
  <img src="https://img.shields.io/badge/JUnit_5-25A162?style=flat-square&logo=junit5&logoColor=white" />
  <img src="https://img.shields.io/badge/Tailwind_CSS-38B2AC?style=flat-square&logo=tailwind-css&logoColor=white" />
  <img src="https://img.shields.io/badge/SOLID-1A4F9C?style=flat-square" />
  <img src="https://img.shields.io/badge/Strategy_Pattern-1A4F9C?style=flat-square" />
</p>

Motor de evaluación de riesgo crediticio para empresas. Evalúa solicitudes de financiamiento aplicando **6 reglas de negocio configurables** sobre datos contables, historial de pagos y situación legal de la empresa, devolviendo un nivel de riesgo auditado: **BAJO / MEDIO / ALTO / RECHAZADO**.

---

## 🎯 ¿Qué hace este proyecto?

Una empresa solicita financiamiento. El sistema evalúa automáticamente:

- ¿Tiene deuda vencida mayor a 90 días? → **Rechazo inmediato**
- ¿El monto solicitado supera 8x sus ventas mensuales? → **Riesgo ALTO**
- ¿La empresa tiene menos de 18 meses operando? → **Riesgo mínimo MEDIO**
- ¿Tiene un juicio mercantil activo? → **Riesgo mínimo ALTO**
- ¿Tiene 12 meses consecutivos de pagos perfectos? → **Baja 1 nivel de riesgo**
- ¿Solicita un arrendamiento financiero? → **Sube 1 nivel de riesgo**

El resultado incluye el nivel final, el detalle de cada regla aplicada y el motivo determinante.

---

## 🏗️ Arquitectura

El proyecto aplica principios **SOLID** y el patrón **Strategy** para construir un motor extensible:

```
SolicitudController  (HTTP / Spring MVC)
        │
        ▼
OrdenarisRiskEngine  (Orquestador — @Service)
        │
        ├── DatosContablesProvider    ◄── interfaz (DIP)
        ├── HistorialPagosProvider    ◄── interfaz (DIP)
        ├── VerificacionLegalProvider ◄── interfaz (DIP)
        │
        └── List<ReglaRiesgo>         ◄── Strategy Pattern (OCP)
                ├── @Order(1) ReglaDeudaActiva         → RECHAZADO (terminal)
                ├── @Order(2) ReglaAltaSolicitudVsVentas → nivel mínimo ALTO
                ├── @Order(3) ReglaEmpresaNueva          → nivel mínimo MEDIO
                ├── @Order(4) ReglaDemandaLegalAbierta   → nivel mínimo ALTO
                ├── @Order(5) ReglaHistorialExcelente    → baja 1 nivel
                └── @Order(6) ReglaProductoEstricto      → sube 1 nivel
```

### Decisiones de diseño clave

**Strategy Pattern para reglas** — Cada regla implementa `ReglaRiesgo`. Spring inyecta automáticamente todas las implementaciones anotadas con `@Component`, ordenadas por `@Order`. Agregar una nueva regla solo requiere crear una clase nueva, sin tocar el motor. Cumple el principio **Abierto/Cerrado (OCP)**.

**Interfaces para proveedores de datos** — Los tres proveedores (`DatosContablesProvider`, `HistorialPagosProvider`, `VerificacionLegalProvider`) son interfaces. Las implementaciones actuales usan JDBC/SQLite pero pueden reemplazarse por servicios REST, APIs externas o ERPs sin modificar el motor. Cumple la **Inversión de Dependencias (DIP)**.

**ContextoEvaluacion como Parameter Object** — En lugar de pasar cuatro parámetros a cada regla, se encapsulan en un objeto inmutable. Permite agregar nuevas fuentes de datos sin cambiar la firma de `ReglaRiesgo.evaluar()`.

**@Order declarado en cada regla** — El orden de evaluación es responsabilidad de la regla misma, no del motor. Cumple el principio de **Responsabilidad Única (SRP)**.

---

## 🛠️ Stack tecnológico

| Componente | Tecnología | Justificación |
|---|---|---|
| Lenguaje | Java 11 | LTS con soporte garantizado |
| Framework | Spring Boot 2.7.x | Arranque rápido, DI, Tomcat embebido |
| Frontend | JSP + JSTL | Integrado nativamente con Spring MVC |
| Estilos | Tailwind CSS (CDN) | Diseño profesional sin compilación local |
| Base de datos | SQLite | Embebida, sin servidor, ideal para desarrollo |
| Acceso a datos | Spring JdbcTemplate | Control SQL directo sin ORM |
| Pruebas | JUnit 5 | Estándar incluido en Spring Boot Test |
| Build | Apache Maven | Gestión de dependencias y ciclo de vida |

---

## 📂 Estructura del proyecto

```
ordenaris-risk-engine/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/ordenaris/riskengine/
    │   │   ├── OrdenarisRiskEngineApplication.java   ← Arranque Spring Boot
    │   │   ├── config/DatabaseConfig.java            ← Init SQLite idempotente
    │   │   ├── controller/SolicitudController.java   ← Endpoints HTTP
    │   │   ├── engine/OrdenarisRiskEngine.java        ← Motor principal
    │   │   ├── model/                                ← Entidades y enums
    │   │   ├── provider/                             ← Interfaces + impl JDBC
    │   │   ├── regla/                                ← Interfaz + 6 reglas
    │   │   └── repository/                           ← Repositorios JDBC
    │   └── resources/
    │       ├── application.properties
    │       ├── schema.sql                            ← DDL (CREATE IF NOT EXISTS)
    │       └── data.sql                              ← 4 empresas semilla
    └── test/
        └── java/com/ordenaris/riskengine/engine/
            └── OrdenarisRiskEngineTest.java           ← 8 pruebas unitarias
```

---

## 🗄️ Modelo de datos

```
empresa ──────────────────────────────────────────────────────────┐
  empresa_id (PK), nombre, fecha_constitucion, sector             │
                                                                   │
datos_contables ───────────────────────────────────────────────── ┤
  empresa_id (FK), ventas_promedio_mensual, pasivos_totales,      │
  activos_totales, periodo                                         │
                                                                   │
historial_pagos ───────────────────────────────────────────────── ┤
  empresa_id (FK), mes, anio, pagado_en_tiempo,                   │
  hubo_refinanciamiento, dias_mora, acreedor                       │
                                                                   │
verificacion_legal ────────────────────────────────────────────── ┤
  empresa_id (FK), tiene_juicio_mercantil, tiene_embargo,         │
  tiene_demanda_civil, descripcion                                 │
                                                                   │
solicitud_riesgo ──────────────────────────────────────────────── ┤
  empresa_id (FK), monto_solicitado, producto_financiero,         │
  fecha_solicitud                                                  │
                                                                   │
evaluacion_riesgo ─────────────────────────────────────────────── ┤
  solicitud_id (FK), nivel_riesgo, motivo_final, fecha_evaluacion │
                                                                   │
resultado_regla ───────────────────────────────────────────────── ┘
  evaluacion_id (FK), nombre_regla, aplicada, descripcion,
  nivel_sugerido
```

---

## 🚀 Ejecución rápida

### Prerrequisitos

- Java 11+
- Maven 3.8+

### Pasos

```bash
# 1. Clonar el repositorio
git clone https://github.com/jonfacundov/ordenaris-risk-engine.git
cd ordenaris-risk-engine

# 2. Compilar y ejecutar
mvn spring-boot:run

# 3. Abrir en el navegador
# http://localhost:8080
```

Al arrancar, Spring crea automáticamente el archivo `ordenaris-risk.db` con el esquema y las **4 empresas de prueba** ya cargadas.

### Ejecutar pruebas

```bash
mvn test
```

---

## 🧪 Perfiles de prueba incluidos

| Empresa | Perfil | Resultado esperado |
|---|---|---|
| EMP-001 | Madura, historial perfecto, sin riesgos | **BAJO** |
| EMP-002 | Deuda vencida > 90 días | **RECHAZADO** |
| EMP-003 | Nueva (< 18 meses), solicitud alta vs ventas | **ALTO** |
| EMP-004 | Juicio mercantil activo + arrendamiento | **ALTO** |

---

## 📋 Reglas de negocio

| Orden | Regla | Condición | Impacto |
|---|---|---|---|
| 1 | Deuda Activa Vencida | Mora > 90 días | RECHAZADO (terminal) |
| 2 | Alta Solicitud vs Ventas | Monto > 8× ventas mensuales | Nivel mínimo ALTO |
| 3 | Empresa Nueva | < 18 meses de existencia | Nivel mínimo MEDIO |
| 4 | Demanda Legal Abierta | Juicio mercantil en curso | Nivel mínimo ALTO |
| 5 | Historial Excelente | 12 pagos recientes perfectos | Baja 1 nivel |
| 6 | Producto Estricto | Arrendamiento financiero | Sube 1 nivel |

---

## 🔜 Mejoras pendientes (roadmap)

- [ ] Migración de SQLite a **PostgreSQL** para soporte multiusuario
- [ ] Agregar **Spring Security** con autenticación básica
- [ ] Implementar **paginación** en el historial de evaluaciones
- [ ] Servir Tailwind CSS como recurso estático (sin dependencia de CDN)
- [ ] Exponer resultados como **API REST** con respuesta JSON

---

## 👤 Autor

**Jonathan Facundo Viveros Moreno**
Tech Lead · Software Architect · Full Stack Developer

[![LinkedIn](https://img.shields.io/badge/LinkedIn-0077B5?style=flat-square&logo=linkedin&logoColor=white)](https://www.linkedin.com/in/jonathan-viveros-developer)
[![GitHub](https://img.shields.io/badge/GitHub-181717?style=flat-square&logo=github&logoColor=white)](https://github.com/jonfacundov)
[![Email](https://img.shields.io/badge/Email-D14836?style=flat-square&logo=gmail&logoColor=white)](mailto:jonfacundov@gmail.com)
