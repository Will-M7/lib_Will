# Seguridad

LibWill usa JWT para autenticacion y autorizacion basica.

## JWT

`auth-service` emite tokens JWT despues del login. El token se envia en cada peticion protegida:

```http
Authorization: Bearer {{token}}
```

## Roles

Roles oficiales:

- `ROLE_ADMIN`
- `ROLE_ADMIN_TIENDA`
- `ROLE_VENDEDOR`
- `ROLE_CLIENTE`

## Registro publico seguro

El registro publico no permite asignar roles enviados por el cliente. Todo usuario creado por registro publico recibe `ROLE_CLIENTE`. Esto evita que un atacante se registre como administrador manipulando el JSON.

## Gateway

El Gateway es la entrada protegida al sistema. Centraliza rutas y validacion JWT. Las rutas publicas deben ser solo las necesarias, por ejemplo login y registro.

## Rutas publicas y protegidas

Publicas esperadas:

- `POST /api/auth/login`
- `POST /api/auth/register`
- Swagger o health si se decide exponerlos en DEV.

Protegidas esperadas:

- Clientes.
- Productos.
- Tiendas.
- Inventario.
- Ventas.
- Pagos.
- Comprobantes.
- Reportes administrativos.
- Endpoints administrativos.

## Clientes dentro de auth-service

Los clientes comerciales viven en `auth-service`, pero siguen separados de usuarios. No todos los clientes tienen login. Esto permite ventas a clientes sin cuenta y mantiene seguridad clara.

## Validacion del token

`/api/auth/me` usa el JWT para reconocer al usuario autenticado. Las llamadas internas pueden reenviar el Bearer Token mediante Feign cuando corresponde.

## Alcance por claims

El JWT incluye:

- `usuarioId`
- `clienteId` cuando aplica
- `tiendaIds` para admin tienda y vendedor

Reglas principales:

- `ROLE_ADMIN` opera globalmente.
- `ROLE_ADMIN_TIENDA` y `ROLE_VENDEDOR` operan dentro de sus `tiendaIds`.
- `ROLE_CLIENTE` opera solo sobre su propio `clienteId`.
- `ROLE_CLIENTE` no consulta auditoria ni reportes administrativos.

Los reportes Paso H aplican la misma regla: admin ve todo, admin tienda/vendedor solo tiendas asignadas, cliente bloqueado.
