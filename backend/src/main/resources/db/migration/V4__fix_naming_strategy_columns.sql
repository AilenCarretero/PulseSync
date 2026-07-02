-- ============================================================================
--  V4 — Corrige nombres de columnas según la naming strategy de Hibernate 6
-- ============================================================================
--  La V1 original tenía un typo en dos columnas con "mayúsculas terminales"
--  (rutaHistoriaPDF y codigoQR). La naming strategy de Spring Boot / Hibernate
--  agrupa esas mayúsculas, así que los nombres correctos son:
--      rutaHistoriaPDF → ruta_historiapdf   (no ruta_historia_pdf)
--      codigoQR        → codigoqr           (no codigo_qr)
--
--  Esta migración es IDEMPOTENTE y maneja los tres escenarios posibles en cada
--  columna:
--    1) La columna correcta ya existe (BD fresca tras V1 corregida) → no hace nada
--    2) Existe la columna vieja con el nombre incorrecto → la renombra
--    3) No existe ninguna de las dos (campo nunca creado por ddl-auto) → la crea
-- ============================================================================

-- ---------- historia_clinica.ruta_historiapdf ----------
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'historia_clinica' AND column_name = 'ruta_historiapdf'
    ) THEN
        IF EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_name = 'historia_clinica' AND column_name = 'ruta_historia_pdf'
        ) THEN
            ALTER TABLE historia_clinica RENAME COLUMN ruta_historia_pdf TO ruta_historiapdf;
        ELSE
            ALTER TABLE historia_clinica ADD COLUMN ruta_historiapdf VARCHAR(255);
        END IF;
    END IF;
END $$;

-- ---------- pago.codigoqr ----------
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'pago' AND column_name = 'codigoqr'
    ) THEN
        IF EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_name = 'pago' AND column_name = 'codigo_qr'
        ) THEN
            ALTER TABLE pago RENAME COLUMN codigo_qr TO codigoqr;
        ELSE
            ALTER TABLE pago ADD COLUMN codigoqr VARCHAR(255);
        END IF;
    END IF;
END $$;
