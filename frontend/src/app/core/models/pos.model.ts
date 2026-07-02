import { Producto } from './producto.model';

export type TipoComprobantePos = 'TICKET' | 'BOLETA' | 'FACTURA';
export type MetodoPagoPos = 'EFECTIVO' | 'YAPE' | 'TARJETA' | 'TRANSFERENCIA' | 'OTRO';

export interface PosItem {
  producto: Producto;
  cantidad: number;
  precio: number;
  subtotal: number;
  stockDisponible?: number;
}

export interface ContextoPos {
  tiendaId?: string | number;
  tiendaNombre?: string;
  terminalId?: string | number;
  terminalNombre?: string;
}

export interface CrearVentaFisicaInput {
  tiendaId: string | number;
  terminalId: string | number;
  tipoComprobante: TipoComprobantePos;
  metodoPago: MetodoPagoPos;
  items: PosItem[];
  datosFactura?: { ruc?: string; razonSocial?: string; direccionFiscal?: string };
}

export interface VentaFisicaResultado {
  ventaId: string | number;
  total?: number;
  tipoComprobante?: string;
  comprobanteId?: string | number;
  numeroComprobante?: string;
  fecha?: string;
  estado?: string;
  raw?: unknown;
}

export interface TicketPos {
  resultado: VentaFisicaResultado;
  items: PosItem[];
  tiendaNombre: string;
  terminalNombre: string;
  metodoPago: MetodoPagoPos;
  total: number;
}
