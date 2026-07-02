import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ComprobanteCliente } from '../models/comprobante.model';

type Json = Record<string, unknown>;

@Injectable({ providedIn: 'root' })
export class ComprobanteService {
  private readonly url = `${environment.apiUrl}/api/comprobantes`;
  constructor(private readonly http: HttpClient) {}

  listar(): Observable<ComprobanteCliente[]> {
    return this.http
      .get<unknown>(this.url)
      .pipe(map((response) => this.extraerLista(response).map((item) => this.mapear(item))));
  }

  listarPorCliente(clienteId: string | number): Observable<ComprobanteCliente[]> {
    const params = new HttpParams().set('clienteId', String(clienteId));
    return this.http
      .get<unknown>(this.url, { params })
      .pipe(map((response) => this.extraerLista(response).map((item) => this.mapear(item))));
  }

  obtenerPorVenta(ventaId: string | number): Observable<ComprobanteCliente> {
    return this.http
      .get<unknown>(`${this.url}/ventas/${encodeURIComponent(String(ventaId))}`)
      .pipe(map((response) => this.mapear(this.extraerObjeto(response))));
  }

  generarPorVenta(ventaId: string | number): Observable<ComprobanteCliente> {
    return this.http
      .post<unknown>(`${this.url}/ventas/${encodeURIComponent(String(ventaId))}`, {})
      .pipe(map((response) => this.mapear(this.extraerObjeto(response))));
  }

  anular(id: string | number): Observable<ComprobanteCliente> {
    return this.http
      .patch<unknown>(`${this.url}/${encodeURIComponent(String(id))}/anular`, {})
      .pipe(map((response) => this.mapear(this.extraerObjeto(response))));
  }

  obtenerRepresentacion(id: string | number): Observable<Blob> {
    return this.http.get(`${this.url}/${encodeURIComponent(String(id))}/representacion`, {
      responseType: 'blob',
    });
  }

  obtenerPorId(id: string | number): Observable<ComprobanteCliente> {
    return this.http
      .get<unknown>(`${this.url}/${encodeURIComponent(String(id))}`)
      .pipe(map((response) => this.mapear(this.extraerObjeto(response))));
  }

  private mapear(dto: Json): ComprobanteCliente {
    const venta = this.isRecord(dto['venta']) ? dto['venta'] : undefined;
    const cliente = this.isRecord(dto['cliente']) ? dto['cliente'] : undefined;
    return {
      id: this.idValue(dto['id'] ?? dto['comprobanteId'] ?? dto['numero']) ?? 'sin-id',
      ventaId: this.idValue(dto['ventaId'] ?? venta?.['id']),
      clienteId: this.idValue(dto['clienteId'] ?? cliente?.['id']),
      clienteNombre: this.textValue(
        dto['clienteNombre'] ?? cliente?.['nombre'] ?? cliente?.['username'] ?? cliente?.['email'],
      ),
      numero: this.textValue(dto['numero'] ?? dto['numeroComprobante'] ?? dto['serieNumero']),
      tipo: this.textValue(dto['tipo'] ?? dto['tipoComprobante']),
      fecha: this.textValue(dto['fecha'] ?? dto['fechaEmision'] ?? dto['createdAt']),
      total: this.numberValue(dto['total'] ?? dto['montoTotal'] ?? dto['importe']),
      estado: this.textValue(dto['estadoComprobante'] ?? dto['estado'] ?? dto['status']),
      url: this.textValue(
        dto['url'] ?? dto['archivoUrl'] ?? dto['comprobanteUrl'] ?? dto['pdfUrl'],
      ),
      raw: dto,
    };
  }

  private extraerObjeto(response: unknown): Json {
    if (!this.isRecord(response)) return {};
    for (const key of ['data', 'comprobante', 'resultado'])
      if (this.isRecord(response[key])) return response[key] as Json;
    return response;
  }

  private extraerLista(response: unknown): Json[] {
    if (Array.isArray(response)) return response.filter(this.isRecord);
    if (!this.isRecord(response)) return [];
    for (const key of ['content', 'data', 'comprobantes', 'items', 'resultado']) {
      const value = response[key];
      if (Array.isArray(value)) return value.filter(this.isRecord);
      if (this.isRecord(value)) {
        const nested = value['content'] ?? value['items'] ?? value['comprobantes'];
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
