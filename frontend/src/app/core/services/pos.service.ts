import { HttpClient } from '@angular/common/http';
import { Injectable, signal } from '@angular/core';
import { map, Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ContextoPos, CrearVentaFisicaInput, VentaFisicaResultado } from '../models/pos.model';

type Dto = Record<string, unknown>;

@Injectable({ providedIn: 'root' })
export class PosService {
  private readonly url = `${environment.apiUrl}/api/ventas`;
  readonly contexto = signal<ContextoPos>({});

  constructor(private readonly http: HttpClient) {}

  crearVentaFisica(input: CrearVentaFisicaInput): Observable<VentaFisicaResultado> {
    return this.http
      .post<unknown>(this.url, this.construirPayloadFisico(input))
      .pipe(map((response) => this.mapearRespuestaVenta(this.extraerObjeto(response))));
  }

  /** Punto único de adaptación del contrato de venta física del Gateway. */
  construirPayloadFisico(input: CrearVentaFisicaInput): Record<string, unknown> {
    const payload: Record<string, unknown> = {
      tiendaId: input.tiendaId,
      terminalId: input.terminalId,
      canalVenta: 'FISICA',
      tipoComprobante: input.tipoComprobante,
      metodoPago: input.metodoPago,
      items: input.items.map((item) => ({
        productoId: item.producto.id,
        cantidad: item.cantidad,
      })),
    };
    if (input.tipoComprobante === 'FACTURA' && input.datosFactura) {
      payload['datosFactura'] = {
        ruc: input.datosFactura.ruc?.trim() || undefined,
        razonSocial: input.datosFactura.razonSocial?.trim() || undefined,
        direccionFiscal: input.datosFactura.direccionFiscal?.trim() || undefined,
      };
    }
    return payload;
  }

  mapearRespuestaVenta(dto: Dto): VentaFisicaResultado {
    const comprobante = this.esObjeto(dto['comprobante']) ? dto['comprobante'] : undefined;
    return {
      ventaId: this.id(dto['ventaId'] ?? dto['id'] ?? dto['codigo']) ?? 'sin-id',
      total: this.numero(dto['total'] ?? dto['montoTotal'] ?? dto['importeTotal']),
      tipoComprobante: this.texto(dto['tipoComprobante'] ?? comprobante?.['tipo']),
      comprobanteId: this.id(dto['comprobanteId'] ?? comprobante?.['id']),
      numeroComprobante: this.texto(dto['numeroComprobante'] ?? comprobante?.['numero']),
      fecha: this.texto(dto['fecha'] ?? dto['fechaVenta'] ?? dto['createdAt']),
      estado: this.texto(dto['estado'] ?? dto['estadoVenta'] ?? dto['status']),
      raw: dto,
    };
  }

  private extraerObjeto(response: unknown): Dto {
    if (typeof response === 'string' || typeof response === 'number') return { id: response };
    if (!this.esObjeto(response)) return {};
    for (const key of ['data', 'venta', 'resultado']) {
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
    return typeof value === 'string' || typeof value === 'number' ? String(value) : undefined;
  }
  private numero(value: unknown): number | undefined {
    const parsed = Number(value);
    return Number.isFinite(parsed) ? parsed : undefined;
  }
}
