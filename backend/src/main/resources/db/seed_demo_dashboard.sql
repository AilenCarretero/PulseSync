-- ============================================================================
--  Seed de DEMOSTRACIÓN para el dashboard (turnos pasados con pagos)
-- ============================================================================
--  Genera ~110 días de turnos pasados (lunes a viernes) con médicos, pacientes,
--  tipos, horarios y estados variados, y un pago por turno. Sirve para que los
--  gráficos del dashboard (turnos por día, por especialidad, picos horarios,
--  ingresos, ausentismo, profesionales demandados) muestren datos reales.
--
--  CÓMO USARLO: ejecutarlo UNA vez en DBeaver/psql sobre la base `pulsesync`,
--  con datos base ya cargados (médicos, pacientes y un centro). Es de demo: si lo
--  corrés varias veces, suma más turnos.
--
--  Para borrar SOLO los datos de demo después:
--    DELETE FROM turno WHERE descripcion = 'Turno de demostracion';
--    DELETE FROM pago WHERE id NOT IN (SELECT pago_id FROM turno WHERE pago_id IS NOT NULL);
-- ============================================================================

DO $$
DECLARE
  medicos    BIGINT[];
  pacientes  BIGINT[];
  v_centro   BIGINT;
  d          DATE;
  i          INT;
  n          INT;
  v_medico   BIGINT;
  v_paciente BIGINT;
  v_hora     TIME;
  v_tipo     TEXT;
  v_estado   TEXT;
  v_estpago  TEXT;
  v_monto    NUMERIC;
  v_pago     BIGINT;
BEGIN
  SELECT array_agg(id) INTO medicos   FROM medico;
  SELECT array_agg(id) INTO pacientes FROM paciente;
  SELECT id INTO v_centro FROM centro_medico ORDER BY id LIMIT 1;

  IF medicos IS NULL OR pacientes IS NULL THEN
    RAISE NOTICE 'No hay medicos o pacientes cargados; corré primero los datos base.';
    RETURN;
  END IF;

  FOR d IN
    SELECT generate_series(CURRENT_DATE - INTERVAL '110 days',
                           CURRENT_DATE - INTERVAL '1 day',
                           INTERVAL '1 day')::date
  LOOP
    -- La clínica trabaja de lunes a viernes: saltear sábados (6) y domingos (0).
    IF EXTRACT(DOW FROM d) IN (0, 6) THEN
      CONTINUE;
    END IF;

    n := 4 + floor(random() * 6)::int;  -- entre 4 y 9 turnos por día
    FOR i IN 1..n LOOP
      v_medico   := medicos[1 + floor(random() * array_length(medicos, 1))::int];
      v_paciente := pacientes[1 + floor(random() * array_length(pacientes, 1))::int];
      v_hora     := time '09:00' + (floor(random() * 16) * interval '30 minutes'); -- 09:00..16:30
      v_tipo     := (ARRAY['CONSULTA','CONSULTA','CONSULTA','CONTROL','ESTUDIO'])[1 + floor(random() * 5)::int];
      -- Turnos pasados: mayormente atendidos, algo de ausentes y cancelados.
      v_estado   := (ARRAY['FINALIZADO','FINALIZADO','FINALIZADO','FINALIZADO','FINALIZADO','FINALIZADO','AUSENTE','CANCELADO'])[1 + floor(random() * 8)::int];
      v_monto    := CASE WHEN v_tipo = 'ESTUDIO' THEN 25000 ELSE 15000 END;
      -- Solo los atendidos cuentan como ingreso aprobado.
      v_estpago  := CASE WHEN v_estado = 'FINALIZADO' THEN 'APROBADO' ELSE 'PENDIENTE' END;

      BEGIN
        INSERT INTO pago (estado_pago, fecha_pago, fecha_acreditacion, metodo_pago, monto)
        VALUES (v_estpago, d::timestamp, d::timestamp, 'EFECTIVO', v_monto)
        RETURNING id INTO v_pago;

        INSERT INTO turno (descripcion, duracion_turno, estado_turno, fecha, hora,
                           medico_id, paciente_id, centro_medico_id, tipo_turno, pago_id)
        VALUES ('Turno de demostracion', 30, v_estado, d, v_hora,
                v_medico, v_paciente, v_centro, v_tipo, v_pago);
      EXCEPTION WHEN unique_violation THEN
        -- Colisión de cupo (mismo médico/fecha/hora): se ignora ese turno.
        NULL;
      END;
    END LOOP;
  END LOOP;

  RAISE NOTICE 'Seed de demostración completado.';
END $$;
