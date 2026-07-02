import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { finalize } from 'rxjs';
import { DeliverySolicitud } from '../../../core/models/delivery.model';
import { DeliveryService } from '../../../core/services/delivery.service';

@Component({
  selector: 'app-repartidor-solicitudes',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './solicitudes.html',
  styleUrl: './solicitudes.scss',
})
export class RepartidorSolicitudes {
  private readonly service = inject(DeliveryService);
  readonly solicitudes = signal<DeliverySolicitud[]>([]);
  readonly loading = signal(false);
  readonly error = signal('');
  readonly mensaje = signal('');

  constructor() {
    this.cargar();
  }

  cargar(): void {
    this.loading.set(true);
    this.error.set('');
    this.service.listarSolicitudesDisponibles().pipe(finalize(() => this.loading.set(false))).subscribe({
      next: (items) => this.solicitudes.set(items),
      error: (e) => this.error.set(this.errorMessage(e, 'No se pudieron cargar solicitudes.')),
    });
  }

  aceptar(id: string | number): void {
    this.service.aceptarSolicitud(id).subscribe({
      next: () => {
        this.mensaje.set('Solicitud aceptada.');
        this.cargar();
      },
      error: (e) => this.error.set(this.errorMessage(e, 'No se pudo aceptar la solicitud.')),
    });
  }

  private errorMessage(error: any, fallback: string): string {
    if (error?.status === 401 || error?.status === 403) return 'Tu sesion no tiene permisos de repartidor.';
    return error?.error?.message ?? error?.error?.mensaje ?? fallback;
  }
}
