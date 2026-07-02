export interface AuditoriaRegistro {
  id: string | number;
  usuarioId?: string | number;
  usuarioEmail?: string;
  usuarioNombre?: string;
  rol?: string;
  accion: string;
  modulo: string;
  entidad?: string;
  entidadId?: string | number;
  descripcion?: string;
  ip?: string;
  fecha?: string;
  resultado?: string;
  metadata?: unknown;
  raw?: unknown;
}

export interface AuditoriaFiltros {
  usuarioId?: string | number;
  modulo?: string;
  accion?: string;
  desde?: string;
  hasta?: string;
}
