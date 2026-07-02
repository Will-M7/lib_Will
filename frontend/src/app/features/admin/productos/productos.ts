import { CurrencyPipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize, forkJoin } from 'rxjs';
import { Categoria } from '../../../core/models/categoria.model';
import { Producto, ProductoPayload } from '../../../core/models/producto.model';
import { CategoriaService } from '../../../core/services/categoria.service';
import { ProductoService } from '../../../core/services/producto.service';

type ProductModal = 'crear' | 'editar' | 'ver' | 'eliminar' | null;

@Component({
  selector: 'app-admin-productos',
  standalone: true,
  imports: [CurrencyPipe, ReactiveFormsModule],
  templateUrl: './productos.html',
  styleUrl: './productos.scss',
})
export class ProductosAdmin {
  private readonly productoService = inject(ProductoService);
  private readonly categoriaService = inject(CategoriaService);
  private readonly fb = inject(FormBuilder);
  readonly productos = signal<Producto[]>([]);
  readonly categorias = signal<Categoria[]>([]);
  readonly loading = signal(true);
  readonly saving = signal(false);
  readonly error = signal('');
  readonly modalError = signal('');
  readonly success = signal('');
  readonly filtro = signal('TODOS');
  readonly busqueda = signal('');
  readonly modal = signal<ProductModal>(null);
  readonly selected = signal<Producto | null>(null);
  readonly filtros = [
    { value: 'TODOS', label: 'Todos' },
    { value: 'ACTIVOS', label: 'Activos' },
    { value: 'INACTIVOS', label: 'Inactivos' },
    { value: 'WEB', label: 'Visibles web' },
  ];
  readonly filtrados = computed(() => {
    const query = this.busqueda().trim().toLowerCase();
    return this.productos().filter((producto) => {
      const coincide =
        this.filtro() === 'TODOS' ||
        (this.filtro() === 'ACTIVOS' && producto.activo !== false) ||
        (this.filtro() === 'INACTIVOS' && producto.activo === false) ||
        (this.filtro() === 'WEB' && producto.visibleWeb !== false);
      const texto =
        `${producto.nombre} ${producto.sku ?? ''} ${producto.categoria ?? ''}`.toLowerCase();
      return coincide && (!query || texto.includes(query));
    });
  });
  readonly form = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.maxLength(150)]],
    descripcion: [''],
    sku: [''],
    precio: [0, [Validators.required, Validators.min(0)]],
    categoriaId: ['', Validators.required],
    visibleWeb: [true],
    activo: [true],
    tipoProducto: ['GENERAL'],
    imagenUrl: [''],
    precioCompra: [0, Validators.min(0)],
    stockMinimo: [0, Validators.min(0)],
  });

  constructor() {
    this.cargar();
  }

  cargar(): void {
    this.loading.set(true);
    this.error.set('');
    forkJoin({
      productos: this.productoService.listar(),
      categorias: this.categoriaService.listarAdmin(),
    })
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: ({ productos, categorias }) => {
          this.productos.set(productos);
          this.categorias.set(categorias);
        },
        error: (error) =>
          this.error.set(
            error?.status === 401 || error?.status === 403
              ? 'Tu sesión no tiene permisos para gestionar productos.'
              : 'No pudimos conectar con productos y categorías. Reintenta cuando el Gateway esté disponible.',
          ),
      });
  }

  abrirCrear(): void {
    this.selected.set(null);
    this.form.reset({
      nombre: '',
      descripcion: '',
      sku: '',
      precio: 0,
      categoriaId: '',
      visibleWeb: true,
      activo: true,
      tipoProducto: 'GENERAL',
      imagenUrl: '',
      precioCompra: 0,
      stockMinimo: 0,
    });
    this.modalError.set('');
    this.modal.set('crear');
  }
  abrir(producto: Producto, mode: ProductModal): void {
    this.selected.set(producto);
    this.modalError.set('');
    this.modal.set(mode);
    if (mode === 'editar')
      this.form.reset({
        nombre: producto.nombre,
        descripcion: producto.descripcion,
        sku: producto.sku ?? '',
        precio: producto.precio,
        categoriaId: String(producto.categoriaId ?? ''),
        visibleWeb: producto.visibleWeb !== false,
        activo: producto.activo !== false,
        tipoProducto: producto.tipoProducto ?? 'GENERAL',
        imagenUrl: producto.imagenUrl ?? '',
        precioCompra: producto.precioCompra ?? 0,
        stockMinimo: producto.stockMinimo ?? 0,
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
        ? this.productoService.actualizar(selected.id, payload)
        : this.productoService.crear(payload);
    request.pipe(finalize(() => this.saving.set(false))).subscribe({
      next: () => {
        this.success.set(
          mode === 'editar'
            ? 'Producto actualizado correctamente.'
            : 'Producto creado correctamente.',
        );
        this.cerrar(true);
        this.cargar();
        this.ocultarSuccess();
      },
      error: (error) =>
        this.modalError.set(
          error?.status === 401 || error?.status === 403
            ? 'No tienes permisos para guardar productos.'
            : 'No fue posible guardar el producto. Revisa los datos y el contrato del backend.',
        ),
    });
  }

  confirmarEliminar(): void {
    const producto = this.selected();
    if (!producto) return;
    this.saving.set(true);
    this.modalError.set('');
    this.productoService
      .eliminar(producto.id)
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: () => {
          this.productos.update((items) =>
            items.filter((item) => String(item.id) !== String(producto.id)),
          );
          this.success.set('Producto eliminado correctamente.');
          this.cerrar(true);
          this.ocultarSuccess();
        },
        error: (error) =>
          this.modalError.set(
            error?.status === 401 || error?.status === 403
              ? 'No tienes permisos para eliminar productos.'
              : 'No fue posible eliminar el producto. El backend puede requerir desactivarlo en lugar de eliminarlo.',
          ),
      });
  }

  construirPayload(): ProductoPayload {
    const value = this.form.getRawValue();
    return {
      nombre: value.nombre.trim(),
      descripcion: value.descripcion.trim() || undefined,
      sku: value.sku.trim() || undefined,
      precio: Number(value.precio),
      categoriaId: value.categoriaId,
      visibleWeb: value.visibleWeb,
      activo: value.activo,
      tipoProducto: value.tipoProducto.trim() || undefined,
      imagenUrl: value.imagenUrl.trim() || undefined,
      precioCompra: Number(value.precioCompra),
      stockMinimo: Number(value.stockMinimo),
    };
  }
  categoriaNombre(id?: string | number): string {
    return (
      this.categorias().find((item) => String(item.id) === String(id))?.nombre ?? 'Sin categoría'
    );
  }
  contar(filtro: string): number {
    return filtro === 'TODOS'
      ? this.productos().length
      : filtro === 'ACTIVOS'
        ? this.productos().filter((p) => p.activo !== false).length
        : filtro === 'INACTIVOS'
          ? this.productos().filter((p) => p.activo === false).length
          : this.productos().filter((p) => p.visibleWeb !== false).length;
  }
  private ocultarSuccess(): void {
    window.setTimeout(() => this.success.set(''), 3200);
  }
}
