import { CommonModule } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CotizacionDelivery, DeliverySolicitud, SeguimientoDelivery } from '../../../core/models/delivery.model';
import { DeliveryService } from '../../../core/services/delivery.service';

@Component({
  selector: 'app-seguimiento-delivery',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './seguimiento-delivery.html',
  styleUrl: './seguimiento-delivery.scss',
})
export class SeguimientoDeliveryCliente {
  private readonly service = inject(DeliveryService);
  readonly seguimiento = signal<SeguimientoDelivery | null>(null);
  readonly cotizacion = signal<CotizacionDelivery | null>(null);
  readonly solicitud = signal<DeliverySolicitud | null>(null);
  readonly loading = signal(false);
  readonly enviando = signal(false);
  readonly error = signal('');
  readonly mensaje = signal('');
  ventaId = '';
  nombreReceptor = '';
  telefonoReceptor = '';
  direccionEntrega = '';
  referenciaEntrega = '';
  latitudEntrega = '-12.0464';
  longitudEntrega = '-77.0428';
  montoOfrecido = '';

  buscar(): void {
    if (!this.ventaId.trim()) {
      this.error.set('Ingresa un ID de venta.');
      return;
    }
    this.loading.set(true);
    this.error.set('');
    this.service.obtenerSeguimiento(this.ventaId.trim()).subscribe({
      next: (value) => {
        this.seguimiento.set(value);
        this.loading.set(false);
      },
      error: (e) => {
        this.error.set(e?.error?.message ?? e?.error?.mensaje ?? 'No se pudo consultar el seguimiento.');
        this.loading.set(false);
      },
    });
  }

  cotizar(): void {
    if (!this.validarVentaYUbicacion()) return;
    this.loading.set(true);
    this.error.set('');
    this.mensaje.set('');
    this.service
      .cotizarDelivery(this.ventaId.trim(), {
        latitudEntrega: Number(this.latitudEntrega),
        longitudEntrega: Number(this.longitudEntrega),
      })
      .subscribe({
        next: (value) => {
          this.cotizacion.set(value);
          if (!this.montoOfrecido && value.precioSugerido !== undefined) {
            this.montoOfrecido = String(value.precioSugerido);
          }
          this.loading.set(false);
        },
        error: (e) => {
          this.error.set(this.errorMessage(e, 'No se pudo cotizar el delivery.'));
          this.loading.set(false);
        },
      });
  }

  solicitar(): void {
    if (!this.validarVentaYUbicacion()) return;
    if (!this.nombreReceptor.trim() || !this.telefonoReceptor.trim() || !this.direccionEntrega.trim()) {
      this.error.set('Completa receptor, telefono y direccion.');
      return;
    }
    const monto = Number(this.montoOfrecido);
    if (!Number.isFinite(monto) || monto <= 0) {
      this.error.set('Ingresa un monto ofrecido valido.');
      return;
    }
    this.enviando.set(true);
    this.error.set('');
    this.mensaje.set('');
    this.service
      .solicitarDelivery(this.ventaId.trim(), {
        nombreReceptor: this.nombreReceptor.trim(),
        telefonoReceptor: this.telefonoReceptor.trim(),
        direccionEntrega: this.direccionEntrega.trim(),
        referenciaEntrega: this.referenciaEntrega.trim() || undefined,
        latitudEntrega: Number(this.latitudEntrega),
        longitudEntrega: Number(this.longitudEntrega),
        montoOfrecido: monto,
      })
      .subscribe({
        next: (value) => {
          this.solicitud.set(value);
          this.mensaje.set('Solicitud delivery registrada.');
          this.enviando.set(false);
        },
        error: (e) => {
          this.error.set(this.errorMessage(e, 'No se pudo solicitar delivery.'));
          this.enviando.set(false);
        },
      });
  }

  private validarVentaYUbicacion(): boolean {
    if (!this.ventaId.trim()) {
      this.error.set('Ingresa un ID de venta.');
      return false;
    }
    const latitud = Number(this.latitudEntrega);
    const longitud = Number(this.longitudEntrega);
    if (!Number.isFinite(latitud) || !Number.isFinite(longitud)) {
      this.error.set('Ingresa latitud y longitud validas.');
      return false;
    }
    return true;
  }

  private errorMessage(error: any, fallback: string): string {
    if (error?.status === 401 || error?.status === 403) return 'Tu sesion no tiene permisos para esta operacion.';
    return error?.error?.message ?? error?.error?.mensaje ?? fallback;
  }
}
