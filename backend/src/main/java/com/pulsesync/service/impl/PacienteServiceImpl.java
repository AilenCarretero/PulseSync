package com.pulsesync.service.impl;

import java.time.LocalDate;
import java.util.List;

import com.pulsesync.dto.PacienteDTO;
import com.pulsesync.entity.HistoriaClinica;
import com.pulsesync.exception.RecursoNoEncontradoException;
import com.pulsesync.mapper.PacienteMapper;
import com.pulsesync.entity.Paciente;
import com.pulsesync.repository.DireccionRepository;
import com.pulsesync.repository.HistoriaClinicaRepository;
import com.pulsesync.repository.PacienteRepository;
import com.pulsesync.repository.UsuarioRepository;
import com.pulsesync.service.PacienteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación de {@link PacienteService}. Maneja el ABM del paciente y la
 * baja con <em>soft delete</em> de su historia clínica: cuando se elimina al
 * paciente, su historia queda inactiva por {@value #ANIOS_RETENCION_HISTORIA}
 * años (Ley 26.529) y solo después puede purgarse definitivamente.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class PacienteServiceImpl implements PacienteService {

    /**
     * Plazo mínimo de conservación de la historia clínica tras la baja del
     * paciente, según la Ley Nacional 26.529 (art. 18): diez (10) años desde
     * el último acto médico documentado. Pasado ese plazo, el registro queda
     * habilitado para purga definitiva.
     */
    private static final int ANIOS_RETENCION_HISTORIA = 10;

    private final PacienteRepository pacienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final DireccionRepository direccionRepository;
    private final HistoriaClinicaRepository historiaClinicaRepository;
    private final PacienteMapper pacienteMapper;

    @Override
    public PacienteDTO crear(PacienteDTO dto) {
        Paciente paciente = pacienteMapper.toEntity(dto);
        asignarRelaciones(paciente, dto);
        return pacienteMapper.toDTO(pacienteRepository.save(paciente));
    }

    @Override
    public PacienteDTO actualizar(Long id, PacienteDTO dto) {
        Paciente paciente = buscarEntidad(id);
        pacienteMapper.copiarDatos(paciente, dto);
        asignarRelaciones(paciente, dto);
        return pacienteMapper.toDTO(pacienteRepository.save(paciente));
    }

    @Override
    @Transactional(readOnly = true)
    public PacienteDTO buscarPorId(Long id) {
        return pacienteMapper.toDTO(buscarEntidad(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PacienteDTO> listar() {
        // Solo pacientes con historia clínica activa: los dados de baja quedan
        // ocultos de la operativa habitual durante el plazo de retención.
        return pacienteRepository.findAll().stream()
                .filter(p -> p.getHistoriaClinica() == null || p.getHistoriaClinica().isActiva())
                .map(pacienteMapper::toDTO)
                .toList();
    }

    /**
     * Baja del paciente con soft delete de su historia clínica.
     *
     * <p>De acuerdo con la Ley 26.529 (art. 18), la historia clínica debe
     * conservarse por al menos {@value #ANIOS_RETENCION_HISTORIA} años después
     * de la baja. En lugar de un borrado físico marcamos la historia como
     * inactiva y registramos la fecha de baja. Una tarea periódica
     * ({@link #purgarHistoriasVencidas()}) se encarga del borrado definitivo
     * una vez transcurrido el plazo.
     */
    @Override
    public void eliminar(Long id) {
        Paciente paciente = pacienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un Paciente con id " + id));

        HistoriaClinica historia = paciente.getHistoriaClinica();
        if (historia != null && historia.isActiva()) {
            historia.setActiva(false);
            historia.setFechaInactivacion(LocalDate.now());
            historiaClinicaRepository.save(historia);
            log.info("[PacienteService] Soft delete aplicado a paciente id={} y su historia clínica id={} (Ley 26.529, retención {} años).",
                    id, historia.getId(), ANIOS_RETENCION_HISTORIA);
        } else {
            log.info("[PacienteService] Paciente id={} sin historia clínica activa: no se aplica retención.", id);
        }
    }

    /**
     * Purga definitiva de las historias clínicas que ya superaron el plazo
     * legal de retención de {@value #ANIOS_RETENCION_HISTORIA} años desde su
     * baja. Pensada para ejecutarse desde un job programado.
     *
     * @return cantidad de pacientes (y sus historias) borrados.
     */
    public int purgarHistoriasVencidas() {
        LocalDate limite = LocalDate.now().minusYears(ANIOS_RETENCION_HISTORIA);
        List<Paciente> vencidos = pacienteRepository.findAll().stream()
                .filter(p -> {
                    HistoriaClinica h = p.getHistoriaClinica();
                    return h != null
                            && !h.isActiva()
                            && h.getFechaInactivacion() != null
                            && !h.getFechaInactivacion().isAfter(limite);
                })
                .toList();

        for (Paciente p : vencidos) {
            pacienteRepository.deleteById(p.getId());
            log.info("[PacienteService] Purga definitiva del paciente id={} (historia clínica vencida hace > {} años).",
                    p.getId(), ANIOS_RETENCION_HISTORIA);
        }
        return vencidos.size();
    }

    private void asignarRelaciones(Paciente paciente, PacienteDTO dto) {
        if (dto.getUsuarioId() != null) {
            paciente.setUsuario(usuarioRepository.findById(dto.getUsuarioId())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "No existe un Usuario con id " + dto.getUsuarioId())));
        }
        if (dto.getDireccionId() != null) {
            paciente.setDireccion(direccionRepository.findById(dto.getDireccionId())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "No existe una Direccion con id " + dto.getDireccionId())));
        }
        if (dto.getHistoriaClinicaId() != null) {
            paciente.setHistoriaClinica(historiaClinicaRepository.findById(dto.getHistoriaClinicaId())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "No existe una HistoriaClinica con id " + dto.getHistoriaClinicaId())));
        }
    }

    private Paciente buscarEntidad(Long id) {
        return pacienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un Paciente con id " + id));
    }
}
