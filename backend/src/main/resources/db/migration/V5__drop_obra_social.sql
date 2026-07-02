-- ============================================================================
--  V5 — Elimina el campo obra_social del paciente
-- ============================================================================
--  Decisión de producto: la clínica deja de aceptar obras sociales / seguros
--  médicos por el momento. Se elimina la columna y todas las referencias
--  en código (entidad, DTO, mapper, controller y vistas del frontend).
--
--  Idempotente: solo elimina la columna si existe (cubre el caso de bases
--  recién creadas con el esquema ya sin la columna).
-- ============================================================================

DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'paciente' AND column_name = 'obra_social'
    ) THEN
        ALTER TABLE paciente DROP COLUMN obra_social;
    END IF;
END $$;
