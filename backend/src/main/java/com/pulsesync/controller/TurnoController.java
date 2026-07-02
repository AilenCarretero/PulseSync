package com.pulsesync.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.pulsesync.dto.PicoHorarioDTO;
import com.pulsesync.dto.ProfesionalDemandadoDTO;
import com.pulsesync.dto.TurnoDTO;
import com.pulsesync.dto.TurnosPorDiaDTO;
import com.pulsesync.dto.TurnosPorEspecialidadDTO;
import com.pulsesync.service.TurnoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Endpoints REST del módulo de turnos: ABM, agendado con validación de
 * disponibilidad, confirmación y cancelación (regla de 72 hs), consultas para
 * recordatorios y los KPIs del dashboard (ausentismo, ingresos, picos
 * horarios, demanda por profesional y especialidad).
 */
@RestController
@RequestMapping("/api/v1/turnos")
@RequiredArgsConstructor
public class TurnoController {

    private final TurnoService turnoService;

    @PostMapping
    public ResponseEntity<TurnoDTO> crear(@Valid @RequestBody TurnoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(turnoService.crear(dto));
    }

    // El médico y el admin ven cualquier turno, el paciente solo ve sus turnos.
    @PreAuthorize("hasAnyRole('ADMIN','MEDICO') or @authz.esPropietarioTurno(#id)")
    @GetMapping("/{id}")
    public ResponseEntity<TurnoDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(turnoService.buscarPorId(id));
    }

    @GetMapping
    public ResponseEntity<List<TurnoDTO>> listar() {
        return ResponseEntity.ok(turnoService.listar());
    }

    @PutMapping("/{id}")
    public ResponseEntity<TurnoDTO> actualizar(@PathVariable Long id, @Valid @RequestBody TurnoDTO dto) {
        return ResponseEntity.ok(turnoService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        turnoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // Agenda un turno validando la disponibilidad del médico
    @PostMapping("/agendar")
    public ResponseEntity<TurnoDTO> agendar(@Valid @RequestBody TurnoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(turnoService.agendar(dto));
    }

    // Confirma un turno PENDIENTE (admin al cobrar, o el propio paciente al reservar).
    @PreAuthorize("hasAnyRole('ADMIN','MEDICO') or @authz.esPropietarioTurno(#id)")
    @PatchMapping("/{id}/confirmar")
    public ResponseEntity<TurnoDTO> confirmar(@PathVariable Long id) {
        return ResponseEntity.ok(turnoService.confirmar(id));
    }

    // Cancelación un turno aplicando la regla de las 72hs.
    // Puede cancelar el ADMIN o el propio paciente dueño del turno.
    @PreAuthorize("hasRole('ADMIN') or @authz.esPropietarioTurno(#id)")
    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<TurnoDTO> cancelar(@PathVariable Long id) {
        return ResponseEntity.ok(turnoService.cancelar(id));
    }

    @GetMapping("/por-fechas")
    public ResponseEntity<List<TurnoDTO>> buscarPorRangoDeFechas(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(turnoService.buscarPorRangoDeFechas(desde, hasta));
    }

    // El médico y el admin ven cualquier turno, el paciente solo ve sus turnos.
    @PreAuthorize("hasAnyRole('ADMIN','MEDICO') or @authz.esPropietarioPaciente(#pacienteId)")
    @GetMapping("/por-paciente/{pacienteId}")
    public ResponseEntity<List<TurnoDTO>> listarPorPaciente(@PathVariable Long pacienteId) {
        return ResponseEntity.ok(turnoService.listarPorPaciente(pacienteId));
    }

    // Turnos a 72hs (para recordatorios).
    @GetMapping("/recordatorios/72hs")
    public ResponseEntity<List<TurnoDTO>> turnosParaRecordatorio72hs() {
        return ResponseEntity.ok(turnoService.obtenerTurnosParaRecordatorio72hs());
    }

    // Turnos del día corriente (para recordatorios).
    @GetMapping("/recordatorios/hoy")
    public ResponseEntity<List<TurnoDTO>> turnosDelDia() {
        return ResponseEntity.ok(turnoService.obtenerTurnosDelDia());
    }

    // Vincula un pago al turno (pasarela de pagos).
    @PutMapping("/{turnoId}/pago/{pagoId}")
    public ResponseEntity<TurnoDTO> vincularPago(@PathVariable Long turnoId, @PathVariable Long pagoId) {
        return ResponseEntity.ok(turnoService.vincularPago(turnoId, pagoId));
    }

    // Tasa de ausentismo (%) en un rango de fechas.
    @GetMapping("/ausentismo")
    public ResponseEntity<Double> calcularTasaAusentismo(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(turnoService.calcularTasaAusentismo(desde, hasta));
    }

    // Ranking de profesionales más demandados.
    @GetMapping("/profesionales-demandados")
    public ResponseEntity<List<ProfesionalDemandadoDTO>> profesionalesMasDemandados(
            @RequestParam(defaultValue = "5") int top) {
        return ResponseEntity.ok(turnoService.obtenerProfesionalesMasDemandados(top));
    }

    // KPI dashboard: cantidad de turnos por día en un rango.
    @GetMapping("/turnos-por-dia")
    public ResponseEntity<List<TurnosPorDiaDTO>> turnosPorDia(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(turnoService.obtenerTurnosPorDia(desde, hasta));
    }

    // KPI dashboard: cantidad de turnos por especialidad médica.
    @GetMapping("/turnos-por-especialidad")
    public ResponseEntity<List<TurnosPorEspecialidadDTO>> turnosPorEspecialidad(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(turnoService.obtenerTurnosPorEspecialidad(desde, hasta));
    }

    // KPI dashboard: ingresos del período (suma de pagos aprobados).
    @GetMapping("/ingresos")
    public ResponseEntity<BigDecimal> ingresos(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(turnoService.calcularIngresos(desde, hasta));
    }

    // KPI dashboard: cantidad de turnos por hora del día (picos horarios).
    @GetMapping("/picos-horarios")
    public ResponseEntity<List<PicoHorarioDTO>> picosHorarios(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(turnoService.obtenerPicosHorarios(desde, hasta));
    }
}
