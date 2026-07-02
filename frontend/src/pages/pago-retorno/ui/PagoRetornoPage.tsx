import { Link, useParams } from "react-router-dom";
import { IconCheck, IconClock, IconAlert } from "@/shared/ui/icons";

/**
 * Pantalla a la que Mercado Pago redirige al paciente después del checkout
 * (back_urls: éxito / error / pendiente). Es informativa: la acreditación real
 * del pago la procesa el webhook del backend, no esta pantalla.
 */
export function PagoRetornoPage() {
  const { estado } = useParams<{ estado: string }>();

  const info =
    estado === "exito"
      ? {
          icon: <IconCheck size={48} />,
          titulo: "¡Pago aprobado!",
          texto:
            "Tu turno quedó confirmado y pagado. Te enviamos el comprobante por email.",
          color: "var(--color-success, #16a34a)",
        }
      : estado === "pendiente"
        ? {
            icon: <IconClock size={48} />,
            titulo: "Pago pendiente",
            texto:
              "Tu pago está en proceso. Te avisaremos por email cuando se acredite.",
            color: "var(--color-warning, #d97706)",
          }
        : {
            icon: <IconAlert size={48} />,
            titulo: "El pago no se completó",
            texto:
              "No se pudo procesar el pago. Tu turno quedó confirmado con el pago pendiente: podés volver a intentarlo o abonarlo en el centro médico.",
            color: "var(--color-danger, #dc2626)",
          };

  return (
    <div style={{ minHeight: "100vh", display: "grid", placeItems: "center", padding: 24 }}>
      <div className="card card-pad" style={{ maxWidth: 460, textAlign: "center" }}>
        <div style={{ color: info.color, display: "flex", justifyContent: "center", marginBottom: 12 }}>
          {info.icon}
        </div>
        <h2 style={{ marginBottom: 8 }}>{info.titulo}</h2>
        <p className="text-muted" style={{ marginBottom: 20 }}>{info.texto}</p>
        <Link to="/" className="btn btn-primary">Volver a mis turnos</Link>
      </div>
    </div>
  );
}
