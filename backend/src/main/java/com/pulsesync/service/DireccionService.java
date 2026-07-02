package com.pulsesync.service;

import java.util.List;

import com.pulsesync.dto.DireccionDTO;

/**
 * Contrato del ABM de domicilios reutilizables (de personas y centros médicos).
 */
public interface DireccionService {

    DireccionDTO crear(DireccionDTO dto);

    DireccionDTO actualizar(Long id, DireccionDTO dto);

    DireccionDTO buscarPorId(Long id);

    List<DireccionDTO> listar();

    void eliminar(Long id);
}
