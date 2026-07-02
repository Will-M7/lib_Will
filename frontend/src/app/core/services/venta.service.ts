import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { CrearVentaOnlineInput, VentaResumen } from '../models/venta.model';

type Json = Record<string, unknown>;

@Injectable({ providedIn: 'root' })
export class VentaService {
  private readonly url = `${environment.apiUrl}/api/ventas`;
  constructor(private readonly http: HttpClient) {}

  listarVentas(): Observable<VentaResumen[]> {
    return this.http
      .get<unknown>(this.url)
      .pipe(map((response) => this.extraerLista(response).map((item) => this.mapearVenta(item))));
  }

  obtenerVentaPorId(id: string | number): Observable<VentaResumen> {
    return this.http
      .get<unknown>(`${this.url}/${encodeURIComponent(String(id))}`)
      .pipe(map((response) => this.mapearVenta(this.extraerObjeto(response))));
  }

  obtenerDetalle(id: string | number): Observable<VentaResumen> {
    return this.http
      .get<unknown>(`${this.url}/${encodeURIComponent(String(id))}/detalle`)
      .pipe(map((response) => this.mapearVenta(this.extraerObjeto(response))));
  }

  crearVentaOnline(input: CrearVentaOnlineInput): Observable<VentaResumen> {
    const payload = this.construirPayloadOnline(input);
    return this.http
      .post<unknown>(this.url, payload)
      .pipe(map((response) => this.mapearVenta(this.extraerObjeto(response))));
  }

  crearVentaOnlineRapida(input: CrearVentaOnlineInput): Observable<VentaResumen> {
    return this.http
      .post<unknown>(`${this.url}/online/rapida`, this.construirPayloadOnline(input))
      .pipe(map((response) => this.mapearVenta(this.extraerObjeto(response))));
  }

  consultarVentaOnlineRapida(codigoSeguimiento: string): Observable<VentaResumen> {
    return this.http
      .get<unknown>(`${this.url}/online/rapida/${encodeURIComponent(codigoSeguimiento)}`)
      .pipe(map((response) => this.mapearVenta(this.extraerObjeto(response))));
  }

  anular(id: string | number): Observable<VentaResumen> {
    return this.http
      .patch<unknown>(`${this.url}/${encodeURIComponent(String(id))}/anular`, {})
      .pipe(map((response) => this.mapearVenta(this.extraerObjeto(response))));
  }

  confirmarPago(id: string | number): Observable<VentaResumen> {
    return this.http
      .patch<unknown>(`${this.url}/${encodeURIComponent(String(id))}/confirmar-pago`, {})
      .pipe(map((response) => this.mapearVenta(this.extraerObjeto(response))));
  }

  listarPorCliente(clienteId: string | number): Observable<VentaResumen[]> {
    const params = new HttpParams().set('clienteId', String(clienteId));
    return this.http
      .get<unknown>(this.url, { params })
      .pipe(map((response) => this.extraerLista(response).map((item) => this.mapearVenta(item))));
  }

  /** Único punto a modificar si el contrato del Gateway cambia. */
  construirPayloadOnline(input: CrearVentaOnlineInput): Record<string, unknown> {
    return {
      clienteId: input.clienteId,
      tiendaId: input.tiendaId,
      canalVenta: 'ONLINE',
      tipoComprobante: input.tipoComprobante ?? 'BOLETA',
      metodoPago: input.metodoPago,
      items: input.lineas.map((linea) => ({
        productoId: linea.productoId,
        cantidad: linea.cantidad,
      })),
    };
  }

  private mapearVenta(dto: Json): VentaResumen {
    const pago = this.isRecord(dto['pago']) ? dto['pago'] : undefined;
    const comprobante = this.isRecord(dto['comprobante']) ? dto['comprobante'] : undefined;
    const cliente = this.isRecord(dto['cliente']) ? dto['cliente'] : undefined;
    return {
      id: this.idValue(dto['id'] ?? dto['ventaId'] ?? dto['codigo']) ?? 'sin-id',
      clienteId: this.idValue(dto['clienteId'] ?? cliente?.['id']),
      clienteNombre: this.textValue(
        dto['clienteNombre'] ?? cliente?.['nombre'] ?? cliente?.['username'] ?? cliente?.['email'],
      ),
      canalVenta: this.textValue(dto['canalVenta'] ?? dto['canal'] ?? dto['tipoVenta']),
      fecha: this.textValue(dto['fecha'] ?? dto['fechaVenta'] ?? dto['createdAt']),
      estado: this.textValue(dto['estado'] ?? dto['estadoVenta'] ?? dto['status']),
      estadoPago: this.textValue(dto['estadoPago'] ?? pago?.['estado'] ?? dto['pagoEstado']),
      pagoId: this.idValue(dto['pagoId'] ?? pago?.['id']),
      total: this.numberValue(dto['total'] ?? dto['montoTotal'] ?? dto['importeTotal']),
      tipoComprobante: this.textValue(dto['tipoComprobante'] ?? comprobante?.['tipo']),
      comprobanteId: this.idValue(dto['comprobanteId'] ?? comprobante?.['id']),
      numeroComprobante: this.textValue(dto['numeroComprobante'] ?? comprobante?.['numero']),
      raw: dto,
    };
  }

  private extraerObjeto(response: unknown): Json {
    if (typeof response === 'string' || typeof response === 'number') return { id: response };
    if (!this.isRecord(response)) return {};
    for (const key of ['data', 'venta', 'resultado'])
      if (this.isRecord(response[key])) return response[key] as Json;
    return response;
  }

  private extraerLista(response: unknown): Json[] {
    if (Array.isArray(response)) return response.filter(this.isRecord);
    if (!this.isRecord(response)) return [];
    for (const key of ['content', 'data', 'ventas', 'items', 'resultado']) {
      const value = response[key];
      if (Array.isArray(value)) return value.filter(this.isRecord);
      if (this.isRecord(value)) {
        const nested = value['content'] ?? value['items'] ?? value['ventas'];
        if (Array.isArray(nested)) return nested.filter(this.isRecord);
      }
    }
    return [];
  }

  private readonly isRecord = (value: unknown): value is Json =>
    typeof value === 'object' && value !== null && !Array.isArray(value);
  private idValue(value: unknown): string | number | undefined {
    return typeof value === 'string' || typeof value === 'number' ? value : undefined;
  }
  private textValue(value: unknown): string | undefined {
    return typeof value === 'string' || typeof value === 'number' ? String(value) : undefined;
  }
  private numberValue(value: unknown): number | undefined {
    const number = Number(value);
    return Number.isFinite(number) ? number : undefined;
  }
}
