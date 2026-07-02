package com.pulsesync.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import com.pulsesync.enums.EstadoTurno;
import com.pulsesync.entity.Turno;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Acceso a datos de {@link Turno}, el repositorio más "rico" del sistema.
 * <p>
 * Concentra las búsquedas operativas (turnos por médico, por paciente, por
 * rango de fechas), la validación de solapamiento que protege contra la doble
 * reserva, y las consultas agregadas que alimentan el dashboard del
 * administrador (ausentismo, ingresos, profesionales más demandados, picos
 * horarios, etc.).
 */
@Repository
public interface TurnoRepository extends JpaRepository<Turno, Long> {

    // Método para buscar turnos dentro de un rango de fechas.
    List<Turno> findByFechaBetween(LocalDate desde, LocalDate hasta);

    // Método para buscar los turnos de un médico dentro de un rango de fechas
    // (usado para calcular los horarios libres / slots disponibles).
    List<Turno> findByMedicoIdAndFechaBetween(Long medicoId, LocalDate desde, LocalDate hasta);

    // Método para filtrar turnos por paciente.
    List<Turno> findByPacienteId(Long pacienteId);

    // Método para el recordatorio de turno para dentro de 72hs.
    List<Turno> findByFechaAndEstadoTurno(LocalDate fecha, EstadoTurno estadoTurno);

    // Método para el recordatorio de turno para hoy.
    List<Turno> findByFecha(LocalDate fecha);

    // Turnos de una fecha en alguno de los estados dados (recordatorios: PENDIENTE + CONFIRMADO).
    List<Turno> findByFechaAndEstadoTurnoIn(LocalDate fecha, Collection<EstadoTurno> estados);

    // Turnos vencidos en alguno de los estados dados: candidatos a no-show (PENDIENTE + CONFIRMADO).
    List<Turno> findByFechaBeforeAndEstadoTurnoIn(LocalDate fecha, Collection<EstadoTurno> estados);

    // Turnos de un rango de fechas en un estado dado (liberación de no confirmados: PENDIENTE).
    List<Turno> findByFechaBetweenAndEstadoTurno(LocalDate desde, LocalDate hasta, EstadoTurno estadoTurno);

    // Método para evitar el solapamiento de turnos.
    boolean existsByMedicoIdAndFechaAndHoraAndEstadoTurnoNot(
            Long medicoId, LocalDate fecha, LocalTime hora, EstadoTurno estadoTurno);

    // Método para buscar turno por ID con el Pago asociado (para la pasarela de pagos).
    @Query("SELECT t FROM Turno t LEFT JOIN FETCH t.pago WHERE t.id = :id")
    Optional<Turno> findByIdConPago(@Param("id") Long id);

    // Turno al que pertenece un pago (para llegar al paciente y emitir el comprobante).
    Optional<Turno> findByPagoId(Long pagoId);

    // Tasa de ausentismo = ausentes / (atendidos + ausentes). Solo cuenta turnos
    // con desenlace real (FINALIZADO o AUSENTE); ignora pendientes/confirmados/cancelados.
    @Query("SELECT CASE WHEN SUM(CASE WHEN t.estadoTurno IN (com.pulsesync.enums.EstadoTurno.AUSENTE, com.pulsesync.enums.EstadoTurno.FINALIZADO) THEN 1.0 ELSE 0.0 END) = 0 "
            + "THEN 0.0 ELSE (SUM(CASE WHEN t.estadoTurno = com.pulsesync.enums.EstadoTurno.AUSENTE THEN 1.0 ELSE 0.0 END) * 100.0) "
            + "/ SUM(CASE WHEN t.estadoTurno IN (com.pulsesync.enums.EstadoTurno.AUSENTE, com.pulsesync.enums.EstadoTurno.FINALIZADO) THEN 1.0 ELSE 0.0 END) END "
            + "FROM Turno t WHERE t.fecha BETWEEN :desde AND :hasta")
    Double calcularTasaAusentismo(@Param("desde") LocalDate desde,
                                  @Param("hasta") LocalDate hasta);

    // Método para calcular los profesionales más demandados de la clínica (para las métricas).
    @Query("SELECT t.medico, COUNT(t) FROM Turno t GROUP BY t.medico ORDER BY COUNT(t) DESC")
    List<Object[]> findProfesionalesMasDemandados(Pageable pageable);

    // KPI dashboard: cantidad de turnos por día en un rango. Devuelve [LocalDate, Long].
    @Query("SELECT t.fecha, COUNT(t) FROM Turno t WHERE t.fecha BETWEEN :desde AND :hasta " +
            "GROUP BY t.fecha ORDER BY t.fecha")
    List<Object[]> contarTurnosPorDia(@Param("desde") LocalDate desde,
                                      @Param("hasta") LocalDate hasta);

    // KPI dashboard: cantidad de turnos por especialidad médica. Devuelve [String, Long].
    @Query("SELECT t.medico.especializacion, COUNT(t) FROM Turno t WHERE t.fecha BETWEEN :desde AND :hasta " +
            "GROUP BY t.medico.especializacion ORDER BY COUNT(t) DESC")
    List<Object[]> contarTurnosPorEspecialidad(@Param("desde") LocalDate desde,
                                               @Param("hasta") LocalDate hasta);

    // KPI dashboard: ingresos del período = suma de los pagos APROBADOS de turnos en el rango.
    @Query("SELECT COALESCE(SUM(t.pago.monto), 0) FROM Turno t WHERE t.fecha BETWEEN :desde AND :hasta " +
            "AND t.pago.estadoPago = com.pulsesync.enums.EstadoPago.APROBADO")
    BigDecimal calcularIngresos(@Param("desde") LocalDate desde,
                                @Param("hasta") LocalDate hasta);

    // KPI dashboard: cantidad de turnos por hora del día (0-23). Nativa por usar EXTRACT.
    // Devuelve [hora (numérico), cantidad (Long)].
    @Query(value = "SELECT EXTRACT(HOUR FROM hora) AS hora_dia, COUNT(*) AS cantidad FROM turno " +
            "WHERE fecha BETWEEN :desde AND :hasta GROUP BY EXTRACT(HOUR FROM hora) ORDER BY hora_dia",
            nativeQuery = true)
    List<Object[]> contarPicosHorarios(@Param("desde") LocalDate desde,
                                       @Param("hasta") LocalDate hasta);
}
