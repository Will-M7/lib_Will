import { DatePipe, JsonPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuditoriaRegistro } from '../../../core/models/auditoria.model';
import { AuditoriaService } from '../../../core/services/auditoria.service';

@Component({
  selector: 'app-auditoria-admin',
  standalone: true,
  imports: [FormsModule, DatePipe, JsonPipe],
  templateUrl: './auditoria.html',
  styleUrl: './auditoria.scss',
})
export class AuditoriaAdmin {
  private readonly service = inject(AuditoriaService);
  readonly registros = signal<AuditoriaRegistro[]>([]);
  readonly loading = signal(true);
  readonly error = signal('');
  readonly detalle = signal<AuditoriaRegistro | null>(null);
  readonly busqueda = signal('');
  modulo = '';
  accion = '';
  desde = '';
  hasta = '';

  readonly modulos = computed(() =>
    [
      ...new Set(
        this.registros()
          .map((item) => item.modulo)
          .filter(Boolean),
      ),
    ].sort(),
  );
  readonly acciones = computed(() =>
    [
      ...new Set(
        this.registros()
          .map((item) => item.accion)
          .filter(Boolean),
      ),
    ].sort(),
  );
  readonly filtrados = computed(() => {
    const query = this.busqueda().trim().toLocaleLowerCase('es');
    return this.registros().filter(
      (item) =>
        !query ||
        `${item.usuarioNombre ?? ''} ${item.usuarioEmail ?? ''} ${item.accion} ${item.modulo} ${item.entidad ?? ''} ${item.entidadId ?? ''} ${item.descripcion ?? ''}`
          .toLocaleLowerCase('es')
          .includes(query),
    );
  });

  constructor() {
    this.cargar();
  }

  cargar(): void {
    this.loading.set(true);
    this.error.set('');
    this.service
      .filtrar({ modulo: this.modulo, accion: this.accion, desde: this.desde, hasta: this.hasta })
      .subscribe({
        next: (registros) => {
          this.registros.set(registros);
          this.loading.set(false);
        },
        error: (error: HttpErrorResponse) => {
          this.error.set(this.mensajeError(error));
          this.loading.set(false);
        },
      });
  }

  limpiar(): void {
    this.modulo = '';
    this.accion = '';
    this.desde = '';
    this.hasta = '';
    this.busqueda.set('');
    this.cargar();
  }

  abrir(item: AuditoriaRegistro): void {
    this.detalle.set(item);
  }

  cerrar(): void {
    this.detalle.set(null);
  }

  usuario(item: AuditoriaRegistro): string {
    return (
      item.usuarioNombre ||
      item.usuarioEmail ||
      (item.usuarioId ? `Usuario ${item.usuarioId}` : 'Sistema')
    );
  }

  claseResultado(value?: string): string {
    const estado = value?.toUpperCase() ?? 'INFORMACION';
    return estado.includes('ERROR') || estado.includes('FALL') || estado.includes('RECHAZ')
      ? 'error'
      : estado.includes('EXITO') || estado.includes('OK') || estado.includes('SUCCESS')
        ? 'success'
        : 'info';
  }

  private mensajeError(error: HttpErrorResponse): string {
    if (error.status === 401 || error.status === 403)
      return 'Tu sesión no tiene permisos para consultar la auditoría.';
    return 'No se pudo cargar el registro de auditoría. Verifica la conexión con el Gateway.';
  }
}
