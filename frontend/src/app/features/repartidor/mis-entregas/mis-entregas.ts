import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { finalize } from 'rxjs';
import { DeliverySolicitud } from '../../../core/models/delivery.model';
import { DeliveryService } from '../../../core/services/delivery.service';

@Component({
  selector: 'app-mis-entregas',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './mis-entregas.html',
  styleUrl: './mis-entregas.scss',
})
export class MisEntregas {
  private readonly service = inject(DeliveryService);
  readonly entregas = signal<DeliverySolicitud[]>([]);
  readonly loading = signal(false);
  readonly error = signal('');

  constructor() {
    this.cargar();
  }

  cargar(): void {
    this.loading.set(true);
    this.error.set('');
    this.service.listarMisEntregas().pipe(finalize(() => this.loading.set(false))).subscribe({
      next: (items) => this.entregas.set(items),
      error: (e) => this.error.set(e?.error?.message ?? e?.error?.mensaje ?? 'No se pudieron cargar tus entregas.'),
    });
  }
}
