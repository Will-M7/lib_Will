export interface LoginRequest {
  username: string;
  password: string;
}

export interface AuthUser {
  id?: number | string;
  clienteId?: number | string;
  username?: string;
  email?: string;
  nombre?: string;
  roles?: string[];
  authorities?: Array<string | { authority?: string; name?: string }>;
  tiendaIds?: Array<number | string>;
  cliente?: { id?: number | string; clienteId?: number | string; [key: string]: unknown };
  [key: string]: unknown;
}

export interface LoginResponse extends AuthUser {
  token?: string;
  accessToken?: string;
  jwt?: string;
  usuario?: AuthUser;
  user?: AuthUser;
}

export type AuthRole =
  | 'ROLE_ADMIN'
  | 'ROLE_ADMIN_TIENDA'
  | 'ROLE_VENDEDOR'
  | 'ROLE_CLIENTE'
  | 'ROLE_REPARTIDOR';

export interface AuthMe extends AuthUser {}
