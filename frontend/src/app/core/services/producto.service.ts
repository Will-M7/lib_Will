import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Producto, ProductoPayload } from '../models/producto.model';

type Dto = Record<string, unknown>;

@Injectable({ providedIn: 'root' })
export class ProductoService {
  private readonly url = `${environment.apiUrl}/api/productos`;
  constructor(private readonly http: HttpClient) {}

  listar(): Observable<Producto[]> {
    return this.http
      .get<unknown>(this.url)
      .pipe(map((response) => this.extraerLista(response).map((dto) => this.mapearProducto(dto))));
  }

  listarPublicos(): Observable<Producto[]> {
    return this.http
      .get<unknown>(`${this.url}/publicos`)
      .pipe(map((response) => this.extraerLista(response).map((dto) => this.mapearProducto(dto))));
  }

  obtenerPorId(id: string | number): Observable<Producto> {
    return this.http
      .get<unknown>(`${this.url}/${encodeURIComponent(String(id))}`)
      .pipe(map((response) => this.mapearProducto(this.extraerObjeto(response))));
  }

  obtenerPublicoPorId(id: string | number): Observable<Producto> {
    return this.http
      .get<unknown>(`${this.url}/publicos/${encodeURIComponent(String(id))}`)
      .pipe(map((response) => this.mapearProducto(this.extraerObjeto(response))));
  }

  crear(payload: ProductoPayload): Observable<Producto> {
    return this.http
      .post<unknown>(this.url, this.construirPayload(payload))
      .pipe(map((response) => this.mapearProducto(this.extraerObjeto(response))));
  }

  actualizar(id: string | number, payload: ProductoPayload): Observable<Producto> {
    return this.http
      .put<unknown>(`${this.url}/${encodeURIComponent(String(id))}`, this.construirPayload(payload))
      .pipe(map((response) => this.mapearProducto(this.extraerObjeto(response))));
  }

  eliminar(id: string | number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${encodeURIComponent(String(id))}`);
  }

  cambiarEstado(id: string | number, activo: boolean): Observable<Producto> {
    return this.http
      .put<unknown>(`${this.url}/${encodeURIComponent(String(id))}`, { activo })
      .pipe(map((response) => this.mapearProducto(this.extraerObjeto(response))));
  }

  buscarLocal(
    productos: Producto[],
    termino: string,
    categoria = '',
    categoriaNombre = '',
  ): Producto[] {
    const query = termino.trim().toLocaleLowerCase('es');
    return productos.filter((producto) => {
      const texto =
        `${producto.nombre} ${producto.descripcion} ${producto.sku ?? ''}`.toLocaleLowerCase('es');
      const coincideCategoria =
        !categoria ||
        producto.categoriaId?.toString() === categoria ||
        producto.categoria === categoria ||
        producto.categoria === categoriaNombre;
      return (!query || texto.includes(query)) && coincideCategoria;
    });
  }

  mapearProducto(dto: Dto): Producto {
    const categoriaDto = this.esObjeto(dto['categoria']) ? (dto['categoria'] as Dto) : undefined;
    const stock = this.numero(dto['stock'] ?? dto['cantidadStock'] ?? dto['existencias']);
    const disponibilidad = dto['disponibilidad'] ?? dto['disponible'] ?? dto['activo'];
    return {
      id: this.valorId(dto['id'] ?? dto['productoId'] ?? dto['codigo']) ?? 'sin-id',
      nombre: this.texto(dto['nombre'] ?? dto['titulo'] ?? dto['name']) || 'Producto LibWill',
      descripcion:
        this.texto(dto['descripcion'] ?? dto['detalle'] ?? dto['description']) ||
        'Producto disponible en LibWill.',
      precio:
        this.numero(
          dto['precioMinorista'] ?? dto['precioVenta'] ?? dto['precio'] ?? dto['price'],
        ) ?? 0,
      stock,
      disponible:
        typeof disponibilidad === 'boolean'
          ? disponibilidad
          : stock === undefined
            ? true
            : stock > 0,
      activo: this.booleano(dto['activo'] ?? dto['habilitado'], true),
      visibleWeb: this.booleano(dto['visibleWeb'] ?? dto['visible'] ?? dto['publicado'], true),
      categoria:
        this.texto(
          dto['categoriaNombre'] ??
            categoriaDto?.['nombre'] ??
            (typeof dto['categoria'] === 'string' ? dto['categoria'] : ''),
        ) || undefined,
      categoriaId: this.valorId(dto['categoriaId'] ?? categoriaDto?.['id']),
      imagenUrl: this.texto(dto['imagenUrl'] ?? dto['imagen'] ?? dto['imageUrl']) || undefined,
      sku: this.texto(dto['sku'] ?? dto['codigo'] ?? dto['codigoProducto']) || undefined,
      tipoProducto: this.texto(dto['tipoProducto'] ?? dto['tipo']) || undefined,
      precioCompra: this.numero(dto['precioCosto'] ?? dto['precioCompra'] ?? dto['costo']),
      stockMinimo: this.numero(dto['stockMinimo'] ?? dto['minimoStock']),
      raw: dto,
    };
  }

  /** Adapta el formulario administrativo al contrato real de catalogo-service. */
  construirPayload(payload: ProductoPayload): Record<string, unknown> {
    return {
      nombre: payload.nombre,
      descripcion: payload.descripcion,
      sku: payload.sku,
      categoriaId: payload.categoriaId,
      precioMinorista: payload.precio,
      precioCosto: payload.precioCompra ?? 0,
      unidadMedidaSunat: 'NIU',
      tipoAfectacionIgv: '10',
      visibleWeb: payload.visibleWeb,
      activo: payload.activo,
      tipoProducto: payload.tipoProducto || 'GENERAL',
      imagenUrl: payload.imagenUrl,
      stockMinimo: payload.stockMinimo,
    };
  }

  private extraerLista(response: unknown): Dto[] {
    if (Array.isArray(response)) return response.filter(this.esObjeto);
    if (!this.esObjeto(response)) return [];
    for (const key of ['content', 'data', 'productos', 'items', 'resultado']) {
      const value = response[key];
      if (Array.isArray(value)) return value.filter(this.esObjeto);
      if (this.esObjeto(value)) {
        const nested = value['content'] ?? value['items'] ?? value['productos'];
        if (Array.isArray(nested)) return nested.filter(this.esObjeto);
      }
    }
    return [];
  }

  private extraerObjeto(response: unknown): Dto {
    if (!this.esObjeto(response)) return {};
    for (const key of ['data', 'producto', 'resultado'])
      if (this.esObjeto(response[key])) return response[key] as Dto;
    return response;
  }

  private readonly esObjeto = (value: unknown): value is Dto =>
    typeof value === 'object' && value !== null && !Array.isArray(value);
  private texto(value: unknown): string {
    return typeof value === 'string' || typeof value === 'number' ? String(value).trim() : '';
  }
  private numero(value: unknown): number | undefined {
    const parsed = typeof value === 'number' ? value : Number(value);
    return Number.isFinite(parsed) ? parsed : undefined;
  }
  private valorId(value: unknown): string | number | undefined {
    return typeof value === 'string' || typeof value === 'number' ? value : undefined;
  }
  private booleano(value: unknown, fallback: boolean): boolean {
    if (typeof value === 'boolean') return value;
    if (typeof value === 'string') return value.toLowerCase() === 'true' || value === '1';
    if (typeof value === 'number') return value === 1;
    return fallback;
  }
}
