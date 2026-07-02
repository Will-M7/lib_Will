import { CurrencyPipe, DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../../core/auth/auth.service';
import { Inventario } from '../../../core/models/inventario.model';
import {
  MetodoPagoPos,
  PosItem,
  TicketPos,
  TipoComprobantePos,
} from '../../../core/models/pos.model';
import { Producto } from '../../../core/models/producto.model';
import { Terminal } from '../../../core/models/terminal.model';
import { Tienda } from '../../../core/models/tienda.model';
import { InventarioService } from '../../../core/services/inventario.service';
import { PosService } from '../../../core/services/pos.service';
import { ProductoService } from '../../../core/services/producto.service';
import { TerminalService } from '../../../core/services/terminal.service';
import { TiendaService } from '../../../core/services/tienda.service';

@Component({
  selector: 'app-nueva-venta-pos',
  standalone: true,
  imports: [FormsModule, CurrencyPipe, DatePipe],
  templateUrl: './nueva-venta.html',
  styleUrl: './nueva-venta.scss',
})
export class NuevaVentaPos implements OnInit {
  private readonly auth = inject(AuthService);
  private readonly productoService = inject(ProductoService);
  private readonly tiendaService = inject(TiendaService);
  private readonly terminalService = inject(TerminalService);
  private readonly inventarioService = inject(InventarioService);
  readonly posService = inject(PosService);

  readonly tiendas = signal<Tienda[]>([]);
  readonly terminales = signal<Terminal[]>([]);
  readonly productos = signal<Producto[]>([]);
  readonly inventario = signal<Inventario[]>([]);
  readonly carrito = signal<PosItem[]>([]);
  readonly tiendaId = signal<string | number>(1);
  readonly terminalId = signal<string | number>(1);
  readonly busqueda = signal('');
  readonly tipoComprobante = signal<TipoComprobantePos>('TICKET');
  readonly metodoPago = signal<MetodoPagoPos>('EFECTIVO');
  readonly cargandoProductos = signal(true);
  readonly cargandoContexto = signal(true);
  readonly cargandoInventario = signal(false);
  readonly procesando = signal(false);
  readonly errorProductos = signal('');
  readonly avisoContexto = signal('');
  readonly avisoInventario = signal('');
  readonly errorVenta = signal('');
  readonly mensaje = signal('');
  readonly ticket = signal<TicketPos | null>(null);
  readonly ahora = new Date();

  ruc = '';
  razonSocial = '';
  direccionFiscal = '';

  readonly productosFiltrados = computed(() => {
    const query = this.busqueda().trim().toLocaleLowerCase('es');
    return this.productos()
      .filter((producto) => producto.activo !== false)
      .filter((producto) => {
        if (!query) return true;
        return `${producto.id} ${producto.nombre} ${producto.sku ?? ''} ${producto.categoria ?? ''}`
          .toLocaleLowerCase('es')
          .includes(query);
      })
      .slice(0, 10);
  });
  readonly total = computed(() => this.carrito().reduce((sum, item) => sum + item.subtotal, 0));
  readonly cantidadTotal = computed(() =>
    this.carrito().reduce((sum, item) => sum + item.cantidad, 0),
  );

  ngOnInit(): void {
    this.cargarProductos();
    this.cargarTiendas();
  }

  cambiarTienda(value: string | number): void {
    this.tiendaId.set(value);
    this.terminalId.set(1);
    this.cargarTerminales(value);
    this.cargarInventario(value);
    this.actualizarContexto();
  }

  cambiarTerminal(value: string | number): void {
    this.terminalId.set(value);
    this.actualizarContexto();
  }

  stockDe(productoId: string | number): number | undefined {
    const item = this.inventario().find(
      (registro) => String(registro.productoId) === String(productoId),
    );
    return item?.disponibilidadEfectiva;
  }

  estadoStock(producto: Producto): string {
    const stock = this.stockDe(producto.id);
    if (stock === undefined) return 'Stock no disponible';
    if (stock <= 0) return 'Sin stock';
    if (producto.stockMinimo !== undefined && stock <= producto.stockMinimo)
      return `Stock bajo · ${stock}`;
    return `${stock} disponibles`;
  }

  agregar(producto: Producto): void {
    const stock = this.stockDe(producto.id);
    if (stock === 0) return;
    const existentes = this.carrito();
    const actual = existentes.find((item) => String(item.producto.id) === String(producto.id));
    if (actual) {
      this.actualizarCantidad(producto.id, actual.cantidad + 1);
      return;
    }
    this.carrito.set([
      ...existentes,
      {
        producto,
        cantidad: 1,
        precio: producto.precio,
        subtotal: producto.precio,
        stockDisponible: stock,
      },
    ]);
    this.mensaje.set(`${producto.nombre} agregado a la venta.`);
  }

  actualizarCantidad(productoId: string | number, value: unknown): void {
    const parsed = Math.max(1, Math.floor(Number(value) || 1));
    this.carrito.update((items) =>
      items.map((item) => {
        if (String(item.producto.id) !== String(productoId)) return item;
        const cantidad =
          item.stockDisponible === undefined
            ? parsed
            : Math.min(parsed, Math.max(1, item.stockDisponible));
        return { ...item, cantidad, subtotal: cantidad * item.precio };
      }),
    );
  }

  quitar(productoId: string | number): void {
    this.carrito.update((items) =>
      items.filter((item) => String(item.producto.id) !== String(productoId)),
    );
  }

  limpiarCarrito(): void {
    this.carrito.set([]);
    this.errorVenta.set('');
  }

  confirmarVenta(): void {
    this.errorVenta.set('');
    this.mensaje.set('');
    if (!this.tiendaId() || !this.terminalId()) {
      this.errorVenta.set('Selecciona una tienda y una terminal antes de confirmar.');
      return;
    }
    if (!this.carrito().length) {
      this.errorVenta.set('Agrega al menos un producto a la venta.');
      return;
    }
    if (this.carrito().some((item) => item.cantidad <= 0)) {
      this.errorVenta.set('Todas las cantidades deben ser mayores a cero.');
      return;
    }

    const items = this.carrito().map((item) => ({ ...item }));
    const total = this.total();
    const tiendaNombre = this.tiendaSeleccionada()?.nombre ?? `Tienda DEV ${this.tiendaId()}`;
    const terminalNombre =
      this.terminalSeleccionada()?.nombre ?? `Terminal DEV ${this.terminalId()}`;
    this.procesando.set(true);
    this.posService
      .crearVentaFisica({
        tiendaId: this.tiendaId(),
        terminalId: this.terminalId(),
        tipoComprobante: this.tipoComprobante(),
        metodoPago: this.metodoPago(),
        items,
        datosFactura:
          this.tipoComprobante() === 'FACTURA'
            ? {
                ruc: this.ruc,
                razonSocial: this.razonSocial,
                direccionFiscal: this.direccionFiscal,
              }
            : undefined,
      })
      .subscribe({
        next: (resultado) => {
          this.ticket.set({
            resultado,
            items,
            tiendaNombre,
            terminalNombre,
            metodoPago: this.metodoPago(),
            total: resultado.total ?? total,
          });
          this.carrito.set([]);
          this.mensaje.set(`Venta ${resultado.ventaId} registrada correctamente.`);
          this.procesando.set(false);
        },
        error: (error: HttpErrorResponse) => {
          this.errorVenta.set(
            this.mensajeError(
              error,
              'No se pudo registrar la venta física. Verifica stock y conexión con el Gateway.',
            ),
          );
          this.procesando.set(false);
        },
      });
  }

  nuevaVenta(): void {
    this.ticket.set(null);
    this.mensaje.set('');
    this.errorVenta.set('');
    this.ruc = '';
    this.razonSocial = '';
    this.direccionFiscal = '';
  }

  imprimir(): void {
    window.print();
  }

  private cargarProductos(): void {
    this.cargandoProductos.set(true);
    this.errorProductos.set('');
    this.productoService.listar().subscribe({
      next: (productos) => {
        this.productos.set(productos);
        this.cargandoProductos.set(false);
      },
      error: () => {
        this.errorProductos.set(
          'No se pudieron cargar los productos. Revisa la conexión e inténtalo nuevamente.',
        );
        this.cargandoProductos.set(false);
      },
    });
  }

  private cargarTiendas(): void {
    this.cargandoContexto.set(true);
    this.tiendaService.listar().subscribe({
      next: (tiendas) => {
        if (!tiendas.length) {
          this.usarCajaDemo('No hay tiendas disponibles. Usando caja demo visible.');
          return;
        }
        this.tiendas.set(tiendas.filter((tienda) => tienda.activa !== false));
        const idsUsuario = this.auth.getCurrentUser()?.tiendaIds ?? [];
        const preferida =
          tiendas.find((tienda) => idsUsuario.some((id) => String(id) === String(tienda.id))) ??
          tiendas[0];
        this.tiendaId.set(preferida.id);
        this.cargarTerminales(preferida.id);
        this.cargarInventario(preferida.id);
        this.actualizarContexto();
      },
      error: () =>
        this.usarCajaDemo('No se pudieron cargar tiendas. Usando tienda y terminal DEV 1.'),
    });
  }

  private usarCajaDemo(message: string): void {
    this.avisoContexto.set(message);
    this.tiendas.set([{ id: 1, codigo: 'DEV-01', nombre: 'Tienda DEV 1', activa: true }]);
    this.terminales.set([
      { id: 1, tiendaId: 1, codigo: 'CAJA-DEV', nombre: 'Terminal DEV 1', activo: true },
    ]);
    this.tiendaId.set(1);
    this.terminalId.set(1);
    this.cargandoContexto.set(false);
    this.cargarInventario(1);
    this.actualizarContexto();
  }

  private cargarTerminales(tiendaId: string | number): void {
    this.cargandoContexto.set(true);
    this.terminalService.listarPorTienda(tiendaId).subscribe({
      next: (terminales) => {
        const activas = terminales.filter((terminal) => terminal.activo !== false);
        this.terminales.set(
          activas.length ? activas : [{ id: 1, tiendaId, nombre: 'Terminal DEV 1', activo: true }],
        );
        this.terminalId.set(this.terminales()[0].id);
        if (!activas.length)
          this.avisoContexto.set('No hay terminales activas. Usando terminal DEV 1.');
        this.cargandoContexto.set(false);
        this.actualizarContexto();
      },
      error: () => {
        this.terminales.set([{ id: 1, tiendaId, nombre: 'Terminal DEV 1', activo: true }]);
        this.terminalId.set(1);
        this.avisoContexto.set('No se pudieron cargar terminales. Usando terminal DEV 1.');
        this.cargandoContexto.set(false);
        this.actualizarContexto();
      },
    });
  }

  private cargarInventario(tiendaId: string | number): void {
    this.cargandoInventario.set(true);
    this.avisoInventario.set('');
    this.inventarioService.listarPorTienda(tiendaId).subscribe({
      next: (inventario) => {
        this.inventario.set(inventario);
        this.cargandoInventario.set(false);
      },
      error: () => {
        this.inventario.set([]);
        this.avisoInventario.set(
          'Stock no disponible. El servicio de ventas validará la disponibilidad al confirmar.',
        );
        this.cargandoInventario.set(false);
      },
    });
  }

  private actualizarContexto(): void {
    this.posService.contexto.set({
      tiendaId: this.tiendaId(),
      tiendaNombre: this.tiendaSeleccionada()?.nombre ?? `Tienda DEV ${this.tiendaId()}`,
      terminalId: this.terminalId(),
      terminalNombre: this.terminalSeleccionada()?.nombre ?? `Terminal DEV ${this.terminalId()}`,
    });
  }

  private tiendaSeleccionada(): Tienda | undefined {
    return this.tiendas().find((tienda) => String(tienda.id) === String(this.tiendaId()));
  }
  private terminalSeleccionada(): Terminal | undefined {
    return this.terminales().find((terminal) => String(terminal.id) === String(this.terminalId()));
  }
  private mensajeError(error: HttpErrorResponse, fallback: string): string {
    if (error.status === 401 || error.status === 403)
      return 'Tu sesión no tiene permiso para registrar ventas físicas.';
    const detail = error.error?.message ?? error.error?.mensaje ?? error.error?.error;
    return typeof detail === 'string' && detail.trim() ? detail : fallback;
  }
}
