-- ============================================================
-- Datos semilla para pruebas del motor OrdenarisRiskEngine
-- Cuatro empresas con perfiles de riesgo distintos:
--
-- 1. EMP-001 - Empresa Pru 1  -> Perfil: BAJO
--    Sin riesgos legales, historial perfecto, empresa madura.
--
-- 2. EMP-002 - Empresa Pru 2   -> Perfil: RECHAZADO
--    Deuda vencida mayor a 90 dias, activa regla terminal.
--
-- 3. EMP-003 - Empresa Pru 3     -> Perfil: MEDIO/ALTO
--    Empresa nueva (< 18 meses), solicitud alta vs ventas.
--
-- 4. EMP-004 - Empresa Pru 4     -> Perfil: ALTO
--    Juicio mercantil activo, aplica arrendamiento financiero.
--
-- Usa INSERT OR IGNORE para evitar duplicados en reinicios.
-- ============================================================

-- Insertar empresas
INSERT OR IGNORE INTO empresa (empresa_id, nombre, fecha_constitucion, sector)
VALUES ('EMP-001', 'Empresa Pru 1', '2019-03-15', 'Tecnologia');

INSERT OR IGNORE INTO empresa (empresa_id, nombre, fecha_constitucion, sector)
VALUES ('EMP-002', 'Empresa Pru 2', '2015-07-22', 'Comercio');

INSERT OR IGNORE INTO empresa (empresa_id, nombre, fecha_constitucion, sector)
VALUES ('EMP-003', 'Empresa Pru 3', '2024-06-01', 'Tecnologia');

INSERT OR IGNORE INTO empresa (empresa_id, nombre, fecha_constitucion, sector)
VALUES ('EMP-004', 'Empresa Pru 4', '2018-11-10', 'Servicios');

-- ============================================================
-- Datos contables - EMP-001 (perfil BAJO)
-- Empresa solida con buenas ventas y bajo endeudamiento
-- ============================================================
INSERT OR IGNORE INTO datos_contables
(empresa_id, ventas_promedio_mensual, pasivos_totales, activos_totales, periodo)
VALUES ('EMP-001', 850000.00, 1200000.00, 4500000.00, '2024-T3');

-- ============================================================
-- Datos contables - EMP-002 (perfil RECHAZADO)
-- Empresa con ventas moderadas pero deuda vencida activa
-- ============================================================
INSERT OR IGNORE INTO datos_contables
(empresa_id, ventas_promedio_mensual, pasivos_totales, activos_totales, periodo)
VALUES ('EMP-002', 350000.00, 2100000.00, 2800000.00, '2024-T3');

-- ============================================================
-- Datos contables - EMP-003 (perfil MEDIO/ALTO - empresa nueva)
-- Empresa joven con ventas bajas y solicitud proporcional alta
-- ============================================================
INSERT OR IGNORE INTO datos_contables
(empresa_id, ventas_promedio_mensual, pasivos_totales, activos_totales, periodo)
VALUES ('EMP-003', 90000.00, 150000.00, 300000.00, '2024-T3');

-- ============================================================
-- Datos contables - EMP-004 (perfil ALTO)
-- Empresa con ventas normales pero conflicto legal activo
-- ============================================================
INSERT OR IGNORE INTO datos_contables
(empresa_id, ventas_promedio_mensual, pasivos_totales, activos_totales, periodo)
VALUES ('EMP-004', 620000.00, 1800000.00, 3200000.00, '2024-T3');

