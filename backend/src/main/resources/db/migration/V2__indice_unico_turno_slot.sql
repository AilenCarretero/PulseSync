-- ============================================================================
--  V2 — Índice único PARCIAL para la integridad de cupos de turnos (CP-01)
-- ============================================================================
--  Garantiza, a nivel de motor (ACID), que un médico no tenga dos turnos NO
--  cancelados en el mismo (fecha, hora). Es PARCIAL (excluye CANCELADO) para que,
--  al cancelarse un turno, el horario vuelva a quedar disponible.
--
--  IF NOT EXISTS: en una base preexistente el índice ya pudo haberlo creado el
--  DbIndexInitializer; así esta migración es idempotente y no falla.
-- ============================================================================

CREATE UNIQUE INDEX IF NOT EXISTS uk_turno_slot_activo
    ON turno (medico_id, fecha, hora)
    WHERE estado_turno <> 'CANCELADO';
