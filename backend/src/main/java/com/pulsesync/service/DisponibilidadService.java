package com.pulsesync.service;

import java.time.LocalDate;
import java.util.List;

import com.pulsesync.dto.DisponibilidadDTO;
import com.pulsesync.dto.SlotDisponibleDTO;
import com.pulsesync.enums.DiaSemana;

/**
 * Contrato para administrar la disponibilidad semanal de los médicos y para
 * calcular, a partir de ella, los cupos libres ({@link SlotDisponibleDTO}) que
 * el paciente puede reservar.
 */
public interface DisponibilidadService {

    DisponibilidadDTO crearParaMedico(Long medicoId, DisponibilidadDTO dto);

    DisponibilidadDTO actualizar(Long id, DisponibilidadDTO dto);

    DisponibilidadDTO buscarPorId(Long id);

    List<DisponibilidadDTO> listarPorMedico(Long medicoId);

    void eliminar(Long id);

    // Método para validar si un médico atiende en un día de la semana en concreto.
    boolean medicoAtiendeElDia(Long medicoId, DiaSemana diaSemana);

    // Devuelve los horarios libres de un médico entre dos fechas (inclusive):
    // expande la disponibilidad activa en slots de su duración y descarta los ya
    // ocupados por turnos no cancelados y los que ya pasaron.
    List<SlotDisponibleDTO> obtenerSlotsDisponibles(Long medicoId, LocalDate desde, LocalDate hasta);
}
