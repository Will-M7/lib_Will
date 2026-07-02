export interface Terminal {
  id: string | number;
  tiendaId?: string | number;
  tiendaNombre?: string;
  codigo?: string;
  nombre: string;
  descripcion?: string;
  activo?: boolean;
  estado?: string;
  tipo?: string;
  ultimaConexion?: string;
  raw?: unknown;
}

export interface TerminalPayload {
  tiendaId: string | number;
  codigo: string;
  nombre?: string;
  descripcion?: string;
  activo: boolean;
  tipo?: string;
}
