import { CurrencyPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { switchMap } from 'rxjs';
import { Producto } from '../../../core/models/producto.model';
import { CarritoService } from '../../../core/services/carrito.service';
import { ProductoService } from '../../../core/services/producto.service';

@Component({ selector: 'app-producto-detalle', standalone: true, imports: [CurrencyPipe, RouterLink], templateUrl: './producto-detalle.html', styleUrl: './producto-detalle.scss' })
export class ProductoDetalle {
  private readonly productoService = inject(ProductoService);
  readonly carrito = inject(CarritoService);
  readonly producto = signal<Producto | null>(null);
  readonly cargando = signal(true);
  readonly error = signal(false);
  readonly imageError = signal(false);
  readonly agregado = signal(false);

  constructor() {
    inject(ActivatedRoute).paramMap.pipe(switchMap(params => this.productoService.obtenerPublicoPorId(params.get('id') ?? ''))).subscribe({
      next: producto => { this.producto.set(producto); this.cargando.set(false); },
      error: () => { this.error.set(true); this.cargando.set(false); },
    });
  }

  agregar(): void {
    const producto = this.producto(); if (!producto) return;
    this.carrito.agregar(producto); this.agregado.set(true); window.setTimeout(() => this.agregado.set(false), 1800);
  }
}
