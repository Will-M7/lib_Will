import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { catchError, forkJoin, map, Observable, of, switchMap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AjusteStockPayload, Inventario } from '../models/inventario.model';

type Dto = Record<string, unknown>;
@Injectable({ providedIn: 'root' })
export class InventarioService {
  private readonly url = `${environment.apiUrl}/api/inventario`;
  constructor(private readonly http: HttpClient) {}
  listar(): Observable<Inventario[]> {
    return this.http.get<unknown>(`${environment.apiUrl}/api/tiendas`).pipe(
      map((response) => this.lista(response)),
      switchMap((tiendas) => {
        const requests = tiendas
          .map((tienda) => this.id(tienda['id'] ?? tienda['tiendaId']))
          .filter((id): id is string | number => id !== undefined)
          .map((tiendaId) => this.listarPorTienda(tiendaId).pipe(catchError(() => of([]))));
        return requests.length ? forkJoin(requests).pipe(map((items) => items.flat())) : of([]);
      }),
    );
  }
  listarPorTienda(tiendaId: string | number): Observable<Inventario[]> {
    return this.http
      .get<unknown>(`${this.url}/tiendas/${this.encode(tiendaId)}/productos`)
      .pipe(
        map((response) => this.lista(response).map((dto) => this.mapearInventario(dto, tiendaId))),
      );
  }
  listarPorProducto(productoId: string | number): Observable<Inventario[]> {
    return this.listar().pipe(
      map((items) => items.filter((item) => String(item.productoId) === String(productoId))),
    );
  }
  obtenerStockProducto(
    tiendaId: string | number,
    productoId: string | number,
  ): Observable<Inventario> {
    return this.http
      .get<unknown>(
        `${this.url}/tiendas/${this.encode(tiendaId)}/productos/${this.encode(productoId)}/stock`,
      )
      .pipe(map((response) => this.mapearInventario(this.objeto(response), tiendaId, productoId)));
  }
  ajustarStock(payload: AjusteStockPayload): Observable<Inventario> {
    return this.http
      .post<unknown>(
        `${this.url}/tiendas/${this.encode(payload.tiendaId)}/productos/${this.encode(payload.productoId)}/ingresos`,
        { cantidad: payload.cantidad, motivo: payload.motivo },
      )
      .pipe(
        map((response) =>
          this.mapearInventario(this.objeto(response), payload.tiendaId, payload.productoId),
        ),
      );
  }
  listarMovimientos(): Observable<Record<string, unknown>[]> {
    return this.http.get<unknown>(`${this.url}/movimientos`).pipe(map((response) => this.lista(response)));
  }
  mapearInventario(dto: Dto, tiendaId?: string | number, productoId?: string | number): Inventario {
    const producto = this.isRecord(dto['producto']) ? dto['producto'] : undefined;
    const tienda = this.isRecord(dto['tienda']) ? dto['tienda'] : undefined;
    const disponible = this.num(dto['cantidadDisponible'] ?? dto['stock'] ?? dto['cantidad']) ?? 0;
    const reservada = this.num(dto['cantidadReservada'] ?? dto['reservado']) ?? 0;
    const efectiva =
      this.num(dto['disponibilidadEfectiva'] ?? dto['stockEfectivo']) ??
      Math.max(0, disponible - reservada);
    const minimo = this.num(dto['stockMinimo'] ?? dto['minimo']);
    const activo = this.bool(dto['activo'], true);
    return {
      id: this.id(dto['id'] ?? dto['inventarioId']),
      productoId: this.id(dto['productoId'] ?? producto?.['id']) ?? productoId ?? 'sin-id',
      productoNombre: this.text(dto['productoNombre'] ?? producto?.['nombre']),
      productoCodigo: this.text(dto['productoCodigo'] ?? producto?.['codigo']),
      sku: this.text(dto['sku'] ?? producto?.['sku'] ?? producto?.['codigo']),
      tiendaId: this.id(dto['tiendaId'] ?? tienda?.['id']) ?? tiendaId,
      tiendaNombre: this.text(dto['tiendaNombre'] ?? tienda?.['nombre']),
      cantidadDisponible: disponible,
      cantidadReservada: reservada,
      disponibilidadEfectiva: efectiva,
      stockMinimo: minimo,
      activo,
      estadoStock:
        this.text(dto['estadoStock'] ?? dto['estado']) ??
        (!activo
          ? 'INACTIVO'
          : efectiva <= 0
            ? 'SIN_STOCK'
            : minimo !== undefined && efectiva <= minimo
              ? 'STOCK_BAJO'
              : 'DISPONIBLE'),
      raw: dto,
    };
  }
  private lista(response: unknown): Dto[] {
    if (Array.isArray(response)) return response.filter(this.isRecord);
    if (!this.isRecord(response)) return [];
    for (const key of ['content', 'data', 'inventario', 'inventarios', 'items', 'resultado']) {
      const value = response[key];
      if (Array.isArray(value)) return value.filter(this.isRecord);
      if (this.isRecord(value)) {
        const nested =
          value['content'] ?? value['items'] ?? value['inventario'] ?? value['inventarios'];
        if (Array.isArray(nested)) return nested.filter(this.isRecord);
      }
    }
    return [];
  }
  private objeto(response: unknown): Dto {
    if (!this.isRecord(response)) return {};
    for (const key of ['data', 'inventario', 'stock', 'resultado'])
      if (this.isRecord(response[key])) return response[key] as Dto;
    return response;
  }
  private readonly isRecord = (value: unknown): value is Dto =>
    typeof value === 'object' && value !== null && !Array.isArray(value);
  private id(value: unknown): string | number | undefined {
    return typeof value === 'string' || typeof value === 'number' ? value : undefined;
  }
  private text(value: unknown): string | undefined {
    return typeof value === 'string' || typeof value === 'number'
      ? String(value).trim() || undefined
      : undefined;
  }
  private num(value: unknown): number | undefined {
    const number = Number(value);
    return Number.isFinite(number) ? number : undefined;
  }
  private bool(value: unknown, fallback: boolean): boolean {
    if (typeof value === 'boolean') return value;
    if (typeof value === 'string') return value.toLowerCase() === 'true' || value === '1';
    if (typeof value === 'number') return value === 1;
    return fallback;
  }
  private encode(value: string | number): string {
    return encodeURIComponent(String(value));
  }
}
