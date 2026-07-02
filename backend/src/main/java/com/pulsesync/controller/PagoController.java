package com.pulsesync.controller;

import java.util.List;

import com.pulsesync.dto.PagoDTO;
import com.pulsesync.enums.MetodoPago;
import com.pulsesync.service.PagoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Endpoints REST del ABM de pagos, incluida la creación del pago de un turno
 * con su tarifa vigente y la acreditación (aprobación) que dispara el
 * comprobante. La aprobación queda restringida al rol ADMIN.
 */
@RestController
@RequestMapping("/api/v1/pagos")
@RequiredArgsConstructor
public class PagoController {

    private final PagoService pagoService;

    @PostMapping
    public ResponseEntity<PagoDTO> crear(@Valid @RequestBody PagoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pagoService.crear(dto));
    }

    // Crea el pago de un turno con el monto de su tarifa vigente (lo usa la reserva).
    @PostMapping("/para-turno/{turnoId}")
    public ResponseEntity<PagoDTO> crearParaTurno(@PathVariable Long turnoId, @RequestParam MetodoPago metodo) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pagoService.crearParaTurno(turnoId, metodo));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PagoDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(pagoService.buscarPorId(id));
    }

    @GetMapping
    public ResponseEntity<List<PagoDTO>> listar() {
        return ResponseEntity.ok(pagoService.listar());
    }

    @PutMapping("/{id}")
    public ResponseEntity<PagoDTO> actualizar(@PathVariable Long id, @Valid @RequestBody PagoDTO dto) {
        return ResponseEntity.ok(pagoService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        pagoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // Acredita el pago (efectivo, transferencia, etc.) y dispara el comprobante. Solo ADMIN.
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/aprobar")
    public ResponseEntity<PagoDTO> aprobar(@PathVariable Long id) {
        return ResponseEntity.ok(pagoService.aprobar(id));
    }
}
