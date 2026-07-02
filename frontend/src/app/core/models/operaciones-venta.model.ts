export interface EstadoOperacionesVenta {
  estado?: string;
  mensaje?: string;
  ventasPendientes?: number;
  compensacionesPendientes?: number;
  outboxPendientes?: number;
  raw?: unknown;
}

export interface CompensacionPendiente {
  id: string | number;
  ventaId?: string | number;
  estado?: string;
  motivo?: string;
  reintentos?: number;
  fechaCreacion?: string;
  raw?: unknown;
}

export interface OutboxEvento {
  id: string | number;
  aggregateId?: string | number;
  tipoEvento?: string;
  estado?: string;
  reintentos?: number;
  fechaCreacion?: string;
  raw?: unknown;
}