-- ============================================================
-- Historial de pagos - EMP-001 (12 meses perfectos -> bonificacion)
-- ============================================================
INSERT OR IGNORE INTO historial_pagos (empresa_id, mes, anio, pagado_en_tiempo, hubo_refinanciamiento, dias_mora, acreedor)
VALUES ('EMP-001', 1, 2024, 1, 0, 0, 'ORDENARIS');
INSERT OR IGNORE INTO historial_pagos (empresa_id, mes, anio, pagado_en_tiempo, hubo_refinanciamiento, dias_mora, acreedor)
VALUES ('EMP-001', 2, 2024, 1, 0, 0, 'ORDENARIS');
INSERT OR IGNORE INTO historial_pagos (empresa_id, mes, anio, pagado_en_tiempo, hubo_refinanciamiento, dias_mora, acreedor)
VALUES ('EMP-001', 3, 2024, 1, 0, 0, 'ORDENARIS');
INSERT OR IGNORE INTO historial_pagos (empresa_id, mes, anio, pagado_en_tiempo, hubo_refinanciamiento, dias_mora, acreedor)
VALUES ('EMP-001', 4, 2024, 1, 0, 0, 'ORDENARIS');
INSERT OR IGNORE INTO historial_pagos (empresa_id, mes, anio, pagado_en_tiempo, hubo_refinanciamiento, dias_mora, acreedor)
VALUES ('EMP-001', 5, 2024, 1, 0, 0, 'ORDENARIS');
INSERT OR IGNORE INTO historial_pagos (empresa_id, mes, anio, pagado_en_tiempo, hubo_refinanciamiento, dias_mora, acreedor)
VALUES ('EMP-001', 6, 2024, 1, 0, 0, 'ORDENARIS');
INSERT OR IGNORE INTO historial_pagos (empresa_id, mes, anio, pagado_en_tiempo, hubo_refinanciamiento, dias_mora, acreedor)
VALUES ('EMP-001', 7, 2024, 1, 0, 0, 'ORDENARIS');
INSERT OR IGNORE INTO historial_pagos (empresa_id, mes, anio, pagado_en_tiempo, hubo_refinanciamiento, dias_mora, acreedor)
VALUES ('EMP-001', 8, 2024, 1, 0, 0, 'ORDENARIS');
INSERT OR IGNORE INTO historial_pagos (empresa_id, mes, anio, pagado_en_tiempo, hubo_refinanciamiento, dias_mora, acreedor)
VALUES ('EMP-001', 9, 2024, 1, 0, 0, 'ORDENARIS');
INSERT OR IGNORE INTO historial_pagos (empresa_id, mes, anio, pagado_en_tiempo, hubo_refinanciamiento, dias_mora, acreedor)
VALUES ('EMP-001', 10, 2024, 1, 0, 0, 'ORDENARIS');
INSERT OR IGNORE INTO historial_pagos (empresa_id, mes, anio, pagado_en_tiempo, hubo_refinanciamiento, dias_mora, acreedor)
VALUES ('EMP-001', 11, 2024, 1, 0, 0, 'ORDENARIS');
INSERT OR IGNORE INTO historial_pagos (empresa_id, mes, anio, pagado_en_tiempo, hubo_refinanciamiento, dias_mora, acreedor)
VALUES ('EMP-001', 12, 2024, 1, 0, 0, 'ORDENARIS');

-- ============================================================
-- Historial de pagos - EMP-002 (deuda vencida 120 dias -> RECHAZADO)
-- ============================================================
INSERT OR IGNORE INTO historial_pagos (empresa_id, mes, anio, pagado_en_tiempo, hubo_refinanciamiento, dias_mora, acreedor)
VALUES ('EMP-002', 1, 2024, 1, 0, 0, 'ORDENARIS');
INSERT OR IGNORE INTO historial_pagos (empresa_id, mes, anio, pagado_en_tiempo, hubo_refinanciamiento, dias_mora, acreedor)
VALUES ('EMP-002', 2, 2024, 1, 0, 0, 'ORDENARIS');
INSERT OR IGNORE INTO historial_pagos (empresa_id, mes, anio, pagado_en_tiempo, hubo_refinanciamiento, dias_mora, acreedor)
VALUES ('EMP-002', 3, 2024, 0, 0, 30, 'ORDENARIS');
INSERT OR IGNORE INTO historial_pagos (empresa_id, mes, anio, pagado_en_tiempo, hubo_refinanciamiento, dias_mora, acreedor)
VALUES ('EMP-002', 4, 2024, 0, 0, 60, 'BANCO_NORTE');
INSERT OR IGNORE INTO historial_pagos (empresa_id, mes, anio, pagado_en_tiempo, hubo_refinanciamiento, dias_mora, acreedor)
VALUES ('EMP-002', 5, 2024, 0, 0, 120, 'BANCO_NORTE');

