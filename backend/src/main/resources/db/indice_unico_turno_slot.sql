-- ============================================================================
--  Índice único PARCIAL para garantizar la integridad de cupos de turnos (CP-01)
-- ============================================================================
--
--  Garantiza, A NIVEL DE MOTOR (propiedad ACID), que un médico no pueda tener dos
--  turnos NO CANCELADOS en el mismo (fecha, hora). Es la "red de seguridad" que
--  respalda el chequeo de la capa de servicio (TurnoServiceImpl#agendar):
--  bajo concurrencia, si dos transacciones intentan reservar el mismo cupo,
--  PostgreSQL deja pasar solo a una y rechaza a la otra con un error de
--  integridad, que el backend traduce a un 409 (HorarioNoDisponibleException).
--
--  ¿Por qué un índice PARCIAL (WHERE estado_turno <> 'CANCELADO') y no un
--  UNIQUE total? Porque al cancelarse un turno el horario debe volver a quedar
--  libre para poder reservarse de nuevo. Un UNIQUE sobre todas las filas dejaría
--  el cupo "ocupado" para siempre por la fila CANCELADO. (estado_turno se guarda
--  como texto por @Enumerated(EnumType.STRING), por eso se compara con 'CANCELADO').
--
--  EJECUCIÓN: este script se aplica AUTOMÁTICAMENTE en cada arranque mediante
--  DbIndexInitializer (config/DbIndexInitializer.java), porque Hibernate con
--  ddl-auto=update no puede generar índices parciales. Es idempotente
--  (IF NOT EXISTS), así que correrlo varias veces no tiene efecto. También puede
--  ejecutarse a mano (DBeaver / psql) si se quisiera.
--
--  Precondición: no deben existir cupos duplicados ACTIVOS previos; si los hay,
--  la creación fallará. Para detectarlos:
--      SELECT medico_id, fecha, hora, COUNT(*)
--      FROM turno
--      WHERE estado_turno <> 'CANCELADO'
--      GROUP BY medico_id, fecha, hora
--      HAVING COUNT(*) > 1;
-- ============================================================================

CREATE UNIQUE INDEX IF NOT EXISTS uk_turno_slot_activo
    ON turno (medico_id, fecha, hora)
    WHERE estado_turno <> 'CANCELADO';
