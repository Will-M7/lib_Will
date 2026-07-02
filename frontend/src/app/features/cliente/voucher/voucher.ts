import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { Pago, VoucherDatos } from '../../../core/models/pago.model';
import { PagoService } from '../../../core/services/pago.service';

@Component({
  selector: 'app-voucher',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './voucher.html',
  styleUrl: './voucher.scss',
})
export class Voucher {
  private readonly pagoService = inject(PagoService);
  private readonly fb = inject(FormBuilder);
  readonly ventaId = inject(ActivatedRoute).snapshot.paramMap.get('ventaId');
  readonly archivo = signal<File | null>(null);
  readonly dragActive = signal(false);
  readonly loading = signal(false);
  readonly estadoLoading = signal(false);
  readonly error = signal('');
  readonly success = signal(false);
  readonly pago = signal<Pago | null>(null);
  readonly form = this.fb.group({
    metodoPago: this.fb.nonNullable.control('YAPE'),
    monto: this.fb.control<number | null>(null),
    numeroOperacion: this.fb.nonNullable.control(''),
    observacion: this.fb.nonNullable.control(''),
  });
  readonly tiposPermitidos = ['image/png', 'image/jpeg', 'application/pdf'];

  constructor() {
    if (this.ventaValida) this.consultarEstado(false);
  }

  get ventaValida(): boolean {
    return !!this.ventaId && !['undefined', 'null', 'sin-id'].includes(this.ventaId);
  }

  seleccionar(event: Event): void {
    const input = event.target as HTMLInputElement;
    this.validarArchivo(input.files?.[0] ?? null);
    input.value = '';
  }

  soltar(event: DragEvent): void {
    event.preventDefault();
    this.dragActive.set(false);
    this.validarArchivo(event.dataTransfer?.files?.[0] ?? null);
  }

  removerArchivo(): void {
    this.archivo.set(null);
    this.error.set('');
  }

  subir(): void {
    const archivo = this.archivo();
    if (!this.ventaValida) {
      this.error.set('No se encontró un ID de venta válido en la ruta.');
      return;
    }
    if (!archivo) {
      this.error.set('Selecciona una imagen PNG/JPG o un archivo PDF antes de continuar.');
      return;
    }
    this.loading.set(true);
    this.error.set('');
    this.success.set(false);
    const datos = this.datosVoucher();
    const request = this.pago()?.id
      ? this.pagoService.subirComprobantePago(this.pago()!.id!, archivo, datos)
      : this.pagoService.subirVoucher(this.ventaId!, archivo, datos);
    request.pipe(finalize(() => this.loading.set(false))).subscribe({
      next: (pago) => {
        this.pago.set(pago);
        this.success.set(true);
      },
      error: (error) =>
        this.error.set(
          error?.status === 0
            ? 'No pudimos conectar con el Gateway. Conserva tu archivo e inténtalo cuando el servicio esté disponible.'
            : (error?.error?.message ??
                error?.error?.mensaje ??
                'El voucher no pudo registrarse. Verifica el archivo o el contrato del endpoint e inténtalo nuevamente.'),
        ),
    });
  }

  consultarEstado(showError = true): void {
    if (!this.ventaValida) {
      if (showError) this.error.set('No se encontró un ID de venta válido.');
      return;
    }
    this.estadoLoading.set(true);
    if (showError) this.error.set('');
    this.pagoService
      .consultarEstadoPago(this.ventaId!)
      .pipe(finalize(() => this.estadoLoading.set(false)))
      .subscribe({
        next: (pago) => this.pago.set(pago),
        error: () => {
          if (showError)
            this.error.set(
              'Todavía no pudimos consultar el estado. El pago puede seguir pendiente de registro o el Gateway no está disponible.',
            );
        },
      });
  }

  claseEstado(): string {
    return (this.pago()?.estado ?? 'PENDIENTE').toLowerCase().replace(/_/g, '-');
  }

  etiquetaEstado(): string {
    return (this.pago()?.estado ?? 'PENDIENTE').replace(/_/g, ' ');
  }

  descripcionEstado(): string {
    switch (this.pago()?.estado) {
      case 'APROBADO':
        return 'Tu pago fue validado. El comprobante estará disponible en tu cuenta.';
      case 'RECHAZADO':
        return (
          this.pago()?.motivoRechazo ||
          'El voucher requiere una corrección antes de volver a enviarlo.'
        );
      case 'EN_REVISION':
        return 'El equipo está verificando la información del voucher.';
      default:
        return 'El pago está pendiente de validación o todavía no fue registrado.';
    }
  }

  private validarArchivo(file: File | null): void {
    this.error.set('');
    this.success.set(false);
    if (!file) return;
    if (!this.tiposPermitidos.includes(file.type)) {
      this.archivo.set(null);
      this.error.set('Formato no permitido. Usa una imagen PNG/JPG o un documento PDF.');
      return;
    }
    if (file.size > 10 * 1024 * 1024) {
      this.archivo.set(null);
      this.error.set('El archivo supera el límite de 10 MB.');
      return;
    }
    this.archivo.set(file);
  }

  private datosVoucher(): VoucherDatos {
    const value = this.form.getRawValue();
    return {
      metodoPago: value.metodoPago,
      monto: value.monto ?? undefined,
      numeroOperacion: value.numeroOperacion,
      observacion: value.observacion,
    };
  }
}
