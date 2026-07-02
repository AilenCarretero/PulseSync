package com.pulsesync.controller;

import java.util.List;

import com.pulsesync.dto.EstudioDTO;
import com.pulsesync.dto.HistoriaClinicaDTO;
import com.pulsesync.dto.InformeDTO;
import com.pulsesync.service.AuditoriaService;
import com.pulsesync.service.HistoriaClinicaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Endpoints REST de la historia clínica y sus estudios e informes. El acceso
 * está restringido: el personal clínico ve cualquier historia y cada paciente
 * solo la propia; las lecturas de historia quedan registradas en auditoría.
 */
@RestController
@RequestMapping("/api/v1/historias-clinicas")
@RequiredArgsConstructor
public class HistoriaClinicaController {

    private final HistoriaClinicaService historiaClinicaService;
    private final AuditoriaService auditoriaService;

    // La historia clínica se crea asociada a un paciente.
    @PreAuthorize("hasAnyRole('ADMIN','MEDICO')")
    @PostMapping("/paciente/{pacienteId}")
    public ResponseEntity<HistoriaClinicaDTO> crearParaPaciente(@PathVariable Long pacienteId,
                                                                @Valid @RequestBody HistoriaClinicaDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(historiaClinicaService.crearParaPaciente(pacienteId, dto));
    }

    // El médico y el admin ven cualquier historia, mientras que el paciente solo ve su propia historia clínica.
    @PreAuthorize("hasAnyRole('ADMIN','MEDICO') or @authz.esPropietarioHistoria(#id)")
    @GetMapping("/{id}")
    public ResponseEntity<HistoriaClinicaDTO> buscarPorId(@PathVariable Long id) {
        HistoriaClinicaDTO historia = historiaClinicaService.buscarPorId(id);
        auditoriaService.registrar("ACCESO_HISTORIA_CLINICA", "HistoriaClinica", id);
        return ResponseEntity.ok(historia);
    }

    // El listado completo de historias solo para personal clínico.
    @PreAuthorize("hasAnyRole('ADMIN','MEDICO')")
    @GetMapping
    public ResponseEntity<List<HistoriaClinicaDTO>> listar() {
        return ResponseEntity.ok(historiaClinicaService.listar());
    }

    @PreAuthorize("hasAnyRole('ADMIN','MEDICO')")
    @PutMapping("/{id}")
    public ResponseEntity<HistoriaClinicaDTO> actualizar(@PathVariable Long id, @Valid @RequestBody HistoriaClinicaDTO dto) {
        return ResponseEntity.ok(historiaClinicaService.actualizar(id, dto));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        historiaClinicaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // Obtener la historia clínica de un paciente.
    @PreAuthorize("hasAnyRole('ADMIN','MEDICO') or @authz.esPropietarioPaciente(#pacienteId)")
    @GetMapping("/paciente/{pacienteId}")
    public ResponseEntity<HistoriaClinicaDTO> buscarPorPaciente(@PathVariable Long pacienteId) {
        HistoriaClinicaDTO historia = historiaClinicaService.buscarPorPaciente(pacienteId);
        auditoriaService.registrar("ACCESO_HISTORIA_CLINICA", "Paciente", pacienteId);
        return ResponseEntity.ok(historia);
    }

    // Listar los estudios contenidos en una historia clínica (del más reciente al más antiguo)
    @PreAuthorize("hasAnyRole('ADMIN','MEDICO') or @authz.esPropietarioHistoria(#id)")
    @GetMapping("/{id}/estudios")
    public ResponseEntity<List<EstudioDTO>> listarEstudios(@PathVariable Long id) {
        return ResponseEntity.ok(historiaClinicaService.listarEstudios(id));
    }

    // Listar los informes contenidos en una historia clínica (del más reciente al más antiguo)
    @PreAuthorize("hasAnyRole('ADMIN','MEDICO') or @authz.esPropietarioHistoria(#id)")
    @GetMapping("/{id}/informes")
    public ResponseEntity<List<InformeDTO>> listarInformes(@PathVariable Long id) {
        return ResponseEntity.ok(historiaClinicaService.listarInformes(id));
    }
}
