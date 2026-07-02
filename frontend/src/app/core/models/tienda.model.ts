export interface Tienda {
  id: string | number;
  codigo?: string;
  nombre: string;
  direccion?: string;
  telefono?: string;
  estado?: string;
  activa?: boolean;
  online?: boolean;
  ciudad?: string;
  distrito?: string;
  responsable?: string;
  fechaCreacion?: string;
  cantidadTerminales?: number;
  raw?: unknown;
}

export interface TiendaPayload {
  codigo?: string;
  nombre: string;
  direccion?: string;
  telefono?: string;
  ciudad?: string;
  distrito?: string;
  estado?: string;
  activa: boolean;
  online: boolean;
}
