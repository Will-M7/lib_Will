import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import {
  FiltrosReporte,
  ProductoMasVendidoReporte,
  ReporteResumen,
  ReporteVenta,
  SerieReporte,
  StockBajoReporte,
} from '../models/reporte.model';

type Dto = Record<string, unknown>;

@Injectable({ providedIn: 'root' })
export class ReporteService {
  private readonly url = `${environment.apiUrl}/api/reportes`;
  private readonly ventasUrl = `${environment.apiUrl}/api/ventas`;
  constructor(private readonly http: HttpClient) {}

  obtenerResumen(params: FiltrosReporte = {}): Observable<ReporteResumen> {
    return this.http
      .get<unknown>(`${this.url}/ventas/resumen`, { params: this.params(params) })
      .pipe(map((response) => this.mapearResumen(this.objeto(response, ['resumen']))));
  }
  obtenerVentas(params: FiltrosReporte = {}): Observable<ReporteVenta[]> {
    return this.http
      .get<unknown>(this.ventasUrl, { params: this.params(params) })
      .pipe(map((response) => this.lista(response, ['ventas']).map((dto) => this.mapearVenta(dto))));
  }
  obtenerVentasPorDia(params: FiltrosReporte = {}): Observable<SerieReporte[]> {
    return this.obtenerVentas(params).pipe(
      map((ventas) => {
        const agrupado = new Map<string, number>();
        ventas.forEach((venta) => {
          const dia = venta.fecha?.slice(0, 10) || 'Sin fecha';
          agrupado.set(dia, (agrupado.get(dia) ?? 0) + 1);
        });
        return [...agrupado.entries()]
          .sort(([a], [b]) => a.localeCompare(b))
          .map(([label, valor]) => ({ label, valor }));
      }),
    );
  }
  obtenerVentasPorCanal(params: FiltrosReporte = {}): Observable<SerieReporte[]> {
    return this.serie(
      `${this.url}/ventas/por-canal`,
      params,
      ['ventasPorCanal'],
      ['canal', 'canalVenta'],
    );
  }
  obtenerVentasPorTienda(params: FiltrosReporte = {}): Observable<SerieReporte[]> {
    return this.serie(
      `${this.url}/ventas/por-tienda`,
      params,
      ['ventasPorTienda'],
      ['tiendaNombre', 'tienda'],
    );
  }
  obtenerProductosMasVendidos(
    params: FiltrosReporte = {},
  ): Observable<ProductoMasVendidoReporte[]> {
    return this.http.get<unknown>(this.ventasUrl, { params: this.params(params) }).pipe(
      map((response) => {
        const acumulado = new Map<string, ProductoMasVendidoReporte>();
        this.lista(response, ['ventas']).forEach((venta) => {
          const items = Array.isArray(venta['items']) ? venta['items'].filter(this.esObjeto) : [];
          items.forEach((item) => {
            const productoId = this.id(item['productoId']);
            const key = String(productoId ?? item['nombreProductoSnapshot'] ?? item['productoNombre'] ?? 'sin-id');
            const cantidad = this.numero(item['cantidad']) ?? 0;
            const existente = acumulado.get(key);
            if (existente) {
              existente.valor += cantidad;
              existente.cantidad = (existente.cantidad ?? 0) + cantidad;
            } else {
              const productoNombre =
                this.texto(item['nombreProductoSnapshot'] ?? item['productoNombre'] ?? item['nombre']) ||
                `Producto ${productoId ?? ''}`;
              acumulado.set(key, {
                label: productoNombre,
                valor: cantidad,
                cantidad,
                productoId,
                productoNombre,
                raw: item,
              });
            }
          });
        });
        return [...acumulado.values()].sort((a, b) => b.valor - a.valor).slice(0, 10);
      }),
    );
  }
  obtenerStockBajo(params: FiltrosReporte = {}): Observable<StockBajoReporte[]> {
    return this.http
      .get<unknown>(`${this.url}/inventario/stock-bajo`, { params: this.params(params) })
      .pipe(
        map((response) =>
          this.lista(response, ['stockBajo', 'productos']).map((dto) => this.mapearStock(dto)),
        ),
      );
  }
  obtenerComprobantes(params: FiltrosReporte = {}): Observable<SerieReporte[]> {
    return this.serie(`${this.url}/comprobantes/resumen`, params, ['comprobantes'], ['tipo', 'fecha']);
  }

  obtenerPagosResumen(params: FiltrosReporte = {}): Observable<ReporteResumen> {
    return this.http
      .get<unknown>(`${this.url}/pagos/resumen`, { params: this.params(params) })
      .pipe(map((response) => this.mapearResumen(this.objeto(response, ['resumen']))));
  }

