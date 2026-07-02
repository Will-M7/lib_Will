# Avance Parte 7 - Seguridad JWT en Gateway

> Documento historico. `/api/libros` fue eliminado del Gateway en la Fase 4.1.

## Rutas publicas

- `/api/auth/**`
- `/actuator/health`
- `/actuator/info`
- `/actuator/prometheus`
- Swagger: `/swagger-ui/**`, `/v3/api-docs/**` y rutas Swagger por servicio.

## Rutas protegidas

Requieren `Authorization: Bearer <token>`:

- `/api/productos/**`
- `/api/libros/**` (compatibilidad)
- `/api/categorias/**`
- `/api/clientes/**`
- `/api/inventario/**`
- `/api/ventas/**`

## Token

Login por Gateway:

```powershell
POST http://localhost:7091/api/auth/login
```

Body:

```json
{
  "username": "admin",
  "password": "admin123"
}
```

El token incluye roles: `ROLE_ADMIN`, `ROLE_VENDEDOR`, `ROLE_USER`.

## Pruebas sin token

Todas devolvieron `401`:

- `GET http://localhost:7091/api/productos`
- `GET http://localhost:7091/api/libros`
- `GET http://localhost:7091/api/clientes`
- `GET http://localhost:7091/api/inventario/movimientos`
- `GET http://localhost:7091/api/ventas`

## Pruebas con token valido

Todas devolvieron `200`:

- `GET http://localhost:7091/api/productos`
- `GET http://localhost:7091/api/libros`
- `GET http://localhost:7091/api/clientes`
- `GET http://localhost:7091/api/inventario/movimientos`
- `GET http://localhost:7091/api/ventas`

## Pruebas con token invalido

Todas devolvieron `401`.

## Cambios y estado

- `gateway-dev.yml` y `gateway-prod.yml` tienen en `false` las banderas temporales:
  - `public-catalog-routes`
  - `public-client-routes`
  - `public-inventory-routes`
  - `public-sale-routes`
- `jwt.secret` y `jwt.issuer` de Gateway DEV coinciden con `auth-service-dev.yml`.
- En PROD, Gateway usa `${JWT_SECRET}` e issuer `auth-service`.
- `SecurityConfig` mantiene publico auth, actuator basico y Swagger; todo lo demas requiere JWT salvo que alguna bandera se active manualmente.

## Errores encontrados

No se encontraron errores en esta validacion. Fue necesario esperar el refresco de Eureka/Gateway antes de validar rutas protegidas.

## Estado final

Seguridad JWT por Gateway validada.
