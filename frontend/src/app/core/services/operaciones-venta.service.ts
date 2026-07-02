import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import {
  CompensacionPendiente,
  EstadoOperacionesVenta,
  OutboxEvento,
} from '../models/operaciones-venta.model';

type Json = Record<string, unknown>;

@Injectable({ providedIn: 'root' })
export class OperacionesVentaService {
  private readonly url = `${environment.apiUrl}/api/ventas`;
  constructor(private readonly http: HttpClient) {}

  obtenerEstado(): Observable<EstadoOperacionesVenta> {
    return this.http
      .get<unknown>(`${this.url}/operaciones/estado`)
      .pipe(map((r) => this.mapearEstado(this.objeto(r))));
  }

  listarCompensacionesPendientes(): Observable<CompensacionPendiente[]> {
    return this.http
      .get<unknown>(`${this.url}/compensaciones-pendientes`)
      .pipe(map((r) => this.lista(r).map((i) => this.mapearCompensacion(i))));
  }

  reintentarCompensacionesElegibles(): Observable<unknown> {
    return this.http.post<unknown>(`${this.url}/compensaciones-pendientes/reintentar-elegibles`, {});
  }

  listarOutbox(): Observable<OutboxEvento[]> {
    return this.http
      .get<unknown>(`${this.url}/outbox`)
      .pipe(map((r) => this.lista(r).map((i) => this.mapearOutbox(i))));
  }

  procesarOutboxPendientes(): Observable<unknown> {
    return this.http.post<unknown>(`${this.url}/outbox/procesar-pendientes`, {});
  }

  private mapearEstado(dto: Json): EstadoOperacionesVenta {
    return {
      estado: this.text(dto['estado'] ?? dto['status']),
      mensaje: this.text(dto['mensaje'] ?? dto['message']),
      ventasPendientes: this.num(dto['ventasPendientes']),
      compensacionesPendientes: this.num(dto['compensacionesPendientes']),
      outboxPendientes: this.num(dto['outboxPendientes']),
      raw: dto,
    };
  }

  private mapearCompensacion(dto: Json): CompensacionPendiente {
    return {
      id: this.id(dto['id']) ?? 'sin-id',
      ventaId: this.id(dto['ventaId']),
      estado: this.text(dto['estado']),
      motivo: this.text(dto['motivo'] ?? dto['error']),
      reintentos: this.num(dto['reintentos']),
      fechaCreacion: this.text(dto['fechaCreacion'] ?? dto['createdAt']),
      raw: dto,
    };
  }

  private mapearOutbox(dto: Json): OutboxEvento {
    return {
      id: this.id(dto['id']) ?? 'sin-id',
      aggregateId: this.id(dto['aggregateId'] ?? dto['ventaId']),
      tipoEvento: this.text(dto['tipoEvento'] ?? dto['eventType']),
      estado: this.text(dto['estado']),
      reintentos: this.num(dto['reintentos']),
      fechaCreacion: this.text(dto['fechaCreacion'] ?? dto['createdAt']),
      raw: dto,
    };
  }

  private lista(response: unknown): Json[] {
    if (Array.isArray(response)) return response.filter(this.isRecord);
    if (!this.isRecord(response)) return [];
    for (const key of ['content', 'data', 'items', 'resultado', 'compensaciones', 'outbox']) {
      const value = response[key];
      if (Array.isArray(value)) return value.filter(this.isRecord);
      if (this.isRecord(value)) {
        const nested = value['content'] ?? value['items'];
        if (Array.isArray(nested)) return nested.filter(this.isRecord);
      }
    }
    return [];
  }

  private objeto(response: unknown): Json {
    if (!this.isRecord(response)) return {};
    for (const key of ['data', 'estado', 'resultado'])
      if (this.isRecord(response[key])) return response[key] as Json;
    return response;
  }

  private readonly isRecord = (value: unknown): value is Json =>
    typeof value === 'object' && value !== null && !Array.isArray(value);
  private id(value: unknown): string | number | undefined {
    return typeof value === 'string' || typeof value === 'number' ? value : undefined;
  }
  private text(value: unknown): string | undefined {
    return typeof value === 'string' || typeof value === 'number' ? String(value) : undefined;
  }
  private num(value: unknown): number | undefined {
    const parsed = Number(value);
    return Number.isFinite(parsed) ? parsed : undefined;
  }
}
