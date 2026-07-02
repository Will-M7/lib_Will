import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { map, Observable, switchMap, throwError } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Pago, VoucherDatos } from '../models/pago.model';

type Json = Record<string, unknown>;

@Injectable({ providedIn: 'root' })
export class PagoService {
  private readonly url = `${environment.apiUrl}/api/pagos`;
  constructor(private readonly http: HttpClient) {}

  listarPagos(): Observable<Pago[]> {
    return this.http
      .get<unknown>(this.url)
      .pipe(map((response) => this.extraerLista(response).map((item) => this.mapearPago(item))));
  }

  listarPagosEnRevision(): Observable<Pago[]> {
    const params = new HttpParams().set('estadoPago', 'EN_REVISION');
    return this.http
      .get<unknown>(this.url, { params })
      .pipe(map((response) => this.extraerLista(response).map((item) => this.mapearPago(item))));
  }

  obtenerPagoPorId(id: string | number): Observable<Pago> {
    return this.http
      .get<unknown>(`${this.url}/${encodeURIComponent(String(id))}`)
      .pipe(map((response) => this.mapearPago(response)));
  }

  aprobarPago(pagoId: string | number, datos: Record<string, unknown> = {}): Observable<Pago> {
    return this.http
      .patch<unknown>(`${this.url}/${encodeURIComponent(String(pagoId))}/aprobar`, datos)
      .pipe(map((response) => this.mapearAccion(response, pagoId, 'APROBADO')));
  }

  rechazarPago(pagoId: string | number, motivo: string): Observable<Pago> {
    return this.http
      .patch<unknown>(`${this.url}/${encodeURIComponent(String(pagoId))}/rechazar`, {
        observacionRevision: motivo,
      })
      .pipe(map((response) => this.mapearAccion(response, pagoId, 'RECHAZADO')));
  }

  obtenerVoucherUrl(pagoId: string | number): Observable<string | null> {
    return this.obtenerPagoPorId(pagoId).pipe(map((pago) => pago.voucherUrl ?? null));
  }

  /** Endpoint principal DEV. Angular asigna automáticamente el boundary multipart. */
  subirVoucher(
    ventaId: string | number,
    archivo: File,
    datos: VoucherDatos = {},
  ): Observable<Pago> {
    return this.http
      .post<unknown>(`${this.url}/ventas/${encodeURIComponent(String(ventaId))}`, {
        metodoPago: datos.metodoPago ?? 'YAPE',
        monto: datos.monto,
        referenciaOperacion: datos.numeroOperacion?.trim() || undefined,
        observacionCliente: datos.observacion?.trim() || undefined,
      })
      .pipe(
        map((response) => this.mapearPago(response, ventaId)),
        switchMap((pago) =>
          pago.id !== undefined
            ? this.subirComprobantePago(pago.id, archivo, datos)
            : throwError(() => new Error('El backend no devolvió el ID del pago creado.')),
        ),
      );
  }

  /** Variante centralizada para contratos que primero crean el pago y luego adjuntan el archivo. */
  subirComprobantePago(
    pagoId: string | number,
    archivo: File,
    datos: VoucherDatos = {},
  ): Observable<Pago> {
    const formData = this.construirVoucherFormData(archivo, datos);
    return this.http
      .post<unknown>(`${this.url}/${encodeURIComponent(String(pagoId))}/comprobante`, formData)
      .pipe(map((response) => this.mapearPago(response)));
  }

  registrarPagoRapido(codigoSeguimiento: string, datos: VoucherDatos = {}): Observable<Pago> {
    return this.http
      .post<unknown>(`${this.url}/online/rapida/${encodeURIComponent(codigoSeguimiento)}`, {
        metodoPago: datos.metodoPago ?? 'YAPE',
        monto: datos.monto,
        referenciaOperacion: datos.numeroOperacion?.trim() || undefined,
        observacionCliente: datos.observacion?.trim() || undefined,
      })
      .pipe(map((response) => this.mapearPago(response)));
  }

  subirComprobantePagoRapido(
    codigoSeguimiento: string,
    pagoId: string | number,
    archivo: File,
    datos: VoucherDatos = {},
  ): Observable<Pago> {
    return this.http
      .post<unknown>(
        `${this.url}/online/rapida/${encodeURIComponent(codigoSeguimiento)}/${encodeURIComponent(String(pagoId))}/comprobante`,
        this.construirVoucherFormData(archivo, datos),
      )
      .pipe(map((response) => this.mapearPago(response)));
  }

  consultarPagoPorVenta(ventaId: string | number): Observable<Pago> {
    return this.http
      .get<unknown>(`${this.url}/ventas/${encodeURIComponent(String(ventaId))}`)
      .pipe(map((response) => this.mapearPago(response, ventaId)));
  }

