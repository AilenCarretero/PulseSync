package com.pulsesync.config;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import com.pulsesync.dto.*;
import com.pulsesync.enums.*;
import com.pulsesync.repository.UsuarioRepository;
import com.pulsesync.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Carga un juego de datos de ejemplo (centro médico, usuarios, médicos con su
 * disponibilidad, pacientes, historias clínicas, estudios, informes y turnos)
 * la primera vez que se arranca con la base vacía. Sirve para desarrollo y
 * demos; se desactiva en el perfil {@code test}.
 */
@Slf4j
@Component
@Profile("!test")
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

        private final UsuarioRepository usuarioRepository;
        private final UsuarioService usuarioService;
        private final DireccionService direccionService;
        private final CentroMedicoService centroMedicoService;
        private final MedicoService medicoService;
        private final DisponibilidadService disponibilidadService;
        private final PacienteService pacienteService;
        private final HistoriaClinicaService historiaClinicaService;
        private final EstudioService estudioService;
        private final InformeService informeService;
        private final TurnoService turnoService;

        // Solo siembra si la tabla de usuarios está vacía; así no duplica datos en reinicios.
        @Override
        public void run(String... args) {
        if (usuarioRepository.count() > 0) {
                log.info("[DataSeeder] La base ya contiene usuarios. No se cargan datos de ejemplo.");
                return;
        }

        log.info("[DataSeeder] Base vacía: cargando datos de ejemplo para PulseSync...");

        // Creación de un centro médico de ejemplo, con su dirección asociada.
        Long direccionCentroMedicoID = crearDireccion(
                "Av. San Martín",
                "1234", 
                "Ciudad de Mendoza", 
                "Mendoza");

        Long centroId = crearCentro(
                "Latidos Cuyano",
                "Centro Medoico Latidos Cuyano S.A.",
                "+54 261 111 1111", 
                "latidoscuyanos@pulsesync.com",
                LocalTime.of(8, 0), 
                LocalTime.of(21, 0), 
                direccionCentroMedicoID);

        // Creación de un usuario con poderes administratrivos.
        crearUsuario("admin@pulsesync.com", 
        "admin123", 
        Rol.ADMIN);

        // Creación de médicos de ejemplo, con sus disponibilidades y asignación al centro.
        // Medico 1: Marta Gómez
        Long cardiologo = crearMedico(
                "Raquel", 
                "Maldonado", 
                "11111111", 
                Genero.FEMENINO,
                LocalDate.of(1973, 6, 12), 
                "MP-1001", 
                "Cardiología Clínica",
                "raquelmaldonado@pulsesync.com", 
                "medico123", 
                centroId,
                List.of(DiaSemana.LUNES, DiaSemana.MARTES, DiaSemana.MIERCOLES, DiaSemana.JUEVES, DiaSemana.VIERNES),
                LocalTime.of(8, 0), 
                LocalTime.of(14, 0), 
                30);

        Long radiologo = crearMedico(
                "Alejandro", 
                "Diaz", 
                "11111112", 
                Genero.MASCULINO,
                LocalDate.of(1995, 3, 25), 
                "MP-1002", 
                "Radiología",
                "alejandrodiaz@pulsesync.com", 
                "medico123", 
                centroId,
                List.of(DiaSemana.LUNES, DiaSemana.MIERCOLES, DiaSemana.VIERNES),
                LocalTime.of(8, 0), 
                LocalTime.of(12, 0), 
                30);

        Long bioquimico = crearMedico(
                "Esther", 
                "Medina", 
                "11111113", 
                Genero.FEMENINO,
                LocalDate.of(1989, 12, 8), 
                "MP-1003", 
                "Bioquímica",
                "esthermedina@pulsesync.com", 
                "medico123", 
                centroId,
                List.of(DiaSemana.LUNES, DiaSemana.MARTES, DiaSemana.MIERCOLES, DiaSemana.JUEVES, DiaSemana.VIERNES),
                LocalTime.of(8, 0), 
                LocalTime.of(12, 0), 
                30);


        // Creación de pacientes de ejemplo, con sus historias clínicas, estudios e informes asociados.
        // Paciente 1: Emiliano Burgos
        Long paciente1 = crearPaciente(
                "Emiliano", 
                "Burgos", 
                "22222221", 
                Genero.MASCULINO,
                LocalDate.of(1996, 7, 14), 
                "emilianoburgos@example.com", 
                "paciente123",
                "Ninguna", 
                "Enalapril 10mg, Aspirina 100mg", 
                84.5, 
                1.75,
                "Paciente con hipertensión crónica controlada. Antecedentes familiares.");

        Long historial_paciente1 = crearHistoria(
                paciente1,
                "Paciente con hipertensión crónica controlada. Antecedentes familiares.");

        Long estudios_paciente1 = crearEstudio(
                historial_paciente1, 
                TipoEstudio.ELECTROCARDIOGRAMA,
                LocalDate.now().minusDays(40), 
                "Ritmo sinusal normal. 72 BPM.");

        Long informe_paciente1 = crearInforme(
                historial_paciente1,
                "Todo correcto. Se sugiere control en 6 meses.");

        vincular(estudios_paciente1, informe_paciente1);

        crearEstudio(
                historial_paciente1, 
                TipoEstudio.ANALISIS, 
                LocalDate.now().minusDays(58),
                "Laboratorio completo. Colesterol levemente elevado.");


        // Paciente 2: Elena Rodríguez
        Long paciente2 = crearPaciente(
                "Elena", 
                "Rodríguez", 
                "22222222", 
                Genero.FEMENINO,
                LocalDate.of(1985, 8, 22), 
                "elenarodriguez@example.com", 
                "paciente123",
                "Penicilina", 
                "Losartán 50mg", 
                68.0, 
                1.65,
                "Hipertensión leve en control periódico.");

        Long historial_paciente2 = crearHistoria(
                paciente2, "Control de hipertensión. Buena adherencia al tratamiento.");
                
        crearEstudio(historial_paciente2,
                TipoEstudio.MAPA,
                LocalDate.now().minusDays(15),
                "Monitoreo ambulatorio de presión arterial dentro de parámetros.");
    }

        // Helpers para crear entidades de ejemplo y devolver sus IDs, facilitando la creación de relaciones entre ellas.
        // Helper para crear una dirección y devolver su ID.
        private Long crearDireccion(String calle, String numero, String localidad, String provincia) {
                DireccionDTO dto = new DireccionDTO();
                dto.setCalle(calle);
                dto.setNumero(numero);
                dto.setLocalidad(localidad);
                dto.setProvincia(provincia);
                dto.setPais("Argentina");
                return direccionService.crear(dto).getId();
        }

        // Helper para crear un centro médico y devolver su ID.
        private Long crearCentro(String nombre, String razonSocial, String telefono, String email, LocalTime apertura, LocalTime cierre, Long direccionId) {
                CentroMedicoDTO dto = new CentroMedicoDTO();
                dto.setNombre(nombre);
                dto.setRazonSocial(razonSocial);
                dto.setTelefono(telefono);
                dto.setEmail(email);
                dto.setHorarioApertura(apertura);
                dto.setHorarioCierre(cierre);
                dto.setDireccionId(direccionId);
                return centroMedicoService.crear(dto).getId();
        }

        // Helper para crear un usuario y devolver su ID.
        private Long crearUsuario(String email, String password, Rol rol) {
                UsuarioDTO dto = new UsuarioDTO();
                dto.setEmail(email);
                dto.setPassword(password);
                dto.setRol(rol);
                return usuarioService.crear(dto).getId();
        }

        // Helper para crear un médico, sus disponibilidades y asignarlo a un centro, devolviendo su ID.
        private Long crearMedico(String nombre, String apellido, String dni, Genero genero, LocalDate fechaNac, String matricula, String especializacion, String email, String password, Long centroId, List<DiaSemana> dias, LocalTime horaInicio, LocalTime horaFin, int duracion) {
                Long usuarioId = crearUsuario(email, password, Rol.MEDICO);

                MedicoDTO dto = new MedicoDTO();
                dto.setNombre(nombre);
                dto.setApellido(apellido);
                dto.setDni(dni);
                dto.setGenero(genero);
                dto.setFechaNacimiento(fechaNac);
                dto.setMatricula(matricula);
                dto.setEspecializacion(especializacion);
                dto.setUsuarioId(usuarioId);
                Long medicoId = medicoService.crear(dto).getId();

                for (DiaSemana dia : dias) {
                        DisponibilidadDTO disp = new DisponibilidadDTO();
                        disp.setDiaSemana(dia);
                        disp.setHoraInicio(horaInicio);
                        disp.setHoraFin(horaFin);
                        disp.setDuracionTurno(duracion);
                        disp.setActivo(true);
                        disponibilidadService.crearParaMedico(medicoId, disp);
                }

                centroMedicoService.asignarMedico(centroId, medicoId);
                return medicoId;
                }

        // Helper para crear un paciente y devolver su ID.
        private Long crearPaciente(String nombre, String apellido, String dni, Genero genero, LocalDate fechaNac, String email, String password, String alergias, String medicacion, Double peso, Double altura, String observacionHistoria) {
                Long usuarioId = crearUsuario(email, password, Rol.PACIENTE);

                PacienteDTO dto = new PacienteDTO();
                dto.setNombre(nombre);
                dto.setApellido(apellido);
                dto.setDni(dni);
                dto.setGenero(genero);
                dto.setFechaNacimiento(fechaNac);
                dto.setAlergias(alergias);
                dto.setMedicacion(medicacion);
                dto.setPeso(peso);
                dto.setAltura(altura);
                dto.setUsuarioId(usuarioId);
                return pacienteService.crear(dto).getId();
        }

        // Helper para crear una historia clínica para un paciente y devolver su ID.
        private Long crearHistoria(Long pacienteId, String observacionGeneral) {
                HistoriaClinicaDTO dto = new HistoriaClinicaDTO();
                dto.setFechaCreacion(LocalDate.now().minusMonths(6));
                dto.setObservacionGeneral(observacionGeneral);
                return historiaClinicaService.crearParaPaciente(pacienteId, dto).getId();
        }

        // Helper para crear un estudio para una historia clínica y devolver su ID.
        private Long crearEstudio(Long historiaId, TipoEstudio tipo, LocalDate fecha, String observaciones) {
                EstudioDTO dto = new EstudioDTO();
                dto.setTipoEstudio(tipo);
                dto.setFechaEstudio(fecha);
                dto.setObservaciones(observaciones);
                dto.setFechaCreacion(LocalDateTime.now());
                return estudioService.crearParaHistoria(historiaId, dto).getId();
        }

        // Helper para crear un informe para una historia clínica y devolver su ID.
        private Long crearInforme(Long historiaId, String anotaciones) {
                InformeDTO dto = new InformeDTO();
                dto.setAnotaciones(anotaciones);
                dto.setFechaEmision(LocalDateTime.now().minusDays(38));
                return informeService.crearParaHistoria(historiaId, dto).getId();
        }

        // Helper para vincular un estudio con un informe, estableciendo la relación entre ambos.
        private void vincular(Long estudioId, Long informeId) {
                estudioService.vincularInforme(estudioId, informeId);
        }

        // Helper para crear un turno para un paciente y médico en un centro, con sus detalles, sin devolver ID.
        private void crearTurno(String descripcion, LocalDate fecha, LocalTime hora, EstadoTurno estado, TipoTurno tipo, int duracion, Long pacienteId, Long medicoId, Long centroId) {
                TurnoDTO dto = new TurnoDTO();
                dto.setDescripcion(descripcion);
                dto.setFecha(fecha);
                dto.setHora(hora);
                dto.setEstadoTurno(estado);
                dto.setTipoTurno(tipo);
                dto.setDuracionTurno(duracion);
                dto.setPacienteId(pacienteId);
                dto.setMedicoId(medicoId);
                dto.setCentroMedicoId(centroId);
                turnoService.crear(dto);
        }
}