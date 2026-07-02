package com.pulsesync.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.pulsesync.dto.PicoHorarioDTO;
import com.pulsesync.dto.ProfesionalDemandadoDTO;
import com.pulsesync.dto.TurnoDTO;
import com.pulsesync.dto.TurnosPorDiaDTO;
import com.pulsesync.dto.TurnosPorEspecialidadDTO;

/**
 * Contrato del módulo de turnos: agendar, cancelar, listar, recordar y
 * calcular todas las estadísticas que alimentan el dashboard administrativo
 * (ausentismo, ingresos, ranking de profesionales, picos horarios, etc.).
 */
public interface TurnoService {

    TurnoDTO crear(TurnoDTO dto);

    TurnoDTO actualizar(Long id, TurnoDTO dto);

    TurnoDTO buscarPorId(Long id);

    List<TurnoDTO> listar();

    void eliminar(Long id);

    // Método para agendar un turno nuevo.
    TurnoDTO agendar(TurnoDTO dto);

    // Método para confirmar un turno PENDIENTE (p. ej. al recibir el pago en efectivo).
    TurnoDTO confirmar(Long turnoId);

    // Método para cancelar un turno dentro de las 72hs.
    TurnoDTO cancelar(Long turnoId);

    // Método para buscar turnos por el rango de fechas.
    List<TurnoDTO> buscarPorRangoDeFechas(LocalDate desde, LocalDate hasta);

    // Método para buscar turnos por paciente.
    List<TurnoDTO> listarPorPaciente(Long pacienteId);

    // Método para buscar los turnos dentro de 72hs para mandar recordatorio.
    List<TurnoDTO> obtenerTurnosParaRecordatorio72hs();

    // Método para obtener los turnos del día para el recordatorio.
    List<TurnoDTO> obtenerTurnosDelDia();

    // Método para vincular el pago con el turno.
    TurnoDTO vincularPago(Long turnoId, Long pagoId);

    // Método para calcular la tasa de ausentismo para las métricas.
    Double calcularTasaAusentismo(LocalDate desde, LocalDate hasta);

    // Método para calcular los profesionales más demandados para las métricas.
    List<ProfesionalDemandadoDTO> obtenerProfesionalesMasDemandados(int top);

    // KPI dashboard: cantidad de turnos por día en un rango.
    List<TurnosPorDiaDTO> obtenerTurnosPorDia(LocalDate desde, LocalDate hasta);

    // KPI dashboard: cantidad de turnos por especialidad médica en un rango.
    List<TurnosPorEspecialidadDTO> obtenerTurnosPorEspecialidad(LocalDate desde, LocalDate hasta);

    // KPI dashboard: ingresos (suma de pagos aprobados) del período.
    BigDecimal calcularIngresos(LocalDate desde, LocalDate hasta);

    // KPI dashboard: cantidad de turnos por hora del día (picos horarios) en un rango.
    List<PicoHorarioDTO> obtenerPicosHorarios(LocalDate desde, LocalDate hasta);
}
