# Backend LibWill

Backend basado en microservicios Spring Boot con configuracion centralizada, descubrimiento Eureka, gateway, seguridad JWT, bases MySQL por servicio, migraciones Flyway, Postman y observabilidad.

## Servicios Incluidos

| Servicio | Puerto DEV | Base DEV | Responsabilidad |
| --- | ---: | --- | --- |
| `config-server` | 7071 | - | Configuracion centralizada desde `infra/config-repo`. |
| `registry-server` | 7081 | - | Registro y descubrimiento Eureka. |
| `gateway` | 7091 | - | Entrada unica, CORS, JWT y rutas. |
| `auth-service` | 8041 | `db_auth` | Login, JWT, usuarios, roles, clientes, asistencia. |
| `catalogo-service` | 8081 | `db_catalogo` | Productos y categorias. |
| `tienda-service` | 8083 | `db_tiendas` | Tiendas, terminales POS y zonas. |
| `inventario-service` | 8085 | `db_inventario` | Stock, reservas, movimientos y reportes. |
| `venta-service` | 8087 | `db_venta` | Ventas, pagos DEV, comprobantes, outbox y reportes. |
| `auditoria-service` | 8089 | `db_auditoria` | Eventos de auditoria. |
| `delivery-service` | 8091 | `db_delivery` | Repartidores, solicitudes y seguimiento delivery. |

## Orden Recomendado

1. `infra/config-server`
2. `infra/registry-server`
3. `infra/gateway`
4. Servicios de negocio en `services/`

## Configuracion

La configuracion DEV vive en `infra/config-repo/*-dev.yml`. Las credenciales DEV usan variables con fallback local, por ejemplo:

- `DB_USERNAME_DEV=libwill`
- `DB_PASSWORD_DEV=libwill`
- `JWT_SECRET_DEV=0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef`
- `INTERNAL_API_KEY=libwill-internal-dev`

Los valores anteriores son solo para desarrollo. En produccion deben reemplazarse por variables seguras.

## Seguridad JWT

`auth-service` emite tokens JWT y el gateway valida las rutas protegidas. Roles reales encontrados:

- `ROLE_ADMIN`
- `ROLE_ADMIN_TIENDA`
- `ROLE_VENDEDOR`
- `ROLE_CLIENTE`
- `ROLE_REPARTIDOR`

El JWT incluye informacion de usuario, cliente y tiendas asignadas cuando aplica. Las llamadas internas usan header `X-Internal-Api-Key`.

## Endpoints Principales

- Auth: `/api/auth/login`, `/api/auth/register`, `/api/auth/me`, `/api/auth/admin/usuarios`.
- Clientes: `/api/clientes`.
- Catalogo: `/api/productos`, `/api/productos/publicos`, `/api/categorias`.
- Tiendas: `/api/tiendas`, `/api/tiendas/{tiendaId}/terminales`, `/api/tiendas/{tiendaId}/zonas`.
- Inventario: `/api/inventario/tiendas/{tiendaId}/productos`, `/api/inventario/reservar`, `/api/inventario/confirmar-reserva`, `/api/inventario/liberar-reserva`, `/api/inventario/reponer`.
- Ventas: `/api/ventas`, `/api/ventas/online/rapida`, `/api/ventas/{id}/anular`, `/api/ventas/{id}/confirmar-pago`.
- Pagos: `/api/pagos/ventas/{ventaId}`, `/api/pagos/{pagoId}/comprobante`, `/api/pagos/{pagoId}/aprobar`.
- Comprobantes: `/api/comprobantes`, `/api/comprobantes/ventas/{ventaId}`.
- Reportes: `/api/reportes/ventas/*`, `/api/reportes/pagos/*`, `/api/reportes/comprobantes/*`, `/api/reportes/inventario/*`.
- Auditoria: `/api/auditoria/eventos`.
- Delivery: `/api/delivery/ventas/{ventaId}/cotizar`, `/api/delivery/ventas/{ventaId}/solicitar`, `/api/delivery/repartidor/*`, `/api/delivery/admin/repartidores/solicitudes`.

## Pruebas Basicas

Ejecutar por servicio:

```powershell
mvn -q test
```

Validar compose principal:

```powershell
cd backend/infra
docker compose config
```

Coleccion Postman:

```text
backend/docs/postman/libwill-e2e.postman_collection.json
backend/docs/postman/libwill-dev.postman_environment.json
```
