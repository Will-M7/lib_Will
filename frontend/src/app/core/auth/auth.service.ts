import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { catchError, map, Observable, of, switchMap, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AuthMe, AuthUser, LoginRequest, LoginResponse } from '../models/auth.models';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly tokenKey = 'libwill_token';
  private readonly userKey = 'libwill_user';

  login(credentials: LoginRequest): Observable<LoginResponse> {
    return this.http
      .post<LoginResponse>(`${environment.apiUrl}/api/auth/login`, credentials)
      .pipe(
        tap((response) => this.persistSession(response)),
        switchMap((response) =>
          this.me().pipe(
            tap((user) => this.persistUser(user)),
            map(() => response),
            catchError(() => of(response)),
          ),
        ),
      );
  }

  me(): Observable<AuthMe> {
    return this.http.get<AuthMe>(`${environment.apiUrl}/api/auth/me`).pipe(
      tap((user) => this.persistUser(user)),
    );
  }

  logout(): void {
    localStorage.removeItem(this.tokenKey);
    localStorage.removeItem(this.userKey);
  }

  getToken(): string | null {
    return localStorage.getItem(this.tokenKey);
  }
  isAuthenticated(): boolean {
    return !!this.getToken();
  }

  getCurrentUser(): AuthUser | null {
    const stored = this.readStoredUser();
    const tokenData = this.readTokenPayload();
    if (!stored && !tokenData) return null;
    return { ...(tokenData ?? {}), ...(stored ?? {}) };
  }

  /** Alias conservado para no romper consumidores de la fase anterior. */
  getUser(): AuthUser | null {
    return this.getCurrentUser();
  }

  getClienteId(): string | number | null {
    const user = this.getCurrentUser();
    const nested = this.isRecord(user?.cliente) ? user?.cliente : undefined;
    const value =
      user?.clienteId ??
      user?.['idCliente'] ??
      user?.['cliente_id'] ??
      nested?.['clienteId'] ??
      nested?.['id'];
    return typeof value === 'string' || typeof value === 'number' ? value : null;
  }

  getRoles(): string[] {
    const user = this.getCurrentUser();
    return this.normalizeRoles(user?.roles ?? user?.authorities ?? user?.['role'] ?? user?.['rol']);
  }

  hasRole(role: string): boolean {
    return this.getRoles().includes(this.normalizeRoleName(role));
  }
  hasAnyRole(roles: string[]): boolean {
    return roles.some((role) => this.hasRole(role));
  }

  private persistSession(response: LoginResponse): void {
    const token = response.token ?? response.accessToken ?? response.jwt;
    if (token) localStorage.setItem(this.tokenKey, token);

    const nested = response.usuario ?? response.user ?? {};
    const tokenData = token ? this.decodeToken(token) : null;
    const user: AuthUser = {
      ...(tokenData ?? {}),
      ...nested,
      id:
        nested.id ??
        response.id ??
        this.idValue(response['usuarioId']) ??
        tokenData?.id ??
        this.idValue(tokenData?.['usuarioId']),
      clienteId: nested.clienteId ?? response.clienteId ?? tokenData?.clienteId,
      username:
        nested.username ??
        response.username ??
        tokenData?.username ??
        this.stringValue(tokenData?.['sub']),
      email: nested.email ?? response.email ?? tokenData?.email,
      nombre: nested.nombre ?? response.nombre ?? tokenData?.nombre,
      roles: this.normalizeRoles(
        nested.roles ??
          nested.authorities ??
          response.roles ??
          response.authorities ??
          tokenData?.roles ??
          tokenData?.authorities,
      ),
      authorities: nested.authorities ?? response.authorities ?? tokenData?.authorities,
      tiendaIds: nested.tiendaIds ?? response.tiendaIds ?? tokenData?.tiendaIds,
      cliente: nested.cliente ?? response.cliente ?? tokenData?.cliente,
    };
    localStorage.setItem(this.userKey, JSON.stringify(user));
  }

  private persistUser(user: AuthUser): void {
    const current = this.getCurrentUser() ?? {};
    const merged: AuthUser = {
      ...current,
      ...user,
      roles: this.normalizeRoles(user.roles ?? user.authorities ?? user['role'] ?? user['rol'] ?? current.roles),
    };
    localStorage.setItem(this.userKey, JSON.stringify(merged));
  }

  private readStoredUser(): AuthUser | null {
    try {
      return JSON.parse(localStorage.getItem(this.userKey) ?? 'null') as AuthUser | null;
    } catch {
      return null;
    }
  }

  private readTokenPayload(): AuthUser | null {
    const token = this.getToken();
    return token ? this.decodeToken(token) : null;
  }

  private decodeToken(token: string): AuthUser | null {
    try {
      const segment = token.split('.')[1];
      if (!segment) return null;
      const normalized = segment
        .replace(/-/g, '+')
        .replace(/_/g, '/')
        .padEnd(Math.ceil(segment.length / 4) * 4, '=');
      const binary = atob(normalized);
      const json = decodeURIComponent(
        Array.from(binary)
          .map((char) => `%${char.charCodeAt(0).toString(16).padStart(2, '0')}`)
          .join(''),
      );
      return JSON.parse(json) as AuthUser;
    } catch {
      return null;
    }
  }

  private normalizeRoles(value: unknown): string[] {
    const roles = Array.isArray(value) ? value : value ? [value] : [];
    const normalized = roles
      .map((role) => {
        if (typeof role === 'string') return role;
        if (this.isRecord(role))
          return this.stringValue(role['authority'] ?? role['name'] ?? role['role']);
        return '';
      })
      .map((role) => (role ? this.normalizeRoleName(role) : ''))
      .filter((role): role is string => typeof role === 'string' && role.length > 0);
    return [...new Set(normalized)];
  }

  private normalizeRoleName(role: string): string {
    const value = role.trim().toUpperCase();
    if (!value || value === 'ROLE_INTERNAL') return '';
    return value.startsWith('ROLE_') ? value : `ROLE_${value}`;
  }

  private isRecord(value: unknown): value is Record<string, unknown> {
    return typeof value === 'object' && value !== null && !Array.isArray(value);
  }
  private stringValue(value: unknown): string | undefined {
    return typeof value === 'string' ? value : undefined;
  }
  private idValue(value: unknown): string | number | undefined {
    return typeof value === 'string' || typeof value === 'number' ? value : undefined;
  }
}
