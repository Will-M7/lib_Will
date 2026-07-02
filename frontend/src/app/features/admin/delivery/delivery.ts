import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs';
import { DeliverySolicitud, SeguimientoDelivery } from '../../../core/models/delivery.model';
import { DeliveryService } from '../../../core/services/delivery.service';

@Component({
  selector: 'app-admin-delivery',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './delivery.html',
  styleUrl: './delivery.scss',
})
export class DeliveryAdmin {
  private readonly service = inject(DeliveryService);
  readonly loading = signal(false);
  readonly error = signal('');
  readonly mensaje = signal('');
  readonly solicitudes = signal<DeliverySolicitud[]>([]);
  readonly seguimiento = signal<SeguimientoDelivery | null>(null);
  ventaId = '';
  motivoRechazo = 'Solicitud rechazada desde admin DEV.';

  constructor() {
    this.cargar();
  }

  cargar(): void {
    this.loading.set(true);
    this.error.set('');
    this.service.listarSolicitudesAdmin()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (items) => this.solicitudes.set(items),
        error: (e) => this.error.set(this.errorMessage(e, 'No se pudo cargar delivery.')),
      });
  }

  buscarSeguimiento(): void {
    if (!this.ventaId.trim()) return;
    this.service.obtenerSeguimiento(this.ventaId.trim()).subscribe({
      next: (value) => this.seguimiento.set(value),
      error: (e) => this.error.set(this.errorMessage(e, 'No se pudo consultar el seguimiento.')),
    });
  }

  aprobar(id: string | number): void {
    this.error.set('');
    this.mensaje.set('');
    this.service.aprobarSolicitudRepartidor(id).subscribe({
      next: () => {
        this.mensaje.set('Solicitud aprobada.');
        this.cargar();
      },
      error: (e) => this.error.set(this.errorMessage(e, 'No se pudo aprobar la solicitud.')),
    });
  }

  rechazar(id: string | number): void {
    this.error.set('');
    this.mensaje.set('');
    this.service.rechazarSolicitudRepartidor(id, this.motivoRechazo).subscribe({
      next: () => {
        this.mensaje.set('Solicitud rechazada.');
        this.cargar();
      },
      error: (e) => this.error.set(this.errorMessage(e, 'No se pudo rechazar la solicitud.')),
    });
  }

  private errorMessage(error: any, fallback: string): string {
    if (error?.status === 401 || error?.status === 403) return 'Tu sesion no tiene permisos para delivery.';
    return error?.error?.message ?? error?.error?.mensaje ?? fallback;
  }
}