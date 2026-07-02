import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs';
import { DeliverySolicitud } from '../../../core/models/delivery.model';
import { DeliveryService } from '../../../core/services/delivery.service';

@Component({
  selector: 'app-entrega-activa',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './entrega-activa.html',
  styleUrl: './entrega-activa.scss',
})
export class EntregaActiva {
  private readonly service = inject(DeliveryService);
  readonly entrega = signal<DeliverySolicitud | null>(null);
  readonly loading = signal(false);
  readonly error = signal('');
  readonly mensaje = signal('');
  latitud = '';
  longitud = '';

  constructor() {
    this.cargar();
  }

  cargar(): void {
    this.loading.set(true);
    this.error.set('');
    this.mensaje.set('');
    this.service.obtenerEntregaActiva().pipe(finalize(() => this.loading.set(false))).subscribe({
      next: (item) => {
        this.entrega.set(item);
        if (!item) this.mensaje.set('No tienes una entrega activa.');
      },
      error: (e) => this.error.set(this.errorMessage(e, 'No se pudo cargar la entrega activa.')),
    });
  }

  cambiar(estado: 'en-tienda' | 'recogido' | 'en-camino' | 'entregado' | 'fallido'): void {
    const entrega = this.entrega();
    if (!entrega) return;
    this.service.cambiarEstado(entrega.id, estado).subscribe({
      next: (item) => {
        this.entrega.set(item);
        this.mensaje.set('Estado actualizado.');
      },
      error: (e) => this.error.set(this.errorMessage(e, 'No se pudo cambiar el estado.')),
    });
  }

  actualizarUbicacion(): void {
    const latitud = Number(this.latitud);
    const longitud = Number(this.longitud);
    if (!Number.isFinite(latitud) || !Number.isFinite(longitud)) {
      this.error.set('Ingresa latitud y longitud validas.');
      return;
    }
    this.service.actualizarUbicacion({ latitud, longitud }).subscribe({
      next: () => this.mensaje.set('Ubicacion actualizada.'),
      error: (e) => this.error.set(this.errorMessage(e, 'No se pudo actualizar ubicacion.')),
    });
  }

  private errorMessage(error: any, fallback: string): string {
    if (error?.status === 401 || error?.status === 403) return 'Tu sesion no tiene permisos de repartidor.';
    return error?.error?.message ?? error?.error?.mensaje ?? fallback;
  }
}
