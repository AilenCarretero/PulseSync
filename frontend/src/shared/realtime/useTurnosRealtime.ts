import { useEffect, useRef } from "react";
import { Client } from "@stomp/stompjs";
import { WS_URL } from "@/shared/config";

/**
 * Se conecta por WebSocket (STOMP) al backend y se suscribe a `/topic/turnos`.
 * Cada vez que el backend avisa que los turnos cambiaron (alguien reservó,
 * confirmó, canceló o se acreditó un pago), llama a `onCambio` — típicamente
 * para recargar la lista. Reconecta solo si se cae la conexión.
 */
export function useTurnosRealtime(onCambio: () => void) {
  // Guardamos el callback en un ref para no reconectar en cada render.
  const callbackRef = useRef(onCambio);
  callbackRef.current = onCambio;

  useEffect(() => {
    const client = new Client({
      brokerURL: WS_URL,
      reconnectDelay: 5000,
      onConnect: () => {
        client.subscribe("/topic/turnos", () => callbackRef.current());
      },
    });

    client.activate();
    return () => {
      void client.deactivate();
    };
  }, []);
}
