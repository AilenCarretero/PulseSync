package com.pulsesync.service;

import java.util.List;

import com.pulsesync.dto.EstudioDTO;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

/**
 * Contrato para crear, consultar y eliminar estudios, vincularlos con un
 * informe y gestionar el archivo PDF asociado (subida y descarga).
 */
public interface EstudioService {

    EstudioDTO crearParaHistoria(Long historiaClinicaId, EstudioDTO dto);

    EstudioDTO actualizar(Long id, EstudioDTO dto);

    EstudioDTO buscarPorId(Long id);

    void eliminar(Long id);

    // Método para listar los estudios desde el más reciente al más antiguo.
    List<EstudioDTO> listarRecientes();

    // Método que vincula el estudio con el informe.
    EstudioDTO vincularInforme(Long estudioId, Long informeId);

    // Guarda (o reemplaza) el archivo PDF de un estudio y devuelve el estudio actualizado.
    EstudioDTO guardarArchivo(Long estudioId, MultipartFile archivo);

    // Devuelve el archivo PDF de un estudio para su descarga.
    Resource obtenerArchivo(Long estudioId);
}
