/**
 * Tipos del dominio Pago: enums de estado, método y proveedor + el modelo
 * principal. Hoy el wizard de reserva sólo soporta efectivo y Mercado
 * Pago (pendiente); los demás métodos están previstos pero deshabilitados
 * en la UI hasta que se integren con sus pasarelas.
 */
export type EstadoPago = "PENDIENTE" | "APROBADO" | "RECHAZADO";
export type MetodoPago = "TARJETA" | "EFECTIVO" | "TRANSFERENCIA" | "QR";
export type ProveedorPago = "MERCADO_PAGO";

export interface Pago {
  id?: number;
  monto: number;
  fechaPago?: string | null;
  metodoPago: MetodoPago;
  estadoPago: EstadoPago;
  idTransaccionExterno?: string | null;
  proveedorPago?: ProveedorPago | null;
  codigoQR?: string | null;
  fechaAcreditacion?: string | null;
}