-- ============================================================
-- Historial de pagos - EMP-003 (empresa nueva, pocos registros)
-- ============================================================
INSERT OR IGNORE INTO historial_pagos (empresa_id, mes, anio, pagado_en_tiempo, hubo_refinanciamiento, dias_mora, acreedor)
VALUES ('EMP-003', 7, 2024, 1, 0, 0, 'ORDENARIS');
INSERT OR IGNORE INTO historial_pagos (empresa_id, mes, anio, pagado_en_tiempo, hubo_refinanciamiento, dias_mora, acreedor)
VALUES ('EMP-003', 8, 2024, 1, 0, 0, 'ORDENARIS');
INSERT OR IGNORE INTO historial_pagos (empresa_id, mes, anio, pagado_en_tiempo, hubo_refinanciamiento, dias_mora, acreedor)
VALUES ('EMP-003', 9, 2024, 1, 0, 0, 'ORDENARIS');

-- ============================================================
-- Historial de pagos - EMP-004 (algunos refinanciamientos)
-- ============================================================
INSERT OR IGNORE INTO historial_pagos (empresa_id, mes, anio, pagado_en_tiempo, hubo_refinanciamiento, dias_mora, acreedor)
VALUES ('EMP-004', 1, 2024, 1, 0, 0, 'ORDENARIS');
INSERT OR IGNORE INTO historial_pagos (empresa_id, mes, anio, pagado_en_tiempo, hubo_refinanciamiento, dias_mora, acreedor)
VALUES ('EMP-004', 2, 2024, 1, 1, 0, 'ORDENARIS');
INSERT OR IGNORE INTO historial_pagos (empresa_id, mes, anio, pagado_en_tiempo, hubo_refinanciamiento, dias_mora, acreedor)
VALUES ('EMP-004', 3, 2024, 1, 0, 0, 'ORDENARIS');
INSERT OR IGNORE INTO historial_pagos (empresa_id, mes, anio, pagado_en_tiempo, hubo_refinanciamiento, dias_mora, acreedor)
VALUES ('EMP-004', 4, 2024, 1, 0, 0, 'ORDENARIS');
INSERT OR IGNORE INTO historial_pagos (empresa_id, mes, anio, pagado_en_tiempo, hubo_refinanciamiento, dias_mora, acreedor)
VALUES ('EMP-004', 5, 2024, 1, 0, 0, 'ORDENARIS');
INSERT OR IGNORE INTO historial_pagos (empresa_id, mes, anio, pagado_en_tiempo, hubo_refinanciamiento, dias_mora, acreedor)
VALUES ('EMP-004', 6, 2024, 1, 0, 0, 'ORDENARIS');

-- ============================================================
-- Verificacion legal
-- ============================================================
INSERT OR IGNORE INTO verificacion_legal
(empresa_id, tiene_juicio_mercantil, tiene_embargo, tiene_demanda_civil, descripcion)
VALUES ('EMP-001', 0, 0, 0, 'Sin procesos legales activos. Empresa con historial limpio.');

INSERT OR IGNORE INTO verificacion_legal
(empresa_id, tiene_juicio_mercantil, tiene_embargo, tiene_demanda_civil, descripcion)
VALUES ('EMP-002', 0, 0, 0, 'Sin juicios mercantiles. Deuda vencida en proceso de cobranza.');

INSERT OR IGNORE INTO verificacion_legal
(empresa_id, tiene_juicio_mercantil, tiene_embargo, tiene_demanda_civil, descripcion)
VALUES ('EMP-003', 0, 0, 0, 'Sin antecedentes legales. Empresa de reciente constitucion.');

INSERT OR IGNORE INTO verificacion_legal
(empresa_id, tiene_juicio_mercantil, tiene_embargo, tiene_demanda_civil, descripcion)
VALUES ('EMP-004', 1, 0, 1, 'Juicio mercantil por incumplimiento de contrato con proveedor. Expediente 2024-MC-0482. Demanda civil en etapa de admision.')
