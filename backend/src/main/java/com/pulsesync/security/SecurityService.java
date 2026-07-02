package com.pulsesync.security;

import com.pulsesync.repository.PacienteRepository;
import com.pulsesync.repository.TurnoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lógica de autorización a nivel de recurso (ownership), invocable desde las
 * anotaciones @PreAuthorize de los controladores como {@code @authz.metodo(...)}.
 *
 * Sirve para reglas del estilo: "un PACIENTE solo puede ver/editar SUS propios
 * datos", combinándose con los roles ADMIN/MEDICO que tienen acceso amplio.
 */
@Component("authz")
@RequiredArgsConstructor
public class SecurityService {

    private final PacienteRepository pacienteRepository;
    private final TurnoRepository turnoRepository;

    /** Id del usuario autenticado, o null si no hay sesión válida. */
    private Long currentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UsuarioDetails details)) {
            return null;
        }
        return details.getId();
    }

    /** True si el paciente indicado pertenece al usuario autenticado. */
    @Transactional(readOnly = true)
    public boolean esPropietarioPaciente(Long pacienteId) {
        Long uid = currentUserId();
        if (uid == null || pacienteId == null) {
            return false;
        }
        return pacienteRepository.findById(pacienteId)
                .map(p -> p.getUsuario() != null && uid.equals(p.getUsuario().getId()))
                .orElse(false);
    }

    /** True si la historia clínica indicada pertenece al usuario autenticado. */
    @Transactional(readOnly = true)
    public boolean esPropietarioHistoria(Long historiaClinicaId) {
        Long uid = currentUserId();
        if (uid == null || historiaClinicaId == null) {
            return false;
        }
        return pacienteRepository.findByHistoriaClinicaId(historiaClinicaId)
                .map(p -> p.getUsuario() != null && uid.equals(p.getUsuario().getId()))
                .orElse(false);
    }

    /** True si el estudio indicado pertenece (vía historia clínica) al usuario autenticado. */
    @Transactional(readOnly = true)
    public boolean esPropietarioEstudio(Long estudioId) {
        Long uid = currentUserId();
        if (uid == null || estudioId == null) {
            return false;
        }
        return pacienteRepository.findByHistoriaClinica_Estudios_Id(estudioId)
                .map(p -> p.getUsuario() != null && uid.equals(p.getUsuario().getId()))
                .orElse(false);
    }

    /** True si el turno indicado pertenece (vía su paciente) al usuario autenticado. */
    @Transactional(readOnly = true)
    public boolean esPropietarioTurno(Long turnoId) {
        Long uid = currentUserId();
        if (uid == null || turnoId == null) {
            return false;
        }
        return turnoRepository.findById(turnoId)
                .map(t -> t.getPaciente() != null
                        && t.getPaciente().getUsuario() != null
                        && uid.equals(t.getPaciente().getUsuario().getId()))
                .orElse(false);
    }
}
