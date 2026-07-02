export interface CrearVentaOnlineInput {
  clienteId: string | number;
  tiendaId: string | number;
  metodoPago: string;
  lineas: Array<{ productoId: string | number; cantidad: number }>;
  tipoComprobante?: 'BOLETA' | 'TICKET' | 'FACTURA';
}

export interface VentaResumen {
  id: string | number;
  clienteId?: string | number;
  clienteNombre?: string;
  canalVenta?: string;
  fecha?: string;
  estado?: string;
  estadoPago?: string;
  pagoId?: string | number;
  total?: number;
  tipoComprobante?: string;
  comprobanteId?: string | number;
  numeroComprobante?: string;
  raw?: unknown;
}
