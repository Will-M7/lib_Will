export interface Producto {
  id: string | number;
  nombre: string;
  descripcion: string;
  precio: number;
  stock?: number;
  disponible?: boolean;
  activo?: boolean;
  visibleWeb?: boolean;
  categoria?: string;
  categoriaId?: string | number;
  imagenUrl?: string;
  sku?: string;
  tipoProducto?: string;
  precioCompra?: number;
  stockMinimo?: number;
  raw?: unknown;
}

export interface ProductoPayload {
  nombre: string;
  descripcion?: string;
  sku?: string;
  precio: number;
  categoriaId: string | number;
  visibleWeb: boolean;
  activo: boolean;
  tipoProducto?: string;
  imagenUrl?: string;
  precioCompra?: number;
  stockMinimo?: number;
}
