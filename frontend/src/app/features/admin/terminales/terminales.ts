import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { finalize, forkJoin } from 'rxjs';
import { Terminal, TerminalPayload } from '../../../core/models/terminal.model';
import { Tienda } from '../../../core/models/tienda.model';
import { TerminalService } from '../../../core/services/terminal.service';
import { TiendaService } from '../../../core/services/tienda.service';

type TerminalModal = 'crear' | 'editar' | 'ver' | 'eliminar' | null;
@Component({
  selector: 'app-admin-terminales',
  standalone: true,
  imports: [DatePipe, ReactiveFormsModule],
  templateUrl: './terminales.html',
  styleUrl: './terminales.scss',
})
export class TerminalesAdmin {
  private service = inject(TerminalService);
  private tiendasService = inject(TiendaService);
  private fb = inject(FormBuilder);
  readonly terminales = signal<Terminal[]>([]);
  readonly tiendas = signal<Tienda[]>([]);
  readonly loading = signal(true);
  readonly saving = signal(false);
  readonly error = signal('');
  readonly modalError = signal('');
  readonly success = signal('');
  readonly busqueda = signal('');
  readonly filtro = signal('TODAS');
  readonly tiendaId = signal(inject(ActivatedRoute).snapshot.queryParamMap.get('tiendaId') ?? '');
  readonly modal = signal<TerminalModal>(null);
  readonly selected = signal<Terminal | null>(null);
  readonly filtradas = computed(() => {
    const q = this.busqueda().trim().toLowerCase();
    return this.terminales().filter(
      (t) =>
        (!this.tiendaId() || String(t.tiendaId) === this.tiendaId()) &&
        (this.filtro() === 'TODAS' ||
          (this.filtro() === 'ACTIVAS' && t.activo !== false) ||
          (this.filtro() === 'INACTIVAS' && t.activo === false)) &&
        (!q || `${t.codigo ?? ''} ${t.nombre}`.toLowerCase().includes(q)),
    );
  });
  readonly form = this.fb.nonNullable.group({
    tiendaId: ['', Validators.required],
    codigo: ['', [Validators.required, Validators.maxLength(50)]],
    nombre: ['', Validators.maxLength(120)],
    descripcion: ['', Validators.maxLength(300)],
    activo: [true],
    tipo: ['POS'],
  });
  constructor() {
    this.cargar();
  }
  cargar(): void {
    this.loading.set(true);
    this.error.set('');
    forkJoin({ terminales: this.service.listar(), tiendas: this.tiendasService.listar() })
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (v) => {
          this.terminales.set(v.terminales);
          this.tiendas.set(v.tiendas);
        },
        error: (e) =>
          this.error.set(
            e?.status === 401 || e?.status === 403
              ? 'Tu sesión no tiene permisos para gestionar terminales.'
              : 'No pudimos conectar con terminales y tiendas.',
          ),
      });
  }
  abrirCrear(): void {
    this.selected.set(null);
    this.form.reset({
      tiendaId: this.tiendaId(),
      codigo: '',
      nombre: '',
      descripcion: '',
      activo: true,
      tipo: 'POS',
    });
    this.modalError.set('');
    this.modal.set('crear');
  }
  abrir(t: Terminal, m: TerminalModal): void {
    this.selected.set(t);
    this.modalError.set('');
    this.modal.set(m);
    if (m === 'editar')
      this.form.reset({
        tiendaId: String(t.tiendaId ?? ''),
        codigo: t.codigo ?? '',
        nombre: t.nombre,
        descripcion: t.descripcion ?? '',
        activo: t.activo !== false,
        tipo: t.tipo ?? 'POS',
      });
  }
  cerrar(force = false): void {
    if (force || !this.saving()) {
      this.modal.set(null);
      this.selected.set(null);
      this.modalError.set('');
    }
  }
  guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const mode = this.modal(),
      selected = this.selected(),
      payload = this.payload();
    this.saving.set(true);
    this.modalError.set('');
    const req =
      mode === 'editar' && selected
        ? this.service.actualizar(selected.id, payload)
        : this.service.crear(payload);
    req.pipe(finalize(() => this.saving.set(false))).subscribe({
      next: () => {
        this.success.set(
          mode === 'editar'
            ? 'Terminal actualizada correctamente.'
            : 'Terminal creada correctamente.',
        );
        this.cerrar(true);
        this.cargar();
        this.ocultar();
      },
      error: (e) =>
        this.modalError.set(
          e?.status === 401 || e?.status === 403
            ? 'No tienes permisos para guardar terminales.'
            : 'No fue posible guardar la terminal.',
        ),
    });
  }
  confirmarEliminar(): void {
    const t = this.selected();
    if (!t) return;
    this.saving.set(true);
    this.modalError.set('');
    this.service
      .eliminar(t.id)
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: () => {
          this.terminales.update((v) => v.filter((x) => String(x.id) !== String(t.id)));
          this.success.set('Terminal eliminada correctamente.');
          this.cerrar(true);
          this.ocultar();
        },
        error: (e) =>
          this.modalError.set(
            e?.status === 401 || e?.status === 403
              ? 'No tienes permisos para eliminar terminales.'
              : 'No fue posible eliminar la terminal. Puede requerir desactivación.',
          ),
      });
  }
  payload(): TerminalPayload {
    const v = this.form.getRawValue();
    return {
      tiendaId: v.tiendaId,
      codigo: v.codigo.trim(),
      nombre: v.nombre.trim() || undefined,
      descripcion: v.descripcion.trim() || undefined,
      activo: v.activo,
      tipo: v.tipo.trim() || undefined,
    };
  }
  tiendaNombre(id?: string | number): string {
    return this.tiendas().find((t) => String(t.id) === String(id))?.nombre ?? 'Tienda no informada';
  }
  contar(f: string): number {
    return f === 'TODAS'
      ? this.terminales().length
      : f === 'ACTIVAS'
        ? this.terminales().filter((t) => t.activo !== false).length
        : this.terminales().filter((t) => t.activo === false).length;
  }
  private ocultar(): void {
    window.setTimeout(() => this.success.set(''), 3200);
  }
}
