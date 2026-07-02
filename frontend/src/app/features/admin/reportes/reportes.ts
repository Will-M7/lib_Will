import { CurrencyPipe } from '@angular/common';
import {
  AfterViewInit,
  Component,
  ElementRef,
  OnDestroy,
  ViewChild,
  inject,
  signal,
} from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Chart, ChartConfiguration, registerables } from 'chart.js';
import { catchError, finalize, forkJoin, MonoTypeOperatorFunction, of } from 'rxjs';
import {
  ProductoMasVendidoReporte,
  ReporteResumen,
  SerieReporte,
  StockBajoReporte,
} from '../../../core/models/reporte.model';
import { Tienda } from '../../../core/models/tienda.model';
import { ReporteService } from '../../../core/services/reporte.service';
import { TiendaService } from '../../../core/services/tienda.service';

Chart.register(...registerables);

const RESUMEN_VACIO: ReporteResumen = {
  ventasHoy: 0,
  ventasSemana: 0,
  ventasMes: 0,
  totalVentas: 0,
  totalIngresos: 0,
  totalOnline: 0,
  totalFisicas: 0,
  pagosPendientes: 0,
  pagosAprobados: 0,
  pagosRechazados: 0,
  productosActivos: 0,
  productosBajoStock: 0,
  comprobantesEmitidos: 0,
};

@Component({
  selector: 'app-reportes-admin',
  standalone: true,
  imports: [FormsModule, CurrencyPipe],
  templateUrl: './reportes.html',
  styleUrl: './reportes.scss',
})
export class ReportesAdmin implements AfterViewInit, OnDestroy {
  private readonly service = inject(ReporteService);
  private readonly tiendaService = inject(TiendaService);
  @ViewChild('ventasDia') private ventasDiaCanvas?: ElementRef<HTMLCanvasElement>;
  @ViewChild('ventasCanal') private ventasCanalCanvas?: ElementRef<HTMLCanvasElement>;
  @ViewChild('ventasTienda') private ventasTiendaCanvas?: ElementRef<HTMLCanvasElement>;
  @ViewChild('productosTop') private productosCanvas?: ElementRef<HTMLCanvasElement>;
  private charts: Chart[] = [];
  private viewReady = false;

  readonly loading = signal(true);
  readonly error = signal('');
  readonly parcial = signal(false);
  readonly resumen = signal<ReporteResumen>(RESUMEN_VACIO);
  readonly ventasPorDia = signal<SerieReporte[]>([]);
  readonly ventasPorCanal = signal<SerieReporte[]>([]);
  readonly ventasPorTienda = signal<SerieReporte[]>([]);
  readonly productosMasVendidos = signal<ProductoMasVendidoReporte[]>([]);
  readonly stockBajo = signal<StockBajoReporte[]>([]);
  readonly tiendas = signal<Tienda[]>([]);
  desde = this.primerDiaMes();
  hasta = new Date().toISOString().slice(0, 10);
  tiendaId = '';
  canal: '' | 'ONLINE' | 'FISICA' = '';

  constructor() {
    this.tiendaService
      .listar()
      .pipe(catchError(() => of([])))
      .subscribe((tiendas) => this.tiendas.set(tiendas));
    this.cargar();
  }

  ngAfterViewInit(): void {
    this.viewReady = true;
    if (!this.loading()) this.renderCharts();
  }

  ngOnDestroy(): void {
    this.destruirCharts();
  }

  cargar(): void {
    this.loading.set(true);
    this.error.set('');
    this.parcial.set(false);
    const params = {
      desde: this.desde,
      hasta: this.hasta,
      tiendaId: this.tiendaId,
      canal: this.canal,
    };
    let errores = 0;
    const fallback = <T>(value: T): MonoTypeOperatorFunction<T> =>
      catchError(() => {
        errores++;
        return of(value);
      });
    forkJoin({
      resumen: this.service.obtenerResumen(params).pipe(fallback(RESUMEN_VACIO)),
      dia: this.service.obtenerVentasPorDia(params).pipe(fallback([] as SerieReporte[])),
      canal: this.service.obtenerVentasPorCanal(params).pipe(fallback([] as SerieReporte[])),
      tienda: this.service.obtenerVentasPorTienda(params).pipe(fallback([] as SerieReporte[])),
      productos: this.service
        .obtenerProductosMasVendidos(params)
        .pipe(fallback([] as ProductoMasVendidoReporte[])),
      stock: this.service.obtenerStockBajo(params).pipe(fallback([] as StockBajoReporte[])),
    })
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe((data) => {
        this.resumen.set(data.resumen);
        this.ventasPorDia.set(data.dia);
        this.ventasPorCanal.set(data.canal);
        this.ventasPorTienda.set(data.tienda);
        this.productosMasVendidos.set(data.productos);
        this.stockBajo.set(data.stock);
        this.parcial.set(errores > 0 && errores < 6);
        if (errores === 6)
          this.error.set(
            'No se pudieron cargar los reportes. El Gateway no respondió o los endpoints aún no están disponibles.',
          );
        if (this.viewReady) setTimeout(() => this.renderCharts());
      });
  }

  private renderCharts(): void {
    this.destruirCharts();
    this.crear(this.ventasDiaCanvas, 'line', this.ventasPorDia(), '#16a7c8', 'Ventas');
    this.crear(
      this.ventasCanalCanvas,
      'doughnut',
      this.ventasPorCanal(),
      ['#22d6bd', '#0f766e', '#d7a83a'],
      'Canal',
    );
    this.crear(this.ventasTiendaCanvas, 'bar', this.ventasPorTienda(), '#129d90', 'Ventas');
    this.crear(
      this.productosCanvas,
      'bar',
      this.productosMasVendidos(),
      '#d7a83a',
      'Unidades',
      true,
    );
  }

  private crear(
    ref: ElementRef<HTMLCanvasElement> | undefined,
    type: 'line' | 'bar' | 'doughnut',
    data: SerieReporte[],
    color: string | string[],
    label: string,
    horizontal = false,
  ): void {
    if (!ref || !data.length) return;
    const config: ChartConfiguration = {
      type,
      data: {
        labels: data.map((item) => item.label),
        datasets: [
          {
            label,
            data: data.map((item) => item.valor),
            backgroundColor: color,
            borderColor: typeof color === 'string' ? color : '#fff',
            borderWidth: type === 'line' ? 2 : 0,
            tension: 0.35,
            fill: type === 'line',
          },
        ],
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        indexAxis: horizontal ? 'y' : 'x',
        plugins: { legend: { display: type === 'doughnut', position: 'bottom' } },
        scales:
          type === 'doughnut'
            ? undefined
            : {
                x: { grid: { display: false } },
                y: { beginAtZero: true, grid: { color: '#e8e0d2' } },
              },
      },
    };
    this.charts.push(new Chart(ref.nativeElement, config));
  }

  private destruirCharts(): void {
    this.charts.forEach((chart) => chart.destroy());
    this.charts = [];
  }

  private primerDiaMes(): string {
    const date = new Date();
    return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-01`;
  }
}
