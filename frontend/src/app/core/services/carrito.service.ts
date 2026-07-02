import { computed, Injectable, signal } from '@angular/core';
import { CarritoItem } from '../models/carrito.model';
import { Producto } from '../models/producto.model';

@Injectable({ providedIn: 'root' })
export class CarritoService {
  private readonly key = 'libwill_carrito';
  private readonly state = signal<CarritoItem[]>(this.cargar());
  readonly items = this.state.asReadonly();
  readonly cantidadTotal = computed(() => this.state().reduce((total, item) => total + item.cantidad, 0));
  readonly subtotal = computed(() => this.state().reduce((total, item) => total + item.producto.precio * item.cantidad, 0));

  agregar(producto: Producto, cantidad = 1): void {
    const actual = this.state();
    const index = actual.findIndex(item => String(item.producto.id) === String(producto.id));
    const nuevos = index < 0 ? [...actual, { producto, cantidad: Math.max(1, cantidad) }] : actual.map((item, i) => i === index ? { ...item, cantidad: item.cantidad + Math.max(1, cantidad) } : item);
    this.guardar(nuevos);
  }

  cambiarCantidad(id: string | number, cantidad: number): void {
    if (cantidad <= 0) return this.quitar(id);
    this.guardar(this.state().map(item => String(item.producto.id) === String(id) ? { ...item, cantidad } : item));
  }

  quitar(id: string | number): void { this.guardar(this.state().filter(item => String(item.producto.id) !== String(id))); }
  vaciar(): void { this.guardar([]); }

  private guardar(items: CarritoItem[]): void {
    this.state.set(items);
    try { localStorage.setItem(this.key, JSON.stringify(items)); } catch { /* almacenamiento no disponible */ }
  }

  private cargar(): CarritoItem[] {
    try { const value = JSON.parse(localStorage.getItem(this.key) ?? '[]'); return Array.isArray(value) ? value : []; } catch { return []; }
  }
}
