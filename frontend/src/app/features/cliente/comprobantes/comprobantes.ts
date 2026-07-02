import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/auth/auth.service';
import { ComprobanteCliente } from '../../../core/models/comprobante.model';
import { ComprobanteService } from '../../../core/services/comprobante.service';

@Component({ selector: 'app-comprobantes-cliente', standalone: true, imports: [CurrencyPipe, DatePipe, RouterLink], templateUrl: './comprobantes.html', styleUrl: './comprobantes.scss' })
export class ComprobantesCliente {
  private readonly auth = inject(AuthService);
  private readonly service = inject(ComprobanteService);
  readonly user = this.auth.getCurrentUser();
  readonly clienteId = this.auth.getClienteId();
  readonly ventaSeleccionada = inject(ActivatedRoute).snapshot.queryParamMap.get('ventaId');
  readonly comprobantes = signal<ComprobanteCliente[]>([]);
  readonly loading = signal(!!this.clienteId);
  readonly error = signal('');

  constructor() { if (this.clienteId) this.cargar(); }

  cargar(): void {
    if (!this.clienteId) return;
    this.loading.set(true); this.error.set('');
    this.service.listarPorCliente(this.clienteId).subscribe({
      next: comprobantes => { this.comprobantes.set(comprobantes); this.loading.set(false); },
      error: () => { this.error.set('No pudimos consultar los comprobantes. Cuando el Gateway esté disponible podrás reintentar sin perder información.'); this.loading.set(false); },
    });
  }
}
