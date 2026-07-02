import { Component, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { Tienda, TiendaPayload } from '../../../core/models/tienda.model';
import { TiendaService } from '../../../core/services/tienda.service';

type StoreModal = 'crear' | 'editar' | 'ver' | 'eliminar' | null;
@Component({
  selector: 'app-admin-tiendas',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './tiendas.html',
  styleUrl: './tiendas.scss',
})
export class TiendasAdmin {
  private readonly service = inject(TiendaService);
  private readonly fb = inject(FormBuilder);
  readonly tiendas = signal<Tienda[]>([]);
  readonly loading = signal(true);
  readonly saving = signal(false);
  readonly error = signal('');
  readonly modalError = signal('');
  readonly success = signal('');
  readonly filtro = signal('TODAS');
  readonly busqueda = signal('');
  readonly modal = signal<StoreModal>(null);
  readonly selected = signal<Tienda | null>(null);
  readonly filtros = [
    { value: 'TODAS', label: 'Todas' },
    { value: 'ACTIVAS', label: 'Activas' },
    { value: 'INACTIVAS', label: 'Inactivas' },
    { value: 'ONLINE', label: 'Online' },
    { value: 'OFFLINE', label: 'Offline' },
  ];
  readonly filtradas = computed(() => {
    const q = this.busqueda().trim().toLowerCase();
    return this.tiendas().filter((t) => {
      const f = this.filtro();
      const ok =
        f === 'TODAS' ||
        (f === 'ACTIVAS' && t.activa !== false) ||
        (f === 'INACTIVAS' && t.activa === false) ||
        (f === 'ONLINE' && t.online === true) ||
        (f === 'OFFLINE' && t.online !== true);
      return (
        ok && (!q || `${t.nombre} ${t.codigo ?? ''} ${t.direccion ?? ''}`.toLowerCase().includes(q))
      );
    });
  });
  readonly form = this.fb.nonNullable.group({
    codigo: ['', Validators.maxLength(50)],
    nombre: ['', [Validators.required, Validators.maxLength(150)]],
    direccion: ['', Validators.maxLength(250)],
    telefono: ['', Validators.maxLength(30)],
    ciudad: ['', Validators.maxLength(100)],
    distrito: ['', Validators.maxLength(100)],
    estado: ['OPERATIVA'],
    activa: [true],
    online: [false],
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
        next: (v) => this.tiendas.set(v),
        error: (e) =>
          this.error.set(
            e?.status === 401 || e?.status === 403
              ? 'Tu sesión no tiene permisos para gestionar tiendas.'
              : 'No pudimos conectar con el servicio de tiendas.',
          ),
      });
  }
  abrirCrear(): void {
    this.selected.set(null);
    this.form.reset({
      codigo: '',
      nombre: '',
      direccion: '',
      telefono: '',
      ciudad: '',
      distrito: '',
      estado: 'OPERATIVA',
      activa: true,
      online: false,
    });
    this.modalError.set('');
    this.modal.set('crear');
  }
  abrir(t: Tienda, m: StoreModal): void {
    this.selected.set(t);
    this.modalError.set('');
    this.modal.set(m);
    if (m === 'editar')
      this.form.reset({
        codigo: t.codigo ?? '',
        nombre: t.nombre,
        direccion: t.direccion ?? '',
        telefono: t.telefono ?? '',
        ciudad: t.ciudad ?? '',
        distrito: t.distrito ?? '',
        estado: t.estado ?? 'OPERATIVA',
        activa: t.activa !== false,
        online: t.online === true,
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
          mode === 'editar' ? 'Tienda actualizada correctamente.' : 'Tienda creada correctamente.',
        );
        this.cerrar(true);
        this.cargar();
        this.ocultar();
      },
      error: (e) =>
        this.modalError.set(
          e?.status === 401 || e?.status === 403
            ? 'No tienes permisos para guardar tiendas.'
            : 'No fue posible guardar la tienda. Revisa los datos y el contrato del backend.',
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
          this.tiendas.update((v) => v.filter((x) => String(x.id) !== String(t.id)));
          this.success.set('Tienda eliminada correctamente.');
          this.cerrar(true);
          this.ocultar();
        },
        error: (e) =>
          this.modalError.set(
            e?.status === 401 || e?.status === 403
              ? 'No tienes permisos para eliminar tiendas.'
              : 'No fue posible eliminar la tienda. Puede requerir desactivación.',
          ),
      });
  }
  payload(): TiendaPayload {
    const v = this.form.getRawValue();
    return {
      codigo: v.codigo.trim() || undefined,
      nombre: v.nombre.trim(),
      direccion: v.direccion.trim() || undefined,
      telefono: v.telefono.trim() || undefined,
      ciudad: v.ciudad.trim() || undefined,
      distrito: v.distrito.trim() || undefined,
      estado: v.estado,
      activa: v.activa,
      online: v.online,
    };
  }
  contar(f: string): number {
    return f === 'TODAS'
      ? this.tiendas().length
      : f === 'ACTIVAS'
        ? this.tiendas().filter((t) => t.activa !== false).length
        : f === 'INACTIVAS'
          ? this.tiendas().filter((t) => t.activa === false).length
          : f === 'ONLINE'
            ? this.tiendas().filter((t) => t.online).length
            : this.tiendas().filter((t) => !t.online).length;
  }
  private ocultar(): void {
    window.setTimeout(() => this.success.set(''), 3200);
  }
}
