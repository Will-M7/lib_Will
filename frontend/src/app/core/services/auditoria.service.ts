import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AuditoriaFiltros, AuditoriaRegistro } from '../models/auditoria.model';

type Dto = Record<string, unknown>;

@Injectable({ providedIn: 'root' })
export class AuditoriaService {
  private readonly url = `${environment.apiUrl}/api/auditoria/eventos`;
  constructor(private readonly http: HttpClient) {}

  listar(params: AuditoriaFiltros = {}): Observable<AuditoriaRegistro[]> {
    return this.http
      .get<unknown>(this.url, { params: this.params(params) })
      .pipe(map((response) => this.lista(response).map((dto) => this.mapearAuditoria(dto))));
  }
  filtrar(params: AuditoriaFiltros = {}): Observable<AuditoriaRegistro[]> {
    return this.listar(params);
  }
  obtenerPorId(id: string | number): Observable<AuditoriaRegistro> {
    return this.http
      .get<unknown>(`${this.url}/${encodeURIComponent(String(id))}`)
      .pipe(map((response) => this.mapearAuditoria(this.objeto(response))));
  }

  mapearAuditoria(dto: Dto): AuditoriaRegistro {
    const usuario = this.esObjeto(dto['usuario']) ? dto['usuario'] : undefined;
    return {
      id: this.id(dto['id'] ?? dto['auditoriaId'] ?? dto['registroId']) ?? 'sin-id',
      usuarioId: this.id(dto['usuarioId'] ?? usuario?.['id']),
      usuarioEmail: this.texto(dto['usuarioEmail'] ?? usuario?.['email']),
      usuarioNombre: this.texto(
        dto['usuarioNombre'] ?? usuario?.['nombre'] ?? usuario?.['username'],
      ),
      rol: this.texto(dto['rol'] ?? dto['role'] ?? usuario?.['rol']),
      accion: this.texto(dto['accion'] ?? dto['action'] ?? dto['evento']) || 'SIN_ACCION',
      modulo: this.texto(dto['modulo'] ?? dto['module'] ?? dto['servicio']) || 'GENERAL',
      entidad: this.texto(dto['entidad'] ?? dto['entity'] ?? dto['tipoEntidad']),
      entidadId: this.id(dto['entidadId'] ?? dto['entityId'] ?? dto['recursoId']),
      descripcion: this.texto(dto['descripcion'] ?? dto['detalle'] ?? dto['message']),
      ip: this.texto(dto['ip'] ?? dto['ipAddress'] ?? dto['direccionIp']),
      fecha: this.texto(dto['fechaHora'] ?? dto['fecha'] ?? dto['timestamp'] ?? dto['createdAt']),
      resultado: this.texto(dto['resultado'] ?? dto['result'] ?? dto['estado']),
      metadata: dto['metadata'] ?? dto['metadatos'] ?? dto['datos'] ?? dto['cambios'],
      raw: dto,
    };
  }

  private params(value: AuditoriaFiltros): HttpParams {
    let params = new HttpParams();
    Object.entries(value).forEach(([key, item]) => {
      if (item !== undefined && item !== '') params = params.set(key, String(item));
    });
    return params;
  }
  private lista(response: unknown): Dto[] {
    if (Array.isArray(response)) return response.filter(this.esObjeto);
    if (!this.esObjeto(response)) return [];
    for (const key of ['content', 'data', 'auditoria', 'registros', 'items', 'resultado']) {
      const value = response[key];
      if (Array.isArray(value)) return value.filter(this.esObjeto);
      if (this.esObjeto(value)) {
        const nested = value['content'] ?? value['items'] ?? value['registros'];
        if (Array.isArray(nested)) return nested.filter(this.esObjeto);
      }
    }
    return [];
  }
  private objeto(response: unknown): Dto {
    if (!this.esObjeto(response)) return {};
    for (const key of ['data', 'auditoria', 'registro', 'resultado']) {
      if (this.esObjeto(response[key])) return response[key] as Dto;
    }
    return response;
  }
  private readonly esObjeto = (value: unknown): value is Dto =>
    typeof value === 'object' && value !== null && !Array.isArray(value);
  private id(value: unknown): string | number | undefined {
    return typeof value === 'string' || typeof value === 'number' ? value : undefined;
  }
  private texto(value: unknown): string | undefined {
    return typeof value === 'string' || typeof value === 'number'
      ? String(value).trim() || undefined
      : undefined;
  }
}
