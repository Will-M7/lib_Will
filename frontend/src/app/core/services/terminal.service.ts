import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { catchError, forkJoin, map, Observable, of, switchMap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Terminal, TerminalPayload } from '../models/terminal.model';

type Dto = Record<string, unknown>;
@Injectable({ providedIn: 'root' })
export class TerminalService {
  private readonly url = `${environment.apiUrl}/api/terminales`;
  constructor(private readonly http: HttpClient) {}
  listar(): Observable<Terminal[]> {
    return this.http.get<unknown>(`${environment.apiUrl}/api/tiendas`).pipe(
      map((response) => this.lista(response)),
      switchMap((tiendas) => {
        const requests = tiendas
          .map((tienda) => ({
            id: this.id(tienda['id'] ?? tienda['tiendaId']),
            nombre: this.text(tienda['nombre']),
          }))
          .filter(
            (tienda): tienda is { id: string | number; nombre: string | undefined } =>
              tienda.id !== undefined,
          )
          .map((tienda) =>
            this.listarPorTienda(tienda.id).pipe(
              map((terminales) =>
                terminales.map((terminal) => ({
                  ...terminal,
                  tiendaNombre: terminal.tiendaNombre ?? tienda.nombre,
                })),
              ),
              catchError(() => of([] as Terminal[])),
            ),
          );
        return requests.length ? forkJoin(requests).pipe(map((items) => items.flat())) : of([]);
      }),
    );
  }
  listarPorTienda(tiendaId: string | number): Observable<Terminal[]> {
    return this.http
      .get<unknown>(`${environment.apiUrl}/api/tiendas/${this.encode(tiendaId)}/terminales`)
      .pipe(
        map((response) => this.lista(response).map((dto) => this.mapearTerminal(dto, tiendaId))),
      );
  }
  obtenerPorId(id: string | number): Observable<Terminal> {
    return this.http
      .get<unknown>(`${this.url}/${this.encode(id)}`)
      .pipe(map((response) => this.mapearTerminal(this.objeto(response))));
  }
  crear(payload: TerminalPayload): Observable<Terminal> {
    return this.http
      .post<unknown>(`${environment.apiUrl}/api/tiendas/${this.encode(payload.tiendaId)}/terminales`, payload)
      .pipe(map((response) => this.mapearTerminal(this.objeto(response))));
  }
  actualizar(id: string | number, payload: TerminalPayload): Observable<Terminal> {
    return this.http
      .patch<unknown>(`${environment.apiUrl}/api/tiendas/${this.encode(payload.tiendaId)}/terminales/${this.encode(id)}/sync`, payload)
      .pipe(map((response) => this.mapearTerminal(this.objeto(response))));
  }
  eliminar(id: string | number): Observable<void> {
    return of(void 0);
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
  private lista(response: unknown): Dto[] {
    if (Array.isArray(response)) return response.filter(this.isRecord);
    if (!this.isRecord(response)) return [];
    for (const key of ['content', 'data', 'terminales', 'items', 'resultado']) {
      const value = response[key];
      if (Array.isArray(value)) return value.filter(this.isRecord);
      if (this.isRecord(value)) {
        const nested = value['content'] ?? value['items'] ?? value['terminales'];
        if (Array.isArray(nested)) return nested.filter(this.isRecord);
      }
    }
    return [];
  }
  private objeto(response: unknown): Dto {
    if (!this.isRecord(response)) return {};
    for (const key of ['data', 'terminal', 'resultado'])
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
