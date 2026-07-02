// inventario.ts
import { Component, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { catchError, finalize, forkJoin, of } from 'rxjs';
import { Inventario } from '../../../core/models/inventario.model';
import { Producto } from '../../../core/models/producto.model';
import { Tienda } from '../../../core/models/tienda.model';
import { InventarioService } from '../../../core/services/inventario.service';
import { ProductoService } from '../../../core/services/producto.service';
import { TiendaService } from '../../../core/services/tienda.service';

@Component({
  selector: 'app-admin-inventario',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './inventario.html',
  styleUrl: './inventario.scss',
})
export class InventarioAdmin {
  private service = inject(InventarioService);
  private tiendasService = inject(TiendaService);
  private productosService = inject(ProductoService);
  readonly inventario = signal<Inventario[]>([]);
  readonly tiendas = signal<Tienda[]>([]);
  readonly productos = signal<Producto[]>([]);
  readonly loading = signal(true);
  readonly error = signal('');
  readonly busqueda = signal('');
  readonly filtro = signal('TODOS');
  readonly tiendaId = signal(inject(ActivatedRoute).snapshot.queryParamMap.get('tiendaId') ?? '');
  readonly ajuste = signal<Inventario | null>(null);
  readonly filtrados = computed(() => {
    const q = this.busqueda().trim().toLowerCase();
    return this.inventario().filter(
      (i) =>
        (!this.tiendaId() || String(i.tiendaId) === this.tiendaId()) &&
        (this.filtro() === 'TODOS' || this.estado(i) === this.filtro()) &&
        (!q ||
          `${this.nombre(i)} ${i.sku ?? ''} ${i.productoCodigo ?? ''} ${i.productoId}`
            .toLowerCase()
            .includes(q)),
    );
  });
  constructor() {
    this.cargar();
  }
  cargar(): void {
    this.loading.set(true);
    this.error.set('');
    forkJoin({
      inventario: this.service.listar(),
      tiendas: this.tiendasService.listar().pipe(catchError(() => of([]))),
      productos: this.productosService.listar().pipe(catchError(() => of([]))),
    })
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (v) => {
          this.inventario.set(v.inventario);
          this.tiendas.set(v.tiendas);
          this.productos.set(v.productos);
        },
        error: (e) =>
          this.error.set(
            e?.status === 401 || e?.status === 403
              ? 'Tu sesión no tiene permisos para consultar inventario.'
              : 'No pudimos conectar con el servicio de inventario.',
          ),
      });
  }
  nombre(i: Inventario): string {
    return (
      i.productoNombre ??
      this.productos().find((p) => String(p.id) === String(i.productoId))?.nombre ??
      `Producto #${i.productoId}`
    );
  }
  tienda(i: Inventario): string {
    return (
      i.tiendaNombre ??
      this.tiendas().find((t) => String(t.id) === String(i.tiendaId))?.nombre ??
      `Tienda #${i.tiendaId ?? '—'}`
    );
  }
  estado(i: Inventario): string {
    const raw = i.estadoStock.toUpperCase().replace(/ /g, '_');
    if (!i.activo) return 'INACTIVO';
    if (raw.includes('BAJO')) return 'STOCK_BAJO';
    if (raw.includes('SIN') || i.disponibilidadEfectiva <= 0) return 'SIN_STOCK';
    return 'DISPONIBLE';
  }
  etiqueta(i: Inventario): string {
    return this.estado(i).replace('_', ' ');
  }
  contar(f: string): number {
    return f === 'TODOS'
      ? this.inventario().length
      : this.inventario().filter((i) => this.estado(i) === f).length;
  }
}