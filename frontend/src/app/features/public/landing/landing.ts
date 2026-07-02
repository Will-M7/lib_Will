import { AfterViewInit, Component, ElementRef, inject, OnDestroy, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { gsap } from 'gsap';
import { Categoria } from '../../../core/models/categoria.model';
import { Producto } from '../../../core/models/producto.model';
import { CarritoService } from '../../../core/services/carrito.service';
import { CategoriaService } from '../../../core/services/categoria.service';
import { ProductoService } from '../../../core/services/producto.service';
import { ProductCard } from '../../../shared/components/product-card/product-card';

@Component({
  selector: 'app-landing',
  standalone: true,
  imports: [RouterLink, ProductCard],
  templateUrl: './landing.html',
  styleUrl: './landing.scss',
})
export class Landing implements AfterViewInit, OnDestroy {
  private readonly host = inject(ElementRef<HTMLElement>);
  private readonly productosService = inject(ProductoService);
  private readonly categoriasService = inject(CategoriaService);
  readonly carrito = inject(CarritoService);
  readonly categorias = signal<Categoria[]>([]);
  readonly productos = signal<Producto[]>([]);
  readonly cargandoProductos = signal(true);
  readonly catalogoOffline = signal(false);
  private animationContext?: gsap.Context;

  readonly beneficios = [
    { icon: 'pi pi-shopping-bag', title: 'Compra con reserva', text: 'Separa online y recoge en la tienda que prefieras.' },
    { icon: 'pi pi-image', title: 'Pagos con voucher', text: 'Un flujo claro para registrar y validar tus pagos.' },
    { icon: 'pi pi-building', title: 'Atencion multitienda', text: 'Una experiencia conectada en todos nuestros locales.' },
    { icon: 'pi pi-file', title: 'Comprobantes internos', text: 'Tickets, boletas y facturas organizados en tu cuenta.' },
    { icon: 'pi pi-box', title: 'Stock por tienda', text: 'Disponibilidad precisa segun el punto de atencion.' },
  ];

  constructor() {
    this.categoriasService.listarAdmin().subscribe({
      next: categorias => this.categorias.set(categorias.slice(0, 4)),
      error: () => this.categorias.set([]),
    });

    this.productosService.listarPublicos().subscribe({
      next: productos => {
        this.productos.set(productos.slice(0, 8));
        this.cargandoProductos.set(false);
      },
      error: () => {
        this.productos.set([]);
        this.catalogoOffline.set(true);
        this.cargandoProductos.set(false);
      },
    });
  }

  ngAfterViewInit(): void {
    this.animationContext = gsap.context(() => {
      gsap.from('.hero-content > *', { y: 28, opacity: 0, duration: 0.75, stagger: 0.09, ease: 'power2.out' });
      gsap.from('.hero-panel', { y: 26, opacity: 0, duration: 0.85, delay: 0.22, ease: 'power2.out' });
      gsap.from('.category-premium', { y: 18, opacity: 0, duration: 0.55, stagger: 0.06, delay: 0.18, ease: 'power2.out' });
    }, this.host.nativeElement);
  }

  ngOnDestroy(): void {
    this.animationContext?.revert();
  }
}
