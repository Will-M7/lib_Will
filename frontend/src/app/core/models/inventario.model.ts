export interface Inventario {
  id?: string | number;
  productoId: string | number;
  productoNombre?: string;
  productoCodigo?: string;
  sku?: string;
  tiendaId?: string | number;
  tiendaNombre?: string;
  cantidadDisponible: number;
  cantidadReservada: number;
  disponibilidadEfectiva: number;
  stockMinimo?: number;
  activo?: boolean;
  estadoStock: string;
  raw?: unknown;
}

export interface AjusteStockPayload {
  tiendaId: string | number;
  productoId: string | number;
  cantidad: number;
  motivo?: string;
}
