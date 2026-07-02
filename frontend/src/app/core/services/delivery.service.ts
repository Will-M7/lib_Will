import { HttpClient, HttpResponse } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import {
  CotizacionDelivery,
  CrearSolicitudDeliveryInput,
  DeliverySolicitud,
  RepartidorPerfil,
  SeguimientoDelivery,
  UbicacionRepartidor,
} from '../models/delivery.model';

type Json = Record<string, unknown>;

@Injectable({ providedIn: 'root' })
export class DeliveryService {
  private readonly url = `${environment.apiUrl}/api/delivery`;
  constructor(private readonly http: HttpClient) {}

  obtenerPerfil(): Observable<RepartidorPerfil> {
    return this.http.get<unknown>(`${this.url}/repartidor/perfil`).pipe(map((r) => this.mapearPerfil(this.objeto(r))));
  }

  marcarDisponible(): Observable<RepartidorPerfil> {
    return this.http.post<unknown>(`${this.url}/repartidor/disponible`, {}).pipe(map((r) => this.mapearPerfil(this.objeto(r))));
  }

  marcarNoDisponible(): Observable<RepartidorPerfil> {
    return this.http.post<unknown>(`${this.url}/repartidor/no-disponible`, {}).pipe(map((r) => this.mapearPerfil(this.objeto(r))));
  }

  listarSolicitudesDisponibles(): Observable<DeliverySolicitud[]> {
    return this.http
      .get<unknown>(`${this.url}/repartidor/solicitudes-disponibles`)
      .pipe(map((r) => this.lista(r).map((i) => this.mapearSolicitud(i))));
  }

  aceptarSolicitud(id: string | number): Observable<DeliverySolicitud> {
    return this.http
      .post<unknown>(`${this.url}/solicitudes/${this.enc(id)}/aceptar`, {})
      .pipe(map((r) => this.mapearSolicitud(this.objeto(r))));
  }

  obtenerEntregaActiva(): Observable<DeliverySolicitud | null> {
    return this.http
      .get<unknown>(`${this.url}/repartidor/entrega-activa`, { observe: 'response' })
      .pipe(map((r) => this.mapearRespuestaOpcional(r)));
  }

  listarMisEntregas(): Observable<DeliverySolicitud[]> {
    return this.http
      .get<unknown>(`${this.url}/repartidor/mis-entregas`)
      .pipe(map((r) => this.lista(r).map((i) => this.mapearSolicitud(i))));
  }

  cambiarEstado(id: string | number, estado: 'en-tienda' | 'recogido' | 'en-camino' | 'entregado' | 'fallido'): Observable<DeliverySolicitud> {
    return this.http
      .patch<unknown>(`${this.url}/solicitudes/${this.enc(id)}/${estado}`, {})
      .pipe(map((r) => this.mapearSolicitud(this.objeto(r))));
  }

  actualizarUbicacion(ubicacion: UbicacionRepartidor): Observable<unknown> {
    return this.http.post<unknown>(`${this.url}/repartidor/ubicacion`, ubicacion);
  }

  obtenerSeguimiento(ventaId: string | number): Observable<SeguimientoDelivery> {
    return this.http
      .get<unknown>(`${this.url}/ventas/${this.enc(ventaId)}/seguimiento`)
      .pipe(map((r) => this.mapearSeguimiento(this.objeto(r))));
  }

  cotizarDelivery(
    ventaId: string | number,
    ubicacion: Pick<CrearSolicitudDeliveryInput, 'latitudEntrega' | 'longitudEntrega'>,
  ): Observable<CotizacionDelivery> {
    return this.http
      .post<unknown>(`${this.url}/ventas/${this.enc(ventaId)}/cotizar`, ubicacion)
      .pipe(map((r) => this.mapearCotizacion(this.objeto(r))));
  }

  solicitarDelivery(
    ventaId: string | number,
    input: CrearSolicitudDeliveryInput,
  ): Observable<DeliverySolicitud> {
    return this.http
      .post<unknown>(`${this.url}/ventas/${this.enc(ventaId)}/solicitar`, input)
      .pipe(map((r) => this.mapearSolicitud(this.objeto(r))));
  }

  listarSolicitudesAdmin(): Observable<DeliverySolicitud[]> {
    return this.http
      .get<unknown>(`${this.url}/admin/repartidores/solicitudes`)
      .pipe(map((r) => this.lista(r).map((i) => this.mapearSolicitud(i))));
  }

  aprobarSolicitudRepartidor(id: string | number): Observable<DeliverySolicitud> {
    return this.http
      .patch<unknown>(`${this.url}/admin/repartidores/solicitudes/${this.enc(id)}/aprobar`, {})
      .pipe(map((r) => this.mapearSolicitud(this.objeto(r))));
  }

  rechazarSolicitudRepartidor(id: string | number, motivo: string): Observable<DeliverySolicitud> {
    return this.http
      .patch<unknown>(`${this.url}/admin/repartidores/solicitudes/${this.enc(id)}/rechazar`, {
        motivo,
      })
      .pipe(map((r) => this.mapearSolicitud(this.objeto(r))));
  }

  listarMisDeliveries(): Observable<DeliverySolicitud[]> {
    return this.http
      .get<unknown>(`${this.url}/mis-deliveries`)
      .pipe(map((r) => this.lista(r).map((i) => this.mapearSolicitud(i))));
  }

