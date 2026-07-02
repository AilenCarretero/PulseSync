package com.pulsesync.event;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import com.pulsesync.entity.Medico;
import com.pulsesync.entity.Notificacion;
import com.pulsesync.entity.Paciente;
import com.pulsesync.entity.Pago;
import com.pulsesync.entity.Turno;
import com.pulsesync.enums.CanalNotificacion;
import com.pulsesync.enums.MetodoPago;
import com.pulsesync.enums.TipoNotificacion;

/**
 * Evento de dominio que viaja desde {@code TurnoServiceImpl} hasta el listener
 * que llama a n8n. Es un "snapshot" inmutable: se arma DENTRO de la transacción
 * (donde las relaciones LAZY todavía se pueden leer) y lleva ya resueltos todos
 * los datos que necesita el workflow, así el listener asincrónico no toca la base.
 *
 * <p>La forma del JSON serializado coincide con lo que espera el nodo "Construir
 * mensaje" del workflow de n8n (objeto con {@code paciente} y {@code medico}
 * anidados):</p>
 * <pre>
 * {
 *   "notificacionId": null,
 *   "tipo": "CONFIRMACION_TURNO",
 *   "canal": "EMAIL",
 *   "fechaHora": "2026-07-01 10:30",
 *   "paciente": { "nombre": "Ana Perez", "email": "ana@mail.com", "telefono": "+54..." },
 *   "medico":   { "nombre": "Dr. Lopez" }
 * }
 * </pre>
 */
public record TurnoNotificacionEvent(
        Long notificacionId,
        TipoNotificacion tipo,
        CanalNotificacion canal,
        Long turnoId,
        String fechaHora,
        PacienteInfo paciente,
        MedicoInfo medico,
        PagoInfo pago
) {

    private static final DateTimeFormatter FORMATO_FECHA_HORA =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /** Datos del paciente que necesita el mensaje. */
    public record PacienteInfo(String nombre, String email, String telefono) {}

    /** Datos del médico que necesita el mensaje. */
    public record MedicoInfo(String nombre) {}

    /** Datos del pago para el comprobante (null en las notificaciones que no son de pago). */
    public record PagoInfo(BigDecimal monto, MetodoPago metodo) {}

    /**
     * Arma el evento a partir del turno y de la {@link Notificacion} ya
     * persistida (que aporta el id para la trazabilidad/idempotencia, el tipo y
     * el canal). Debe llamarse DENTRO de la transacción del service para que las
     * relaciones LAZY (paciente, su usuario y el médico) se carguen sin problemas.
     */
    public static TurnoNotificacionEvent desde(Turno turno, Notificacion notificacion) {
        return construir(turno, notificacion, null);
    }

    /**
     * Variante para el comprobante de pago: además de los datos del turno,
     * incluye el monto y el método del {@link Pago} acreditado.
     */
    public static TurnoNotificacionEvent desdeComprobante(Turno turno, Notificacion notificacion, Pago pago) {
        PagoInfo pagoInfo = pago != null ? new PagoInfo(pago.getMonto(), pago.getMetodoPago()) : null;
        return construir(turno, notificacion, pagoInfo);
    }

    private static TurnoNotificacionEvent construir(Turno turno, Notificacion notificacion, PagoInfo pagoInfo) {
        Paciente paciente = turno.getPaciente();
        String pacienteNombre = paciente != null
                ? nombreCompleto(paciente.getNombre(), paciente.getApellido()) : null;
        String email = (paciente != null && paciente.getUsuario() != null)
                ? paciente.getUsuario().getEmail() : null;
        String telefono = paciente != null ? paciente.getTelefono() : null;

        Medico medico = turno.getMedico();
        String medicoNombre = medico != null
                ? nombreCompleto(medico.getNombre(), medico.getApellido()) : null;

        return new TurnoNotificacionEvent(
                notificacion.getId(),
                notificacion.getTipoNotificacion(),
                notificacion.getCanalNotificacion(),
                turno.getId(),
                formatearFechaHora(turno.getFecha(), turno.getHora()),
                new PacienteInfo(pacienteNombre, email, telefono),
                new MedicoInfo(medicoNombre),
                pagoInfo
        );
    }

    private static String nombreCompleto(String nombre, String apellido) {
        String n = nombre != null ? nombre.trim() : "";
        String a = apellido != null ? apellido.trim() : "";
        return (n + " " + a).trim();
    }

    private static String formatearFechaHora(LocalDate fecha, LocalTime hora) {
        if (fecha == null || hora == null) {
            return null;
        }
        return fecha.atTime(hora).format(FORMATO_FECHA_HORA);
    }
}
