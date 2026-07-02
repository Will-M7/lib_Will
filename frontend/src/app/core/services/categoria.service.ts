import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { catchError, map, Observable, of } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Categoria, CategoriaPayload } from '../models/categoria.model';

type Dto = Record<string, unknown>;

@Injectable({ providedIn: 'root' })
export class CategoriaService {
  private readonly url = `${environment.apiUrl}/api/categorias`;
  readonly fallback: Categoria[] = [
    {
      id: 'libros',
      nombre: 'Libros',
      descripcion: 'Historias y conocimiento',
      icono: 'pi-book',
      activo: true,
      visibleWeb: true,
    },
    {
      id: 'papeleria',
      nombre: 'Papelería',
      descripcion: 'Herramientas para crear',
      icono: 'pi-pencil',
      activo: true,
      visibleWeb: true,
    },
    {
      id: 'escolar',
      nombre: 'Material escolar',
      descripcion: 'Todo para aprender',
      icono: 'pi-graduation-cap',
      activo: true,
      visibleWeb: true,
    },
    {
      id: 'tecnologia',
      nombre: 'Tecnología educativa',
      descripcion: 'Aprendizaje conectado',
      icono: 'pi-desktop',
      activo: true,
      visibleWeb: true,
    },
  ];

  constructor(private readonly http: HttpClient) {}

  /** Listado público: mantiene fallback visual para landing y catálogo. */
  listar(): Observable<Categoria[]> {
    return this.listarAdmin().pipe(
      map((items) => (items.length ? items : this.fallback)),
      catchError(() => of(this.fallback)),
    );
  }

  /** Listado administrativo: expone el error real y nunca mezcla fallbacks visuales. */
  listarAdmin(): Observable<Categoria[]> {
    return this.http.get<unknown>(this.url).pipe(
      map((response) =>
        this.extraerLista(response)
          .map((item, index) => this.mapearCategoria(item, index))
          .filter((item) => !!item.nombre),
      ),
    );
  }

  obtenerPorId(id: string | number): Observable<Categoria> {
    return this.http
      .get<unknown>(`${this.url}/${encodeURIComponent(String(id))}`)
      .pipe(map((response) => this.mapearCategoria(this.extraerObjeto(response))));
  }

  crear(payload: CategoriaPayload): Observable<Categoria> {
    return this.http
      .post<unknown>(this.url, payload)
      .pipe(map((response) => this.mapearCategoria(this.extraerObjeto(response))));
  }

  actualizar(id: string | number, payload: CategoriaPayload): Observable<Categoria> {
    return this.http
      .put<unknown>(`${this.url}/${encodeURIComponent(String(id))}`, payload)
      .pipe(map((response) => this.mapearCategoria(this.extraerObjeto(response))));
  }

  eliminar(id: string | number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${encodeURIComponent(String(id))}`);
  }

  mapearCategoria(dto: Dto, index = 0): Categoria {
    return {
      id: this.idValue(dto['id'] ?? dto['categoriaId']) ?? `categoria-${index}`,
      nombre: this.textValue(dto['nombre'] ?? dto['name'] ?? dto['titulo']) || '',
      descripcion:
        this.textValue(dto['descripcion'] ?? dto['description']) || 'Explora esta colección.',
      icono: this.textValue(dto['icono'] ?? dto['icon']) || 'pi-tag',
      activo: this.booleanValue(dto['activo'] ?? dto['habilitada'], true),
      visibleWeb: this.booleanValue(dto['visibleWeb'] ?? dto['visible'] ?? dto['publicada'], true),
      cantidadProductos: this.numberValue(
        dto['cantidadProductos'] ?? dto['totalProductos'] ?? dto['productosCount'],
      ),
    };
  }

  private extraerLista(response: unknown): Dto[] {
    if (Array.isArray(response)) return response.filter(this.isRecord);
    if (!this.isRecord(response)) return [];
    for (const key of ['content', 'data', 'categorias', 'items', 'resultado']) {
      const value = response[key];
      if (Array.isArray(value)) return value.filter(this.isRecord);
      if (this.isRecord(value)) {
        const nested = value['content'] ?? value['items'] ?? value['categorias'];
        if (Array.isArray(nested)) return nested.filter(this.isRecord);
      }
    }
    return [];
  }

  private extraerObjeto(response: unknown): Dto {
    if (!this.isRecord(response)) return {};
    for (const key of ['data', 'categoria', 'resultado'])
      if (this.isRecord(response[key])) return response[key] as Dto;
    return response;
  }

  private readonly isRecord = (value: unknown): value is Dto =>
    typeof value === 'object' && value !== null && !Array.isArray(value);
  private idValue(value: unknown): string | number | undefined {
    return typeof value === 'string' || typeof value === 'number' ? value : undefined;
  }
  private textValue(value: unknown): string {
    return typeof value === 'string' || typeof value === 'number' ? String(value).trim() : '';
  }
  private numberValue(value: unknown): number | undefined {
    const number = Number(value);
    return Number.isFinite(number) ? number : undefined;
  }
  private booleanValue(value: unknown, fallback: boolean): boolean {
    if (typeof value === 'boolean') return value;
    if (typeof value === 'string') return value.toLowerCase() === 'true' || value === '1';
    if (typeof value === 'number') return value === 1;
    return fallback;
  }
}
