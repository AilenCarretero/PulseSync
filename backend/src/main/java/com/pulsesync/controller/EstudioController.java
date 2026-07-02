package com.pulsesync.controller;

import java.util.List;

import com.pulsesync.dto.EstudioDTO;
import com.pulsesync.service.AuditoriaService;
import com.pulsesync.service.EstudioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * Endpoints REST de estudios cardiológicos: ABM dentro de una historia clínica,
 * vínculo con su informe y carga/descarga del archivo PDF. La subida queda para
 * el personal clínico y las descargas se registran en auditoría.
 */
@RestController
@RequestMapping("/api/v1/estudios")
@RequiredArgsConstructor
public class EstudioController {

    private final EstudioService estudioService;
    private final AuditoriaService auditoriaService;

    @PostMapping("/historia/{historiaClinicaId}")
    public ResponseEntity<EstudioDTO> crearParaHistoria(@PathVariable Long historiaClinicaId, @Valid @RequestBody EstudioDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(estudioService.crearParaHistoria(historiaClinicaId, dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EstudioDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(estudioService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EstudioDTO> actualizar(@PathVariable Long id, @Valid @RequestBody EstudioDTO dto) {
        return ResponseEntity.ok(estudioService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        estudioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // Listado del más reciente al más antiguo
    @GetMapping("/recientes")
    public ResponseEntity<List<EstudioDTO>> listarRecientes() {
        return ResponseEntity.ok(estudioService.listarRecientes());
    }

    // Vincula un estudio con su informe (relación bidireccional)
    @PutMapping("/{estudioId}/informe/{informeId}")
    public ResponseEntity<EstudioDTO> vincularInforme(@PathVariable Long estudioId, @PathVariable Long informeId) {
        return ResponseEntity.ok(estudioService.vincularInforme(estudioId, informeId));
    }

    // Sube (o reemplaza) el archivo PDF del estudio.
    @PreAuthorize("hasAnyRole('ADMIN','MEDICO')")
    @PostMapping(value = "/{id}/archivo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<EstudioDTO> subirArchivo(@PathVariable Long id, @RequestParam("archivo") MultipartFile archivo) {
        return ResponseEntity.ok(estudioService.guardarArchivo(id, archivo));
    }

    // Descarga el archivo PDF del estudio (inline en el navegador).
    @PreAuthorize("hasAnyRole('ADMIN','MEDICO') or @authz.esPropietarioEstudio(#id)")
    @GetMapping("/{id}/archivo")
    public ResponseEntity<Resource> descargarArchivo(@PathVariable Long id) {
        Resource archivo = estudioService.obtenerArchivo(id);
        auditoriaService.registrar("DESCARGA_ESTUDIO", "Estudio", id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"estudio-" + id + ".pdf\"")
                .body(archivo);
    }
}
