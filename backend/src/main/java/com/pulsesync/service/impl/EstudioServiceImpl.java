package com.pulsesync.service.impl;

import java.util.List;

import com.pulsesync.dto.EstudioDTO;
import com.pulsesync.exception.RecursoNoEncontradoException;
import com.pulsesync.mapper.EstudioMapper;
import com.pulsesync.entity.Estudio;
import com.pulsesync.entity.HistoriaClinica;
import com.pulsesync.entity.Informe;
import com.pulsesync.entity.Turno;
import com.pulsesync.enums.TipoNotificacion;
import com.pulsesync.event.NotificacionTurnoPublisher;
import com.pulsesync.repository.EstudioRepository;
import com.pulsesync.repository.HistoriaClinicaRepository;
import com.pulsesync.repository.InformeRepository;
import com.pulsesync.repository.TurnoRepository;
import com.pulsesync.service.EstudioService;
import com.pulsesync.storage.AlmacenamientoEstudios;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * Implementación de {@link EstudioService}. Crea el estudio dentro de su
 * historia clínica, lo vincula opcionalmente con un informe y un turno y
 * delega el manejo del archivo PDF (alta, descarga, validación de tamaño) en
 * {@link AlmacenamientoEstudios}.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class EstudioServiceImpl implements EstudioService {

    /** Tamaño máximo permitido para el PDF de un estudio: 10 MB. */
    private static final long TAMANIO_MAXIMO_BYTES = 10L * 1024 * 1024;

    private final EstudioRepository estudioRepository;
    private final HistoriaClinicaRepository historiaClinicaRepository;
    private final TurnoRepository turnoRepository;
    private final InformeRepository informeRepository;
    private final EstudioMapper estudioMapper;
    private final AlmacenamientoEstudios almacenamientoEstudios;
    private final NotificacionTurnoPublisher notificacionPublisher;

    @Override
    public EstudioDTO crearParaHistoria(Long historiaClinicaId, EstudioDTO dto) {
        HistoriaClinica historiaClinica = historiaClinicaRepository.findById(historiaClinicaId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe una HistoriaClinica con id " + historiaClinicaId));
        Estudio estudio = estudioMapper.toEntity(dto);
        asignarRelaciones(estudio, dto);
        // La HistoriaClinica compone sus Estudios (cascade ALL): se persiste al guardar la historia
        historiaClinica.getEstudios().add(estudio);
        historiaClinicaRepository.save(historiaClinica);
        return estudioMapper.toDTO(estudio);
    }

    @Override
    public EstudioDTO actualizar(Long id, EstudioDTO dto) {
        Estudio estudio = buscarEntidad(id);
        estudioMapper.copiarDatos(estudio, dto);
        asignarRelaciones(estudio, dto);
        return estudioMapper.toDTO(estudioRepository.save(estudio));
    }

    @Override
    @Transactional(readOnly = true)
    public EstudioDTO buscarPorId(Long id) {
        return estudioMapper.toDTO(buscarEntidad(id));
    }

    @Override
    public void eliminar(Long id) {
        if (!estudioRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("No existe un Estudio con id " + id);
        }
        estudioRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EstudioDTO> listarRecientes() {
        return estudioRepository.findAllByOrderByFechaEstudioDesc().stream()
                .map(estudioMapper::toDTO)
                .toList();
    }

    @Override
    public EstudioDTO vincularInforme(Long estudioId, Long informeId) {
        Estudio estudio = buscarEntidad(estudioId);
        Informe informe = informeRepository.findById(informeId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un Informe con id " + informeId));
        // Lado dueño de la relación: Estudio. Se mantiene la coherencia en ambos lados.
        estudio.setInforme(informe);
        informe.setEstudio(estudio);
        EstudioDTO dto = estudioMapper.toDTO(estudioRepository.save(estudio));

        // El informe quedó disponible: si el estudio nació de un turno, avisamos al paciente.
        if (estudio.getTurno() != null) {
            notificacionPublisher.publicar(estudio.getTurno(), TipoNotificacion.RESULTADO_DISPONIBLE);
        }
        return dto;
    }

    @Override
    public EstudioDTO guardarArchivo(Long estudioId, MultipartFile archivo) {
        Estudio estudio = buscarEntidad(estudioId);
        validarArchivo(archivo);

        // Si ya tenía un archivo, se reemplaza y se borra el anterior.
        String anterior = estudio.getRutaEstudio();
        String nombreAlmacenado = almacenamientoEstudios.guardar(archivo, "estudio-" + estudioId);
        estudio.setRutaEstudio(nombreAlmacenado);
        EstudioDTO dto = estudioMapper.toDTO(estudioRepository.save(estudio));

        if (anterior != null && !anterior.isBlank()) {
            almacenamientoEstudios.eliminar(anterior);
        }
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public Resource obtenerArchivo(Long estudioId) {
        Estudio estudio = buscarEntidad(estudioId);
        if (estudio.getRutaEstudio() == null || estudio.getRutaEstudio().isBlank()) {
            throw new RecursoNoEncontradoException(
                    "El estudio " + estudioId + " no tiene un archivo asociado");
        }
        return almacenamientoEstudios.cargar(estudio.getRutaEstudio());
    }

    /** Valida que el archivo exista, sea un PDF y no supere el tamaño máximo. */
    private void validarArchivo(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new IllegalArgumentException("Debe adjuntar un archivo");
        }
        if (archivo.getSize() > TAMANIO_MAXIMO_BYTES) {
            throw new IllegalArgumentException("El archivo supera el máximo permitido de 10 MB");
        }
        if (!esPdf(archivo)) {
            throw new IllegalArgumentException("Solo se aceptan archivos PDF");
        }
    }

    private boolean esPdf(MultipartFile archivo) {
        String contentType = archivo.getContentType();
        boolean tipoOk = contentType != null && contentType.equalsIgnoreCase("application/pdf");
        String nombre = archivo.getOriginalFilename();
        boolean extensionOk = nombre != null && nombre.toLowerCase().endsWith(".pdf");
        return tipoOk || extensionOk;
    }

    private void asignarRelaciones(Estudio estudio, EstudioDTO dto) {
        if (dto.getTurnoId() != null) {
            Turno turno = turnoRepository.findById(dto.getTurnoId())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "No existe un Turno con id " + dto.getTurnoId()));
            estudio.setTurno(turno);
        }
        if (dto.getInformeId() != null) {
            Informe informe = informeRepository.findById(dto.getInformeId())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "No existe un Informe con id " + dto.getInformeId()));
            estudio.setInforme(informe);
            informe.setEstudio(estudio);
        }
    }

    private Estudio buscarEntidad(Long id) {
        return estudioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un Estudio con id " + id));
    }
}
