import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { finalize } from 'rxjs';
import { VentaResumen } from '../../../core/models/venta.model';
import { VentaService } from '../../../core/services/venta.service';

@Component({
  selector: 'app-admin-ventas',
  standalone: true,
  imports: [CurrencyPipe, DatePipe],
  templateUrl: './ventas.html',
  styleUrl: './ventas.scss',
})
export class VentasAdmin {
  private readonly service = inject(VentaService);
  readonly ventas = signal<VentaResumen[]>([]);
  readonly loading = signal(true);
  readonly error = signal('');
  readonly canal = signal('TODOS');
  readonly estado = signal('TODOS');
  readonly busqueda = signal('');
  readonly selected = signal<VentaResumen | null>(null);
  readonly filtradas = computed(() => {
    const query = this.busqueda().toLowerCase().trim();
    return this.ventas().filter(
      (venta) =>
        (this.canal() === 'TODOS' || venta.canalVenta?.toUpperCase() === this.canal()) &&
        (this.estado() === 'TODOS' || venta.estado?.toUpperCase() === this.estado()) &&
        (!query ||
          `${venta.id} ${venta.clienteNombre ?? ''} ${venta.estado ?? ''} ${venta.canalVenta ?? ''}`
            .toLowerCase()
            .includes(query)),
    );
  });
  readonly totalVisible = computed(() =>
    this.filtradas().reduce((total, venta) => total + (venta.total ?? 0), 0),
  );

  constructor() {
    this.cargar();
  }

  cargar(): void {
    this.loading.set(true);
    this.error.set('');
    this.service
      .listarVentas()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (ventas) => this.ventas.set(ventas),
        error: (error) =>
          this.error.set(
            error?.status === 401 || error?.status === 403
              ? 'Tu sesión no tiene permisos para consultar ventas.'
              : 'No pudimos conectar con el servicio de ventas.',
          ),
      });
  }

  clase(value?: string): string {
    return (value ?? 'pendiente').toLowerCase().replace(/_/g, '-');
  }
}
