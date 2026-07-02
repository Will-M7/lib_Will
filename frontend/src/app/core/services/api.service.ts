import { HttpClient } from '@angular/common/http'; import { Observable } from 'rxjs'; import { environment } from '../../../environments/environment';
export abstract class ApiService<T = unknown> { protected abstract readonly endpoint: string; constructor(protected readonly http: HttpClient) {} listar(): Observable<T[]> { return this.http.get<T[]>(`${environment.apiUrl}${this.endpoint}`); } }
