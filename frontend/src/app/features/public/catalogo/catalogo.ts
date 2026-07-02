import { Component, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Categoria } from '../../../core/models/categoria.model';
import { Producto } from '../../../core/models/producto.model';
import { CarritoService } from '../../../core/services/carrito.service';
import { CategoriaService } from '../../../core/services/categoria.service';
import { ProductoService } from '../../../core/services/producto.service';
import { ProductCard } from '../../../shared/components/product-card/product-card';

@Component({ selector: 'app-catalogo', standalone: true, imports: [RouterLink, ProductCard], templateUrl: './catalogo.html', styleUrl: './catalogo.scss' })
export class Catalogo {
  private readonly productoService = inject(ProductoService);
  private readonly categoriaService = inject(CategoriaService);
  private readonly route = inject(ActivatedRoute);
  readonly carrito = inject(CarritoService);
  readonly productos = signal<Producto[]>([]);
  readonly categorias = signal<Categoria[]>(this.categoriaService.fallback);
  readonly busqueda = signal('');
  readonly categoria = signal(this.route.snapshot.queryParamMap.get('categoria') ?? '');
  readonly cargando = signal(true);
  readonly error = signal(false);
  readonly agregado = signal<string | number | null>(null);
  readonly filtrados = computed(() => {
    const seleccion = this.categoria();
    const nombre = this.categorias().find(item => String(item.id) === seleccion)?.nombre ?? '';
    return this.productoService.buscarLocal(this.productos(), this.busqueda(), seleccion, nombre);
  });

  constructor() {
    this.categoriaService.listarAdmin().subscribe({ next: value => this.categorias.set(value), error: () => this.categorias.set([]) });
    this.cargar();
  }

  cargar(): void {
    this.cargando.set(true); this.error.set(false);
    this.productoService.listarPublicos().subscribe({
      next: value => { this.productos.set(value); this.cargando.set(false); },
      error: () => { this.productos.set([]); this.error.set(true); this.cargando.set(false); },
    });
  }

  agregarProducto(producto: Producto): void {
    this.carrito.agregar(producto); this.agregado.set(producto.id);
    window.setTimeout(() => this.agregado.set(null), 1600);
  }
}
