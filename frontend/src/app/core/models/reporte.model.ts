export interface ReporteResumen {
  ventasHoy: number;
  ventasSemana: number;
  ventasMes: number;
  totalVentas: number;
  totalIngresos: number;
  totalOnline: number;
  totalFisicas: number;
  pagosPendientes: number;
  pagosAprobados: number;
  pagosRechazados: number;
  productosActivos: number;
  productosBajoStock: number;
  comprobantesEmitidos: number;
  raw?: unknown;
}

export interface SerieReporte {
  label: string;
  valor: number;
  cantidad?: number;
  raw?: unknown;
}

export interface ReporteVenta {
  id?: string | number;
  fecha?: string;
  canal?: string;
  tienda?: string;
  total: number;
  raw?: unknown;
}

export interface ProductoMasVendidoReporte extends SerieReporte {
  productoId?: string | number;
  productoNombre: string;
}

export interface StockBajoReporte {
  productoId?: string | number;
  producto: string;
  tiendaId?: string | number;
  tienda: string;
  disponible: number;
  stockMinimo: number;
  estado: string;
  raw?: unknown;
}

export interface FiltrosReporte {
  desde?: string;
  hasta?: string;
  tiendaId?: string | number;
  canal?: 'ONLINE' | 'FISICA' | '';
}
