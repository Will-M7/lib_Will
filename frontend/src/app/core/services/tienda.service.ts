import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Terminal } from '../models/terminal.model';
import { Tienda, TiendaPayload } from '../models/tienda.model';

type Dto = Record<string, unknown>;

@Injectable({ providedIn: 'root' })
export class TiendaService {
  private readonly url = `${environment.apiUrl}/api/tiendas`;
  constructor(private readonly http: HttpClient) {}

  listar(): Observable<Tienda[]> {
    return this.http
      .get<unknown>(this.url)
      .pipe(
        map((response) => this.lista(response, ['tiendas']).map((dto) => this.mapearTienda(dto))),
      );
  }
  obtenerPorId(id: string | number): Observable<Tienda> {
    return this.http
      .get<unknown>(`${this.url}/${this.encode(id)}`)
      .pipe(map((response) => this.mapearTienda(this.objeto(response, ['tienda']))));
  }
  crear(payload: TiendaPayload): Observable<Tienda> {
    return this.http
      .post<unknown>(this.url, payload)
      .pipe(map((response) => this.mapearTienda(this.objeto(response, ['tienda']))));
  }
  actualizar(id: string | number, payload: TiendaPayload): Observable<Tienda> {
    return this.http
      .put<unknown>(`${this.url}/${this.encode(id)}`, payload)
      .pipe(map((response) => this.mapearTienda(this.objeto(response, ['tienda']))));
  }
  eliminar(id: string | number): Observable<void> {
    return this.http.patch<void>(`${this.url}/${this.encode(id)}/estado`, { activa: false });
  }
  cambiarEstado(id: string | number, activa: boolean): Observable<Tienda> {
    return this.http
      .patch<unknown>(`${this.url}/${this.encode(id)}/estado`, { activa })
      .pipe(map((response) => this.mapearTienda(this.objeto(response, ['tienda']))));
  }
  marcarOnline(id: string | number): Observable<Tienda> {
    return this.http
      .patch<unknown>(`${this.url}/${this.encode(id)}/online`, {})
      .pipe(map((response) => this.mapearTienda(this.objeto(response, ['tienda']))));
  }
  marcarOffline(id: string | number): Observable<Tienda> {
    return this.http
      .patch<unknown>(`${this.url}/${this.encode(id)}/offline`, {})
      .pipe(map((response) => this.mapearTienda(this.objeto(response, ['tienda']))));
  }
  listarTerminales(tiendaId: string | number): Observable<Terminal[]> {
    return this.http
      .get<unknown>(`${this.url}/${this.encode(tiendaId)}/terminales`)
      .pipe(
        map((response) =>
          this.lista(response, ['terminales']).map((dto) => this.mapearTerminal(dto, tiendaId)),
        ),
      );
  }
  obtenerTerminal(tiendaId: string | number, terminalId: string | number): Observable<Terminal> {
    return this.http
      .get<unknown>(`${this.url}/${this.encode(tiendaId)}/terminales/${this.encode(terminalId)}`)
      .pipe(map((response) => this.mapearTerminal(this.objeto(response, ['terminal']), tiendaId)));
  }

  mapearTienda(dto: Dto): Tienda {
    return {
      id: this.id(dto['id'] ?? dto['tiendaId'] ?? dto['codigo']) ?? 'sin-id',
      codigo: this.text(dto['codigo'] ?? dto['codigoTienda']),
      nombre: this.text(dto['nombre'] ?? dto['name']) || 'Tienda LibWill',
      direccion: this.text(dto['direccion'] ?? dto['address']),
      telefono: this.text(dto['telefono'] ?? dto['phone']),
      estado: this.text(dto['estado'] ?? dto['status']),
      activa: this.bool(dto['activa'] ?? dto['activo'], true),
      online: this.bool(
        dto['atiendeOnline'] ?? dto['online'] ?? dto['enLinea'] ?? dto['conectada'],
        false,
      ),
      ciudad: this.text(dto['ciudad']),
      distrito: this.text(dto['distrito']),
      responsable: this.text(dto['responsable'] ?? dto['encargado']),
      fechaCreacion: this.text(dto['fechaCreacion'] ?? dto['createdAt']),
      cantidadTerminales: this.num(
        dto['cantidadTerminales'] ?? dto['terminalesCount'] ?? dto['totalTerminales'],
      ),
      raw: dto,
    };
  }
  mapearTerminal(dto: Dto, tiendaId?: string | number): Terminal {
    const tienda = this.isRecord(dto['tienda']) ? dto['tienda'] : undefined;
    return {
      id: this.id(dto['id'] ?? dto['terminalId'] ?? dto['codigo']) ?? 'sin-id',
      tiendaId: this.id(dto['tiendaId'] ?? tienda?.['id']) ?? tiendaId,
      tiendaNombre: this.text(dto['tiendaNombre'] ?? tienda?.['nombre']),
      codigo: this.text(dto['codigo']),
      nombre: this.text(dto['nombre'] ?? dto['name']) || 'Terminal LibWill',
      descripcion: this.text(dto['descripcion']),
      activo: this.bool(dto['activo'] ?? dto['habilitado'], true),
      estado: this.text(dto['estado'] ?? dto['status']),
      tipo: this.text(dto['tipo'] ?? dto['tipoTerminal']),
      ultimaConexion: this.text(dto['ultimaConexion'] ?? dto['ultimoSync'] ?? dto['lastSeen']),
      raw: dto,
    };
  }

  private lista(response: unknown, keys: string[]): Dto[] {
    if (Array.isArray(response)) return response.filter(this.isRecord);
    if (!this.isRecord(response)) return [];
    for (const key of ['content', 'data', ...keys, 'items', 'resultado']) {
      const value = response[key];
      if (Array.isArray(value)) return value.filter(this.isRecord);
      if (this.isRecord(value)) {
        const nested =
          value['content'] ?? value['items'] ?? keys.map((k) => value[k]).find(Array.isArray);
        if (Array.isArray(nested)) return nested.filter(this.isRecord);
      }
    }
    return [];
  }
  private objeto(response: unknown, keys: string[]): Dto {
    if (!this.isRecord(response)) return {};
    for (const key of ['data', ...keys, 'resultado'])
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
