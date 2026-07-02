import { CurrencyPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { AuthService } from '../../../core/auth/auth.service';
import { VentaResumen } from '../../../core/models/venta.model';
import { CarritoService } from '../../../core/services/carrito.service';
import { VentaService } from '../../../core/services/venta.service';

@Component({
  selector: 'app-checkout',
  standalone: true,
  imports: [CurrencyPipe, RouterLink],
  templateUrl: './checkout.html',
  styleUrl: './checkout.scss',
})
export class Checkout {
  /** Contexto DEV confirmado por los datos seed; queda visible en el resumen. */
  readonly tiendaId = 1;
  readonly metodoPago = 'YAPE';
  private readonly auth = inject(AuthService);
  private readonly ventaService = inject(VentaService);
  readonly carrito = inject(CarritoService);
  readonly user = this.auth.getCurrentUser();
  readonly clienteId = this.auth.getClienteId();
  readonly loading = signal(false);
  readonly error = signal('');
  readonly ventaCreada = signal<VentaResumen | null>(null);

  confirmar(): void {
    if (!this.clienteId) {
      this.error.set(
        'No se encontró cliente asociado al usuario. Inicia sesión con un cliente demo.',
      );
      return;
    }
    if (!this.carrito.items().length) {
      this.error.set('Tu carrito está vacío. Agrega productos antes de confirmar.');
      return;
    }
    this.loading.set(true);
    this.error.set('');
    this.ventaService
      .crearVentaOnline({
        clienteId: this.clienteId,
        tiendaId: this.tiendaId,
        metodoPago: this.metodoPago,
        tipoComprobante: 'BOLETA',
        lineas: this.carrito
          .items()
          .map((item) => ({ productoId: item.producto.id, cantidad: item.cantidad })),
      })
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (venta) => {
          this.ventaCreada.set(venta);
          this.carrito.vaciar();
        },
        error: (error) =>
          this.error.set(
            error?.status === 0
              ? 'No pudimos conectar con el Gateway. Tu carrito sigue guardado para intentarlo después.'
              : (error?.error?.message ??
                  error?.error?.mensaje ??
                  'No fue posible crear la venta. Revisa la disponibilidad e inténtalo nuevamente.'),
          ),
      });
  }
}