  mapearResumen(dto: Dto): ReporteResumen {
    const n = (...keys: string[]) =>
      this.numero(keys.map((key) => dto[key]).find((value) => value !== undefined)) ?? 0;
    return {
      ventasHoy: n('ventasHoy', 'ventasDelDia'),
      ventasSemana: n('ventasSemana'),
      ventasMes: n('ventasMes'),
      totalVentas: n('totalVentas', 'cantidadVentas'),
      totalIngresos: n('totalIngresos', 'ingresos', 'montoTotal'),
      totalOnline: n('totalOnline', 'ventasOnline'),
      totalFisicas: n('totalFisicas', 'ventasFisicas'),
      pagosPendientes: n('pagosPendientes', 'pagosEnRevision'),
      pagosAprobados: n('pagosAprobados'),
      pagosRechazados: n('pagosRechazados'),
      productosActivos: n('productosActivos'),
      productosBajoStock: n('productosBajoStock', 'alertasStock'),
      comprobantesEmitidos: n('comprobantesEmitidos', 'totalComprobantes'),
      raw: dto,
    };
  }

  private serie(
    url: string,
    params: FiltrosReporte,
    keys: string[],
    labels: string[],
  ): Observable<SerieReporte[]> {
    return this.http
      .get<unknown>(url, { params: this.params(params) })
      .pipe(
        map((response) => this.lista(response, keys).map((dto) => this.mapearSerie(dto, labels))),
      );
  }
  private mapearSerie(dto: Dto, labels: string[]): SerieReporte {
    return {
      label:
        this.texto(
          labels.map((key) => dto[key]).find((value) => value !== undefined) ?? dto['label'],
        ) || 'Sin dato',
      valor:
        this.numero(
          dto['valor'] ?? dto['total'] ?? dto['monto'] ?? dto['cantidad'] ?? dto['ventas'],
        ) ?? 0,
      cantidad: this.numero(dto['cantidad'] ?? dto['numeroVentas']),
      raw: dto,
    };
  }
  private mapearVenta(dto: Dto): ReporteVenta {
    return {
      id: this.id(dto['id'] ?? dto['ventaId']),
      fecha: this.texto(dto['fecha'] ?? dto['fechaVenta']),
      canal: this.texto(dto['canal'] ?? dto['canalVenta']),
      tienda: this.texto(dto['tienda'] ?? dto['tiendaNombre']),
      total: this.numero(dto['total'] ?? dto['monto']) ?? 0,
      raw: dto,
    };
  }
  private mapearStock(dto: Dto): StockBajoReporte {
    const producto = this.esObjeto(dto['producto']) ? dto['producto'] : undefined;
    const tienda = this.esObjeto(dto['tienda']) ? dto['tienda'] : undefined;
    const disponible =
      this.numero(dto['disponible'] ?? dto['cantidadDisponible'] ?? dto['stock']) ?? 0;
    const minimo = this.numero(dto['stockMinimo'] ?? dto['minimo']) ?? 0;
    return {
      productoId: this.id(dto['productoId'] ?? producto?.['id']),
      producto:
        this.texto(dto['productoNombre'] ?? producto?.['nombre']) ||
        `Producto ${dto['productoId'] ?? ''}`,
      tiendaId: this.id(dto['tiendaId'] ?? tienda?.['id']),
      tienda: this.texto(dto['tiendaNombre'] ?? tienda?.['nombre']) || 'Tienda no informada',
      disponible,
      stockMinimo: minimo,
      estado:
        this.texto(dto['estado'] ?? dto['estadoStock']) ||
        (disponible <= 0 ? 'SIN_STOCK' : 'STOCK_BAJO'),
      raw: dto,
    };
  }
  private params(value: FiltrosReporte): HttpParams {
    let params = new HttpParams();
    Object.entries(value).forEach(([key, item]) => {
      if (item !== undefined && item !== '') params = params.set(key, String(item));
    });
    return params;
  }
  private lista(response: unknown, keys: string[]): Dto[] {
    if (Array.isArray(response)) return response.filter(this.esObjeto);
    if (!this.esObjeto(response)) return [];
    for (const key of ['content', 'data', ...keys, 'items', 'resultado']) {
      const value = response[key];
      if (Array.isArray(value)) return value.filter(this.esObjeto);
      if (this.esObjeto(value)) {
        const nested =
          value['content'] ?? value['items'] ?? keys.map((item) => value[item]).find(Array.isArray);
        if (Array.isArray(nested)) return nested.filter(this.esObjeto);
      }
    }
    return [];
  }
  private objeto(response: unknown, keys: string[]): Dto {
    if (!this.esObjeto(response)) return {};
    for (const key of ['data', ...keys, 'resultado'])
      if (this.esObjeto(response[key])) return response[key] as Dto;
    return response;
  }
  private readonly esObjeto = (value: unknown): value is Dto =>
    typeof value === 'object' && value !== null && !Array.isArray(value);
  private id(value: unknown): string | number | undefined {
    return typeof value === 'string' || typeof value === 'number' ? value : undefined;
  }
  private texto(value: unknown): string {
    return typeof value === 'string' || typeof value === 'number' ? String(value).trim() : '';
  }
  private numero(value: unknown): number | undefined {
    const number = Number(value);
    return Number.isFinite(number) ? number : undefined;
  }
}
