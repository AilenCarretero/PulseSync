package com.pulsesync.service;

import java.util.List;

import com.pulsesync.dto.InformeDTO;

/**
 * Contrato para crear, consultar y eliminar informes médicos. El alta requiere
 * la historia clínica de destino, ya que el informe vive dentro de ella.
 */
public interface InformeService {

    InformeDTO crearParaHistoria(Long historiaClinicaId, InformeDTO dto);

    InformeDTO actualizar(Long id, InformeDTO dto);

    InformeDTO buscarPorId(Long id);

    void eliminar(Long id);

    // Método para listar los informes desde el más reciente al más antiguo.
    List<InformeDTO> listarRecientes();
}
