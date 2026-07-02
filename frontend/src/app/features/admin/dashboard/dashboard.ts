import { CurrencyPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { catchError, finalize, forkJoin, of } from 'rxjs';
import { Pago } from '../../../core/models/pago.model';
import { ComprobanteService } from '../../../core/services/comprobante.service';
import { PagoService } from '../../../core/services/pago.service';
import { ProductoService } from '../../../core/services/producto.service';
import { VentaService } from '../../../core/services/venta.service';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CurrencyPipe, RouterLink],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss',
})
export class DashboardAdmin {
  private readonly ventasService = inject(VentaService);
  private readonly pagosService = inject(PagoService);
  private readonly comprobantesService = inject(ComprobanteService);
  private readonly productosService = inject(ProductoService);
  readonly loading = signal(true);
  readonly offline = signal(false);
  readonly metricas = signal({
    ventasDia: 0,
    totalDia: 0,
    pagosRevision: 0,
    ventasOnline: 0,
    comprobantes: 0,
    productos: 0,
  });
  readonly pagosRecientes = signal<Pago[]>([]);

  constructor() {
    this.cargar();
  }

  cargar(): void {
    this.loading.set(true);
    this.offline.set(false);
    let errores = 0;
    forkJoin({
      ventas: this.ventasService.listarVentas().pipe(
        catchError(() => {
          errores++;
          return of([]);
        }),
      ),
      pagos: this.pagosService.listarPagos().pipe(
        catchError(() => {
          errores++;
          return of([]);
        }),
      ),
      comprobantes: this.comprobantesService.listar().pipe(
        catchError(() => {
          errores++;
          return of([]);
        }),
      ),
      productos: this.productosService.listar().pipe(
        catchError(() => {
          errores++;
          return of([]);
        }),
      ),
    })
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe(({ ventas, pagos, comprobantes, productos }) => {
        const hoy = new Date().toISOString().slice(0, 10);
        const ventasDia = ventas.filter((venta) => venta.fecha?.slice(0, 10) === hoy);
        this.metricas.set({
          ventasDia: ventasDia.length,
          totalDia: ventasDia.reduce((total, venta) => total + (venta.total ?? 0), 0),
          pagosRevision: pagos.filter((pago) => pago.estado === 'EN_REVISION').length,
          ventasOnline: ventas.filter((venta) => venta.canalVenta?.toUpperCase() === 'ONLINE')
            .length,
          comprobantes: comprobantes.length,
          productos: productos.filter((producto) => producto.disponible !== false).length,
        });
        this.pagosRecientes.set(pagos.slice(0, 4));
        this.offline.set(errores > 0);
      });
  }
}
  