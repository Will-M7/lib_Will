export interface ComprobanteCliente {
  id: string | number;
  ventaId?: string | number;
  clienteId?: string | number;
  clienteNombre?: string;
  numero?: string;
  tipo?: string;
  fecha?: string;
  total?: number;
  estado?: string;
  url?: string;
  raw?: unknown;
}
