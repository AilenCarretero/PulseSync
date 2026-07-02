package com.pulsesync.service.impl;

import java.time.LocalDateTime;
import java.util.List;

import com.pulsesync.dto.LogAuditoriaDTO;
import com.pulsesync.entity.LogAuditoria;
import com.pulsesync.repository.LogAuditoriaRepository;
import com.pulsesync.service.AuditoriaService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Implementación de {@link AuditoriaService}. Registra quién hizo qué, sobre
 * qué recurso y desde qué IP. Si el guardado falla, lo loguea y deja seguir
 * la operación principal: la auditoría nunca rompe el flujo del usuario.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuditoriaServiceImpl implements AuditoriaService {

    private final LogAuditoriaRepository logAuditoriaRepository;

    @Override
    @Transactional
    public void registrar(String accion, String recursoTipo, Long recursoId) {
        // La auditoría nunca debe interrumpir la acción del usuario: si algo falla, se loguea y sigue.
        try {
            LogAuditoria registro = new LogAuditoria();
            registro.setUsuarioEmail(emailActual());
            registro.setAccion(accion);
            registro.setRecursoTipo(recursoTipo);
            registro.setRecursoId(recursoId);
            registro.setIpOrigen(ipActual());
            registro.setTimestamp(LocalDateTime.now());
            logAuditoriaRepository.save(registro);
        } catch (Exception e) {
            log.warn("[Auditoria] No se pudo registrar la acción {} sobre {} {}: {}",
                    accion, recursoTipo, recursoId, e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<LogAuditoriaDTO> listarRecientes() {
        return logAuditoriaRepository.findAllByOrderByTimestampDesc().stream()
                .map(this::toDTO)
                .toList();
    }

    private String emailActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (auth != null && auth.getName() != null) ? auth.getName() : "anonimo";
    }

    private String ipActual() {
        try {
            ServletRequestAttributes attrs =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpServletRequest request = attrs.getRequest();
                String forwarded = request.getHeader("X-Forwarded-For");
                if (forwarded != null && !forwarded.isBlank()) {
                    return forwarded.split(",")[0].trim();
                }
                return request.getRemoteAddr();
            }
        } catch (Exception ignored) {
            // Sin contexto de request (p. ej. tarea async): se deja la IP en null.
        }
        return null;
    }

    private LogAuditoriaDTO toDTO(LogAuditoria log) {
        return new LogAuditoriaDTO(
                log.getId(),
                log.getUsuarioEmail(),
                log.getAccion(),
                log.getRecursoTipo(),
                log.getRecursoId(),
                log.getIpOrigen(),
                log.getTimestamp());
    }
}
