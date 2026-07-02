import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { finalize } from 'rxjs';
import { Pago } from '../../../core/models/pago.model';
import { PagoService } from '../../../core/services/pago.service';

type ModalMode = 'detalle' | 'aprobar' | 'rechazar' | null;

@Component({
  selector: 'app-admin-pagos',
  standalone: true,
  imports: [CurrencyPipe, DatePipe],
  templateUrl: './pagos.html',
  styleUrl: './pagos.scss',
})
export class PagosAdmin {
  private readonly service = inject(PagoService);
  readonly pagos = signal<Pago[]>([]);
  readonly loading = signal(true);
  readonly actionLoading = signal(false);
  readonly error = signal('');
  readonly success = signal('');
  readonly filtro = signal('EN_REVISION');
  readonly busqueda = signal('');
  readonly selected = signal<Pago | null>(null);
  readonly modalMode = signal<ModalMode>(null);
  readonly motivo = signal('');
  readonly filtrados = computed(() => {
    const query = this.busqueda().trim().toLowerCase();
    const estado = this.filtro();
    return this.pagos().filter((pago) => {
      const texto =
        `${pago.id ?? ''} ${pago.ventaId ?? ''} ${pago.clienteNombre ?? ''} ${pago.numeroOperacion ?? ''} ${pago.estado}`.toLowerCase();
      return (estado === 'TODOS' || pago.estado === estado) && (!query || texto.includes(query));
    });
  });
  readonly filtros = [
    { value: 'TODOS', label: 'Todos' },
    { value: 'EN_REVISION', label: 'En revisión' },
    { value: 'APROBADO', label: 'Aprobados' },
    { value: 'RECHAZADO', label: 'Rechazados' },
  ];

  constructor() {
    this.cargar();
  }

  cargar(): void {
    this.loading.set(true);
    this.error.set('');
    this.service
      .listarPagos()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (pagos) => this.pagos.set(pagos),
        error: (error) =>
          this.error.set(
            error?.status === 401 || error?.status === 403
              ? 'Tu sesión no tiene permisos para consultar pagos. Vuelve a iniciar sesión con un rol administrador.'
              : 'No pudimos conectar con el servicio de pagos. Reintenta cuando el Gateway esté disponible.',
          ),
      });
  }

  abrir(pago: Pago, mode: ModalMode): void {
    this.selected.set(pago);
    this.modalMode.set(mode);
    this.motivo.set('');
    this.error.set('');
  }
  cerrar(): void {
    if (!this.actionLoading()) {
      this.selected.set(null);
      this.modalMode.set(null);
    }
  }

  confirmarAprobacion(): void {
    const pago = this.selected();
    if (!pago?.id) return;
    this.actionLoading.set(true);
    this.error.set('');
    this.service
      .aprobarPago(pago.id)
      .pipe(finalize(() => this.actionLoading.set(false)))
      .subscribe({
        next: (actualizado) => {
          this.actualizar(pago.id!, { ...pago, ...actualizado, estado: 'APROBADO' });
          this.success.set(`Pago #${pago.id} aprobado correctamente.`);
          this.cerrar();
          this.ocultarSuccess();
        },
        error: (error) => this.errorAccion(error, 'aprobar'),
      });
  }

  confirmarRechazo(): void {
    const pago = this.selected();
    const motivo = this.motivo().trim();
    if (!pago?.id) return;
    if (!motivo) {
      this.error.set('Escribe un motivo antes de rechazar el pago.');
      return;
    }
    this.actionLoading.set(true);
    this.error.set('');
    this.service
      .rechazarPago(pago.id, motivo)
      .pipe(finalize(() => this.actionLoading.set(false)))
      .subscribe({
        next: (actualizado) => {
          this.actualizar(pago.id!, {
            ...pago,
            ...actualizado,
            estado: 'RECHAZADO',
            motivoRechazo: actualizado.motivoRechazo ?? motivo,
          });
          this.success.set(`Pago #${pago.id} rechazado.`);
          this.cerrar();
          this.ocultarSuccess();
        },
        error: (error) => this.errorAccion(error, 'rechazar'),
      });
  }

  claseEstado(estado: string): string {
    return estado.toLowerCase().replace(/_/g, '-');
  }
  contar(estado: string): number {
    return estado === 'TODOS'
      ? this.pagos().length
      : this.pagos().filter((pago) => pago.estado === estado).length;
  }

  private actualizar(id: string | number, pago: Pago): void {
    this.pagos.update((items) =>
      items.map((item) => (String(item.id) === String(id) ? pago : item)),
    );
  }
  private errorAccion(error: { status?: number }, accion: string): void {
    this.error.set(
      error?.status === 401 || error?.status === 403
        ? `No tienes permisos para ${accion} este pago.`
        : `No fue posible ${accion} el pago. El estado no cambió.`,
    );
  }
  private ocultarSuccess(): void {
    window.setTimeout(() => this.success.set(''), 3500);
  }
}
