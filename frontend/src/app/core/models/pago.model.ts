export type EstadoPago = 'PENDIENTE' | 'EN_REVISION' | 'APROBADO' | 'RECHAZADO' | string;

export interface Pago {
  id?: string | number;
  ventaId?: string | number;
  clienteId?: string | number;
  clienteNombre?: string;
  estado: EstadoPago;
  monto?: number;
  metodoPago?: string;
  numeroOperacion?: string;
  voucherUrl?: string;
  fechaPago?: string;
  fechaRegistro?: string;
  observacion?: string;
  motivoRechazo?: string;
  comprobanteId?: string | number;
  raw?: unknown;
}

export interface VoucherDatos {
  numeroOperacion?: string;
  observacion?: string;
  monto?: number;
  metodoPago?: string;
}
