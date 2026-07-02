# Avance Parte 6 - auth-service + JWT

> Documento historico. `/api/libros` fue eliminado en la Fase 4.1.

## Responsabilidad

`auth-service` gestiona usuarios, roles, login y emision de JWT para LibWill.

## Entidades

- `Usuario`: `id`, `username`, `email`, `password`, `enabled`, `nombres`, `apellidos`.
- `Rol`: `id`, `nombre`.
- Relacion muchos a muchos entre usuarios y roles.

## DTOs

- `LoginRequest`
- `LoginResponse`
- `RegisterRequest`
- `UsuarioResponse`

## Endpoints

- `POST /api/auth/login`
- `POST /api/auth/register`
- `GET /api/auth/me`
- `GET /api/auth/health`

## Usuarios de prueba

- `admin` / `admin123`: `ROLE_ADMIN`, `ROLE_VENDEDOR`, `ROLE_USER`
- `vendedor` / `vendedor123`: `ROLE_VENDEDOR`
- `user` / `user123`: `ROLE_USER`

## JWT

- `jwt.secret`: configurado en `config-repo`.
- `jwt.expiration`: `3600000` ms.
- `jwt.issuer`: `auth-service`.
- El token incluye claim `roles`.

## Gateway

- `/api/auth/**` -> `lb://auth-service`
- Publicas: `/api/auth/**`, `/actuator/health`, `/actuator/info`, `/actuator/prometheus`, Swagger.
- Privadas en DEV y PROD: `/api/productos/**`, `/api/libros/**`, `/api/categorias/**`, `/api/clientes/**`, `/api/inventario/**`, `/api/ventas/**`.
- Para volver a abrir temporalmente rutas de dominio en DEV, cambiar a `true` las banderas `libwill.security.public-*-routes` en `gateway-dev.yml`.

## Pruebas

- `http://localhost:7071/auth-service/dev`: OK.
- `http://localhost:7071/gateway/dev`: OK.
- `http://localhost:8041/actuator/health`: OK.
- `http://localhost:8041/swagger-ui/index.html`: OK.
- `http://localhost:7091/api/auth/health`: OK.
- `POST http://localhost:8041/api/auth/login`: OK.
- `POST http://localhost:7091/api/auth/login`: OK.
- `GET http://localhost:7091/api/ventas` sin token: `401`.
- `GET http://localhost:7091/api/ventas` con token valido: `200`.
- `GET http://localhost:7091/api/ventas` con token invalido: `401`.

## Errores encontrados

- Faltaba registrar `JwtProperties` como `@ConfigurationProperties`; se agrego `@ConfigurationPropertiesScan`.
- Auth generaba JWT con algoritmo automatico de JJWT y Gateway esperaba HS256; se fijo emision con `HS256`.
- Gateway decodificaba el secret como Base64; se cambio a bytes UTF-8 para usar el secret plano compartido.

## Pendientes Parte 7

- Aplicar autorizacion fina por roles en Gateway o servicios.
- Continuar con observabilidad cuando se solicite.
