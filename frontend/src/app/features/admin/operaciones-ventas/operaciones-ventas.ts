import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { finalize, forkJoin } from 'rxjs';
import {
  CompensacionPendiente,
  EstadoOperacionesVenta,
  OutboxEvento,
} from '../../../core/models/operaciones-venta.model';
import { OperacionesVentaService } from '../../../core/services/operaciones-venta.service';

@Component({
  selector: 'app-operaciones-ventas',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './operaciones-ventas.html',
  styleUrl: './operaciones-ventas.scss',
})
export class OperacionesVentasAdmin {
  private readonly service = inject(OperacionesVentaService);
  readonly loading = signal(false);
  readonly actionLoading = signal(false);
  readonly error = signal('');
  readonly mensaje = signal('');
  readonly estado = signal<EstadoOperacionesVenta | null>(null);
  readonly compensaciones = signal<CompensacionPendiente[]>([]);
  readonly outbox = signal<OutboxEvento[]>([]);

  constructor() {
    this.cargar();
  }

  cargar(): void {
    this.loading.set(true);
    this.error.set('');
    forkJoin({
      estado: this.service.obtenerEstado(),
      compensaciones: this.service.listarCompensacionesPendientes(),
      outbox: this.service.listarOutbox(),
    })
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (data) => {
          this.estado.set(data.estado);
          this.compensaciones.set(data.compensaciones);
          this.outbox.set(data.outbox);
        },
        error: (e) =>
          this.error.set(this.errorMessage(e, 'No se pudieron cargar las operaciones de venta.')),
      });
  }

  reintentarCompensaciones(): void {
    this.actionLoading.set(true);
    this.mensaje.set('');
    this.service
      .reintentarCompensacionesElegibles()
      .pipe(finalize(() => this.actionLoading.set(false)))
      .subscribe({
        next: () => {
          this.mensaje.set('Compensaciones elegibles enviadas a reintento.');
          this.cargar();
        },
        error: (e) =>
          this.error.set(this.errorMessage(e, 'No se pudieron reintentar las compensaciones.')),
      });
  }

  procesarOutbox(): void {
    this.actionLoading.set(true);
    this.mensaje.set('');
    this.service
      .procesarOutboxPendientes()
      .pipe(finalize(() => this.actionLoading.set(false)))
      .subscribe({
        next: () => {
          this.mensaje.set('Outbox pendiente enviado a procesamiento.');
          this.cargar();
        },
        error: (e) => this.error.set(this.errorMessage(e, 'No se pudo procesar el outbox.')),
      });
  }

  private errorMessage(error: any, fallback: string): string {
    if (error?.status === 401 || error?.status === 403)
      return 'Tu sesion no tiene permisos para esta operacion.';
    return error?.error?.message ?? error?.error?.mensaje ?? fallback;
  }
}
