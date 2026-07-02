import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../../core/auth/auth.service';
import { VentaResumen } from '../../../core/models/venta.model';
import { VentaService } from '../../../core/services/venta.service';

@Component({ selector: 'app-mis-compras', standalone: true, imports: [CurrencyPipe, DatePipe, RouterLink], templateUrl: './mis-compras.html', styleUrl: './mis-compras.scss' })
export class MisCompras {
  private readonly auth = inject(AuthService);
  private readonly ventaService = inject(VentaService);
  readonly clienteId = this.auth.getClienteId();
  readonly ventas = signal<VentaResumen[]>([]);
  readonly loading = signal(!!this.clienteId);
  readonly error = signal('');

  constructor() { if (this.clienteId) this.cargar(); }

  cargar(): void {
    if (!this.clienteId) return;
    this.loading.set(true); this.error.set('');
    this.ventaService.listarPorCliente(this.clienteId).subscribe({
      next: ventas => { this.ventas.set(ventas); this.loading.set(false); },
      error: () => { this.error.set('No pudimos consultar tus compras en este momento. Inténtalo nuevamente cuando el Gateway esté disponible.'); this.loading.set(false); },
    });
  }

  claseEstado(value?: string): string { return (value ?? 'pendiente').toLocaleLowerCase().replace(/[^a-z0-9]/g, '-'); }
  requiereVoucher(venta: VentaResumen): boolean {
    const estado = venta.estadoPago?.toUpperCase();
    return ['PENDIENTE', 'RECHAZADO'].includes(estado ?? '') || (!venta.pagoId && !estado);
  }
  tieneComprobante(venta: VentaResumen): boolean {
    return venta.estadoPago?.toUpperCase() === 'APROBADO' || !!venta.comprobanteId || !!venta.numeroComprobante;
  }
}
