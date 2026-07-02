import { Component, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { Categoria, CategoriaPayload } from '../../../core/models/categoria.model';
import { CategoriaService } from '../../../core/services/categoria.service';

type CategoryModal = 'crear' | 'editar' | 'ver' | 'eliminar' | null;

@Component({
  selector: 'app-admin-categorias',
  standalone: true,
  imports: [ReactiveFormsModule],
  templateUrl: './categorias.html',
  styleUrl: './categorias.scss',
})
export class CategoriasAdmin {
  private readonly service = inject(CategoriaService);
  private readonly fb = inject(FormBuilder);
  readonly categorias = signal<Categoria[]>([]);
  readonly loading = signal(true);
  readonly saving = signal(false);
  readonly error = signal('');
  readonly modalError = signal('');
  readonly success = signal('');
  readonly filtro = signal('TODAS');
  readonly busqueda = signal('');
  readonly modal = signal<CategoryModal>(null);
  readonly selected = signal<Categoria | null>(null);
  readonly filtradas = computed(() => {
    const query = this.busqueda().trim().toLowerCase();
    return this.categorias().filter((categoria) => {
      const coincide =
        this.filtro() === 'TODAS' ||
        (this.filtro() === 'ACTIVAS' && categoria.activo !== false) ||
        (this.filtro() === 'INACTIVAS' && categoria.activo === false);
      return (
        coincide &&
        (!query ||
          `${categoria.nombre} ${categoria.descripcion ?? ''}`.toLowerCase().includes(query))
      );
    });
  });
  readonly form = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(100)]],
    descripcion: ['', Validators.maxLength(500)],
    activo: [true],
    visibleWeb: [true],
  });

  constructor() {
    this.cargar();
  }
  cargar(): void {
    this.loading.set(true);
    this.error.set('');
    this.service
      .listarAdmin()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (categorias) => this.categorias.set(categorias),
        error: (error) =>
          this.error.set(
            error?.status === 401 || error?.status === 403
              ? 'Tu sesión no tiene permisos para gestionar categorías.'
              : 'No pudimos conectar con el servicio de categorías. Reintenta cuando el Gateway esté disponible.',
          ),
      });
  }
  abrirCrear(): void {
    this.selected.set(null);
    this.form.reset({ nombre: '', descripcion: '', activo: true, visibleWeb: true });
    this.modalError.set('');
    this.modal.set('crear');
  }
  abrir(categoria: Categoria, mode: CategoryModal): void {
    this.selected.set(categoria);
    this.modalError.set('');
    this.modal.set(mode);
    if (mode === 'editar')
      this.form.reset({
        nombre: categoria.nombre,
        descripcion: categoria.descripcion ?? '',
        activo: categoria.activo !== false,
        visibleWeb: categoria.visibleWeb !== false,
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
    const mode = this.modal();
    const selected = this.selected();
    const payload = this.construirPayload();
    this.saving.set(true);
    this.modalError.set('');
    const request =
      mode === 'editar' && selected
        ? this.service.actualizar(selected.id, payload)
        : this.service.crear(payload);
    request.pipe(finalize(() => this.saving.set(false))).subscribe({
      next: () => {
        this.success.set(
          mode === 'editar'
            ? 'Categoría actualizada correctamente.'
            : 'Categoría creada correctamente.',
        );
        this.cerrar(true);
        this.cargar();
        this.ocultarSuccess();
      },
      error: (error) =>
        this.modalError.set(
          error?.status === 401 || error?.status === 403
            ? 'No tienes permisos para guardar categorías.'
            : 'No fue posible guardar la categoría. Revisa los datos y el contrato del backend.',
        ),
    });
  }
  confirmarEliminar(): void {
    const categoria = this.selected();
    if (!categoria) return;
    this.saving.set(true);
    this.modalError.set('');
    this.service
      .eliminar(categoria.id)
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: () => {
          this.categorias.update((items) =>
            items.filter((item) => String(item.id) !== String(categoria.id)),
          );
          this.success.set('Categoría eliminada correctamente.');
          this.cerrar(true);
          this.ocultarSuccess();
        },
        error: (error) =>
          this.modalError.set(
            error?.status === 401 || error?.status === 403
              ? 'No tienes permisos para eliminar categorías.'
              : 'No fue posible eliminar la categoría. Puede tener productos asociados o requerir desactivación.',
          ),
      });
  }
  construirPayload(): CategoriaPayload {
    const value = this.form.getRawValue();
    return {
      nombre: value.nombre.trim(),
      descripcion: value.descripcion.trim() || undefined,
      activo: value.activo,
      visibleWeb: value.visibleWeb,
    };
  }
  contar(filtro: string): number {
    return filtro === 'TODAS'
      ? this.categorias().length
      : filtro === 'ACTIVAS'
        ? this.categorias().filter((c) => c.activo !== false).length
        : this.categorias().filter((c) => c.activo === false).length;
  }
  private ocultarSuccess(): void {
    window.setTimeout(() => this.success.set(''), 3200);
  }
}