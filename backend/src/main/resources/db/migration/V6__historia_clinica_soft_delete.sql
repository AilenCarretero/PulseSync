-- ============================================================================
--  V6 — Soft delete de historia clínica (Ley 26.529, art. 18)
-- ============================================================================
--  La ley argentina obliga a conservar la historia clínica durante 10 años
--  desde el último acto médico documentado. Al dar de baja un paciente NO
--  borramos físicamente su historia: marcamos `activa = false` y guardamos
--  la `fecha_inactivacion`. El borrado definitivo lo dispara una tarea
--  programada cuando el plazo legal vence.
--
--  Idempotente: solo agrega las columnas si todavía no existen.
-- ============================================================================

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'historia_clinica' AND column_name = 'activa'
    ) THEN
        ALTER TABLE historia_clinica ADD COLUMN activa BOOLEAN NOT NULL DEFAULT TRUE;
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'historia_clinica' AND column_name = 'fecha_inactivacion'
    ) THEN
        ALTER TABLE historia_clinica ADD COLUMN fecha_inactivacion DATE;
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS idx_historia_activa ON historia_clinica (activa);
