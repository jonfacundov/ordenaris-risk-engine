-- ============================================================
-- Esquema de base de datos para OrdenarisRiskEngine
-- Motor de evaluacion de riesgo crediticio - Ordenaris Capital
--
-- Todas las sentencias usan IF NOT EXISTS para garantizar
-- idempotencia en multiples arranques de la aplicacion.
-- ============================================================

-- Tabla de empresas solicitantes
CREATE TABLE IF NOT EXISTS empresa (
    empresa_id         TEXT PRIMARY KEY,
    nombre             TEXT NOT NULL,
    fecha_constitucion TEXT NOT NULL,
    sector             TEXT,
    fecha_registro     TEXT DEFAULT (datetime('now'))
);

-- Tabla de datos contables y financieros por empresa
-- Un registro por empresa y periodo contable
CREATE TABLE IF NOT EXISTS datos_contables (
    id                      INTEGER PRIMARY KEY AUTOINCREMENT,
    empresa_id              TEXT    NOT NULL,
    ventas_promedio_mensual REAL    NOT NULL,
    pasivos_totales         REAL    NOT NULL,
    activos_totales         REAL    NOT NULL,
    periodo                 TEXT    NOT NULL,
    fecha_actualizacion     TEXT    DEFAULT (datetime('now')),
    FOREIGN KEY (empresa_id) REFERENCES empresa(empresa_id)
);

-- Tabla de registros mensuales de comportamiento de pagos
-- Un registro por empresa, mes y acreedor
CREATE TABLE IF NOT EXISTS historial_pagos (
    id                   INTEGER PRIMARY KEY AUTOINCREMENT,
    empresa_id           TEXT    NOT NULL,
    mes                  INTEGER NOT NULL,
    anio                 INTEGER NOT NULL,
    pagado_en_tiempo     INTEGER NOT NULL DEFAULT 1,
    hubo_refinanciamiento INTEGER NOT NULL DEFAULT 0,
    dias_mora            INTEGER DEFAULT 0,
    acreedor             TEXT    DEFAULT 'ORDENARIS',
    FOREIGN KEY (empresa_id) REFERENCES empresa(empresa_id)
);

-- Tabla de verificacion del estado legal de cada empresa
CREATE TABLE IF NOT EXISTS verificacion_legal (
    id                    INTEGER PRIMARY KEY AUTOINCREMENT,
    empresa_id            TEXT    NOT NULL,
    tiene_juicio_mercantil INTEGER NOT NULL DEFAULT 0,
    tiene_embargo         INTEGER NOT NULL DEFAULT 0,
    tiene_demanda_civil   INTEGER NOT NULL DEFAULT 0,
    descripcion           TEXT,
    fecha_verificacion    TEXT    DEFAULT (datetime('now')),
    FOREIGN KEY (empresa_id) REFERENCES empresa(empresa_id)
);

-- Tabla de solicitudes de evaluacion de riesgo crediticio
CREATE TABLE IF NOT EXISTS solicitud_riesgo (
    id                  INTEGER PRIMARY KEY AUTOINCREMENT,
    empresa_id          TEXT    NOT NULL,
    monto_solicitado    REAL    NOT NULL,
    producto_financiero TEXT    NOT NULL,
    fecha_solicitud     TEXT    NOT NULL,
    fecha_registro      TEXT    DEFAULT (datetime('now')),
    FOREIGN KEY (empresa_id) REFERENCES empresa(empresa_id)
);

-- Tabla de evaluaciones de riesgo generadas por el motor
CREATE TABLE IF NOT EXISTS evaluacion_riesgo (
    id               INTEGER PRIMARY KEY AUTOINCREMENT,
    solicitud_id     INTEGER NOT NULL,
    nivel_riesgo     TEXT    NOT NULL,
    motivo_final     TEXT,
    fecha_evaluacion TEXT    DEFAULT (datetime('now')),
    FOREIGN KEY (solicitud_id) REFERENCES solicitud_riesgo(id)
);

-- Tabla de resultados individuales por regla evaluada
-- Permite auditoria completa de cada decision del motor
CREATE TABLE IF NOT EXISTS resultado_regla (
    id             INTEGER PRIMARY KEY AUTOINCREMENT,
    evaluacion_id  INTEGER NOT NULL,
    nombre_regla   TEXT    NOT NULL,
    aplicada       INTEGER NOT NULL DEFAULT 0,
    descripcion    TEXT,
    nivel_sugerido TEXT,
    FOREIGN KEY (evaluacion_id) REFERENCES evaluacion_riesgo(id)
)
