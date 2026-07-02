export interface Categoria {
  id: string | number;
  nombre: string;
  descripcion?: string;
  icono?: string;
  activo?: boolean;
  visibleWeb?: boolean;
  cantidadProductos?: number;
}

export interface CategoriaPayload {
  nombre: string;
  descripcion?: string;
  activo: boolean;
  visibleWeb: boolean;
}