  private mapearPerfil(dto: Json): RepartidorPerfil {
    const nombres = this.text(dto['nombres'] ?? dto['nombre']);
    const apellidos = this.text(dto['apellidos']);
    return {
      id: this.id(dto['id'] ?? dto['repartidorId']),
      usuarioId: this.id(dto['usuarioId']),
      nombre:
        this.text(dto['nombreCompleto'] ?? dto['username']) ??
        [nombres, apellidos].filter(Boolean).join(' ') ??
        nombres,
      apellidos,
      documento: this.text(dto['documento']),
      email: this.text(dto['email']),
      telefono: this.text(dto['telefono'] ?? dto['celular']),
      tipoVehiculo: this.text(dto['tipoVehiculo']),
      placa: this.text(dto['placa']),
      activo: this.bool(dto['activo']),
      disponible: this.bool(dto['disponible']),
      estado: this.text(dto['estado']),
      latitud: this.num(dto['latitudActual'] ?? dto['latitud']),
      longitud: this.num(dto['longitudActual'] ?? dto['longitud']),
      actualizadoEn: this.text(dto['ultimaActualizacionUbicacion'] ?? dto['actualizadoEn']),
      raw: dto,
    };
  }

  private mapearSolicitud(dto: Json): DeliverySolicitud {
    const repartidor = this.isRecord(dto['repartidor']) ? dto['repartidor'] : undefined;
    const cliente = this.isRecord(dto['cliente']) ? dto['cliente'] : undefined;
    return {
      id: this.id(dto['id'] ?? dto['solicitudId'] ?? dto['deliveryId']) ?? 'sin-id',
      usuarioId: this.id(dto['usuarioId']),
      ventaId: this.id(dto['ventaId']),
      codigoSeguimiento: this.text(dto['codigoSeguimiento']),
      estado: this.text(dto['estado']),
      direccionEntrega: this.text(dto['direccionEntrega'] ?? dto['direccion']),
      clienteNombre:
        this.text(dto['clienteNombre'] ?? dto['nombreReceptor'] ?? cliente?.['nombre']) ??
        [this.text(dto['nombres']), this.text(dto['apellidos'])].filter(Boolean).join(' '),
      repartidorNombre:
        this.text(dto['repartidorNombre'] ?? repartidor?.['nombre']) ??
        [this.text(dto['nombres']), this.text(dto['apellidos'])].filter(Boolean).join(' '),
      telefonoReceptor: this.text(dto['telefonoReceptor'] ?? dto['telefono']),
      montoOfrecido: this.num(dto['montoOfrecido']),
      distanciaKm: this.num(dto['distanciaKm']),
      fechaCreacion: this.text(dto['fechaCreacion'] ?? dto['createdAt']),
      raw: dto,
    };
  }

  private mapearSeguimiento(dto: Json): SeguimientoDelivery {
    const repartidor = this.isRecord(dto['repartidorAsignado']) ? dto['repartidorAsignado'] : undefined;
    const ubicacion = this.isRecord(dto['ubicacionActual']) ? dto['ubicacionActual'] : undefined;
    return {
      ventaId: this.id(dto['ventaId']),
      solicitudId: this.id(dto['solicitudId'] ?? dto['id']),
      estado: this.text(dto['estadoDelivery'] ?? dto['estado']),
      direccionEntrega: this.text(dto['direccionEntrega'] ?? dto['direccion']),
      repartidorNombre: this.text(dto['repartidorNombre'] ?? repartidor?.['nombres'] ?? repartidor?.['nombre']),
      repartidorTelefono: this.text(dto['repartidorTelefono'] ?? repartidor?.['telefono']),
      tipoVehiculo: this.text(repartidor?.['tipoVehiculo']),
      placa: this.text(repartidor?.['placa']),
      latitud: this.num(dto['latitud'] ?? ubicacion?.['latitud']),
      longitud: this.num(dto['longitud'] ?? ubicacion?.['longitud']),
      actualizadoEn: this.text(dto['actualizadoEn'] ?? dto['updatedAt'] ?? ubicacion?.['actualizadoEn']),
      raw: dto,
    };
  }

  private mapearCotizacion(dto: Json): CotizacionDelivery {
    return {
      ventaId: this.id(dto['ventaId']),
      tiendaId: this.id(dto['tiendaId']),
      distanciaKm: this.num(dto['distanciaKm']),
      precioSugerido: this.num(dto['precioSugerido']),
      raw: dto,
    };
  }

  private mapearRespuestaOpcional(response: HttpResponse<unknown>): DeliverySolicitud | null {
    if (response.status === 204 || response.body == null) return null;
    return this.mapearSolicitud(this.objeto(response.body));
  }

  private lista(response: unknown): Json[] {
    if (Array.isArray(response)) return response.filter(this.isRecord);
    if (!this.isRecord(response)) return [];
    for (const key of ['content', 'data', 'solicitudes', 'entregas', 'items', 'resultado']) {
      const value = response[key];
      if (Array.isArray(value)) return value.filter(this.isRecord);
      if (this.isRecord(value)) {
        const nested = value['content'] ?? value['items'] ?? value['solicitudes'] ?? value['entregas'];
        if (Array.isArray(nested)) return nested.filter(this.isRecord);
      }
    }
    return [];
  }

  private objeto(response: unknown): Json {
    if (!this.isRecord(response)) return {};
    for (const key of ['data', 'perfil', 'solicitud', 'entrega', 'seguimiento', 'resultado'])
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
  private bool(value: unknown): boolean | undefined {
    if (typeof value === 'boolean') return value;
    if (typeof value === 'string') return value.toLowerCase() === 'true' || value === '1';
    if (typeof value === 'number') return value === 1;
    return undefined;
  }
  private enc(value: string | number): string {
    return encodeURIComponent(String(value));
  }
}
