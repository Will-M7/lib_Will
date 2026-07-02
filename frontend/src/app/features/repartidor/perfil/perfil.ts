import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { finalize } from 'rxjs';
import { RepartidorPerfil } from '../../../core/models/delivery.model';
import { DeliveryService } from '../../../core/services/delivery.service';

@Component({
  selector: 'app-repartidor-perfil',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './perfil.html',
  styleUrl: './perfil.scss',
})
export class RepartidorPerfilPage {
  private readonly service = inject(DeliveryService);
  readonly perfil = signal<RepartidorPerfil | null>(null);
  readonly loading = signal(false);
  readonly error = signal('');
  readonly mensaje = signal('');

  constructor() {
    this.cargar();
  }

  cargar(): void {
    this.loading.set(true);
    this.error.set('');
    this.service.obtenerPerfil().pipe(finalize(() => this.loading.set(false))).subscribe({
      next: (perfil) => this.perfil.set(perfil),
      error: (e) => this.error.set(this.errorMessage(e, 'No se pudo cargar el perfil.')),
    });
  }

  disponible(value: boolean): void {
    const request = value ? this.service.marcarDisponible() : this.service.marcarNoDisponible();
    request.subscribe({
      next: (perfil) => {
        this.perfil.set(perfil);
        this.mensaje.set(value ? 'Marcado disponible.' : 'Marcado no disponible.');
      },
      error: (e) => this.error.set(this.errorMessage(e, 'No se pudo cambiar disponibilidad.')),
    });
  }

  private errorMessage(error: any, fallback: string): string {
    if (error?.status === 401 || error?.status === 403) return 'Tu sesion no tiene permisos de repartidor.';
    return error?.error?.message ?? error?.error?.mensaje ?? fallback;
  }
}
