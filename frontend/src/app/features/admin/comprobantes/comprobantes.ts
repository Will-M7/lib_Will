// comprobantes.ts
import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { finalize } from 'rxjs';
import { ComprobanteCliente } from '../../../core/models/comprobante.model';
import { ComprobanteService } from '../../../core/services/comprobante.service';

@Component({
  selector: 'app-admin-comprobantes',
  standalone: true,
  imports: [CurrencyPipe, DatePipe],
  templateUrl: './comprobantes.html',
  styleUrl: './comprobantes.scss',
})
export class ComprobantesAdmin {
  private readonly service = inject(ComprobanteService);
  readonly comprobantes = signal<ComprobanteCliente[]>([]);
  readonly loading = signal(true);
  readonly error = signal('');
  readonly tipo = signal('TODOS');
  readonly busqueda = signal('');
  readonly filtrados = computed(() => {
    const query = this.busqueda().trim().toLowerCase();
    return this.comprobantes().filter(
      (item) =>
        (this.tipo() === 'TODOS' || item.tipo?.toUpperCase() === this.tipo()) &&
        (!query ||
          `${item.numero ?? ''} ${item.ventaId ?? ''} ${item.clienteNombre ?? ''} ${item.tipo ?? ''}`
            .toLowerCase()
            .includes(query)),
    );
  });

  constructor() {
    this.cargar();
  }
  cargar(): void {
    this.loading.set(true);
    this.error.set('');
    this.service
      .listar()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (comprobantes) => this.comprobantes.set(comprobantes),
        error: (error) =>
          this.error.set(
            error?.status === 401 || error?.status === 403
              ? 'Tu sesión no tiene permisos para consultar comprobantes.'
              : 'No pudimos conectar con el servicio de comprobantes.',
          ),
      });
  }
}