  consultarEstadoPago(ventaId: string | number): Observable<Pago> {
    return this.consultarPagoPorVenta(ventaId);
  }

  obtenerComprobantePago(pagoId: string | number): Observable<Blob> {
    return this.http.get(`${this.url}/${encodeURIComponent(String(pagoId))}/comprobante`, {
      responseType: 'blob',
    });
  }

  construirVoucherFormData(archivo: File, datos: VoucherDatos = {}): FormData {
    const formData = new FormData();
    formData.append('archivo', archivo, archivo.name);
    if (datos.numeroOperacion?.trim())
      formData.append('numeroOperacion', datos.numeroOperacion.trim());
    if (datos.observacion?.trim()) formData.append('observacion', datos.observacion.trim());
    if (datos.monto !== undefined) formData.append('monto', String(datos.monto));
    formData.append('metodoPago', datos.metodoPago ?? 'YAPE');
    return formData;
  }

  private mapearPago(response: unknown, ventaIdFallback?: string | number): Pago {
    const dto = this.extraerObjeto(response);
    const comprobante = this.isRecord(dto['comprobante']) ? dto['comprobante'] : undefined;
    const cliente = this.isRecord(dto['cliente']) ? dto['cliente'] : undefined;
    const estado = this.normalizarEstado(
      dto['estadoPago'] ?? dto['estado'] ?? dto['status'] ?? dto['pagoEstado'],
    );
    return {
      id: this.idValue(dto['id'] ?? dto['pagoId']),
      ventaId:
        this.idValue(
          dto['ventaId'] ?? (this.isRecord(dto['venta']) ? dto['venta']['id'] : undefined),
        ) ?? ventaIdFallback,
      clienteId: this.idValue(dto['clienteId'] ?? cliente?.['id']),
      clienteNombre: this.textValue(
        dto['clienteNombre'] ?? cliente?.['nombre'] ?? cliente?.['username'] ?? cliente?.['email'],
      ),
      estado,
      monto: this.numberValue(dto['monto'] ?? dto['total'] ?? dto['importe']),
      metodoPago: this.textValue(dto['metodoPago'] ?? dto['metodo'] ?? dto['tipoPago']),
      numeroOperacion: this.textValue(
        dto['referenciaOperacion'] ??
          dto['numeroOperacion'] ??
          dto['numeroTransaccion'] ??
          dto['operacion'],
      ),
      voucherUrl: this.textValue(dto['voucherUrl'] ?? dto['urlVoucher'] ?? dto['comprobanteUrl']),
      fechaPago: this.textValue(dto['fechaPago'] ?? dto['paidAt']),
      fechaRegistro: this.textValue(
        dto['fechaRegistro'] ?? dto['createdAt'] ?? dto['fechaCreacion'],
      ),
      observacion: this.textValue(
        dto['observacionCliente'] ?? dto['observacion'] ?? dto['comentario'],
      ),
      motivoRechazo: this.textValue(
        dto['motivoRechazo'] ??
          dto['razonRechazo'] ??
          dto['observacionRechazo'] ??
          (estado === 'RECHAZADO' ? dto['observacionRevision'] : undefined),
      ),
      comprobanteId: this.idValue(dto['comprobanteId'] ?? comprobante?.['id']),
      raw: dto,
    };
  }

  private mapearAccion(response: unknown, pagoId: string | number, estadoFallback: string): Pago {
    const pago = this.mapearPago(response);
    return {
      ...pago,
      id: pago.id ?? pagoId,
      estado: pago.raw && pago.estado !== 'PENDIENTE' ? pago.estado : estadoFallback,
    };
  }

  private extraerObjeto(response: unknown): Json {
    if (Array.isArray(response)) return response.find(this.isRecord) ?? {};
    if (typeof response === 'string' || typeof response === 'number') return { id: response };
    if (!this.isRecord(response)) return {};
    for (const key of ['data', 'pago', 'resultado'])
      if (this.isRecord(response[key])) return response[key] as Json;
    return response;
  }

  private extraerLista(response: unknown): Json[] {
    if (Array.isArray(response)) return response.filter(this.isRecord);
    if (!this.isRecord(response)) return [];
    for (const key of ['content', 'data', 'pagos', 'items', 'resultado']) {
      const value = response[key];
      if (Array.isArray(value)) return value.filter(this.isRecord);
      if (this.isRecord(value)) {
        const nested = value['content'] ?? value['items'] ?? value['pagos'];
        if (Array.isArray(nested)) return nested.filter(this.isRecord);
      }
    }
    return [];
  }

  private normalizarEstado(value: unknown): string {
    const estado = this.textValue(value)?.trim().toUpperCase().replace(/[ -]+/g, '_');
    if (estado === 'REVISION' || estado === 'EN_REVISIÓN' || estado === 'EN_REVISION_PAGO')
      return 'EN_REVISION';
    return estado || 'PENDIENTE';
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
