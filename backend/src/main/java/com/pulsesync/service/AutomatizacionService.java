package com.pulsesync.service;

/**
 * Operaciones que dispara n8n de forma programada (schedule triggers). n8n
 * decide el <em>cuándo</em>; el backend ejecuta la lógica y mantiene la
 * trazabilidad. Cada método devuelve la cantidad de turnos procesados, dato que
 * n8n puede registrar o mostrar en su ejecución.
 */
public interface AutomatizacionService {

    /**
     * Envía el recordatorio por email a los turnos del día siguiente (un día antes
     * del turno), para los turnos PENDIENTE o CONFIRMADO.
     */
    int enviarRecordatorios();

    /** Marca como AUSENTE los turnos vencidos que no se atendieron (PENDIENTE o CONFIRMADO). */
    int marcarAusentes();

    /**
     * Libera (cancela) los turnos próximos que siguen sin confirmarse: al pasar a
     * CANCELADO el cupo vuelve a quedar disponible para otro paciente. Devuelve la
     * cantidad de turnos liberados.
     */
    int liberarNoConfirmados();
}
