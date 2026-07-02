# FASE 1 - SEGURIDAD Y CONFIGURACION BACKEND LIBWILL

Fecha: 2026-06-28
Proyecto: D:\Aplicaciones_distribuidas\LibWill-Microservicios
Alcance: solo backend

## Cambios realizados

### 1. Gateway endurecido
- `/api/clientes/**` ya no puede quedar publico completo por flag.
- `/api/inventario/**` ya no puede quedar publico completo por flag.
- Se mantienen publicos solo los endpoints necesarios:
  - `POST /api/auth/login`
  - `POST /api/auth/register`
  - `GET /api/auth/health`
  - `GET /actuator/health`
  - `GET /api/productos/publicos`
  - `GET /api/productos/publicos/*`
  - `POST /api/ventas/online/rapida`
  - `GET /api/ventas/online/rapida/*`
  - `POST /api/pagos/online/rapida/**`
- Si se activa `libwill.security.public-client-routes`, solo libera `POST /api/clientes/validar-documento`.
- Si se activa `libwill.security.public-inventory-routes`, solo libera `GET /api/inventario/tiendas/*/productos/*/stock`.
- Swagger y Prometheus quedan controlados por:
  - `libwill.security.swagger-public`
  - `libwill.security.actuator-prometheus-public`

### 2. Swagger y Actuator por ambiente
- En dev, Swagger y Prometheus pueden quedar publicos para trabajo local.
- En prod, `swagger-public: false` y `actuator-prometheus-public: false`.
- `/actuator/health` queda publico, con detalle basico en prod (`show-details: never`).
- `/actuator/info` requiere autenticacion.
- `/actuator/prometheus` requiere `ROLE_ADMIN` cuando no esta habilitado como publico.
- Swagger requiere `ROLE_ADMIN` cuando no esta habilitado como publico.

### 3. Endpoints internos protegidos
- Se agrego filtro `InternalApiKeyFilter` en:
  - `auth-service`
  - `venta-service`
  - `delivery-service`
- El filtro lee `X-Internal-Api-Key` y, si coincide con `internal.api-key`, crea autoridad `ROLE_INTERNAL`.
- Rutas internas endurecidas:
  - `auth-service`: `/api/auth/internal/**` requiere `ROLE_INTERNAL`.
  - `venta-service`: `/api/ventas/internal/**` requiere `ROLE_INTERNAL`.
  - `delivery-service`: `/api/delivery/internal/**` requiere `ROLE_INTERNAL`.
- Los controllers internos mantienen validacion de API key, por lo que queda doble control: filtro de seguridad + validacion local.

### 4. Configuracion huerfana marcada como legado
No se borraron archivos para evitar romper despliegues antiguos. Se marcaron como no usados en backend actual:
- `auth-dev.yml`, `auth-prod.yml`
- `catalogo-dev.yml`, `catalogo-prod.yml`
- `producto-dev.yml`, `producto-prod.yml`
- `pago-ms-dev.yml`, `pago-ms-prod.yml`
- `orden-ms-dev.yml`, `orden-ms-prod.yml`

### 5. Secretos por ambiente
- En dev se usan variables con fallback local:
  - `JWT_SECRET_DEV`
  - `DB_USERNAME_DEV`
  - `DB_PASSWORD_DEV`
  - `INTERNAL_API_KEY`
- En prod se usan variables obligatorias:
  - `JWT_SECRET`
  - `JWT_ISSUER`
  - `DB_USERNAME`
  - `DB_PASSWORD`
  - `INTERNAL_API_KEY`
- Se elimino default inseguro de `JWT_SECRET` en prod de `inventario-service`.
- Se eliminaron defaults `libwill/libwill` en prod de `tienda-service`.

## Archivos modificados

### Codigo
- `infra/gateway/src/main/java/com/upeu/gateway/config/SecurityConfig.java`
- `services/auth-service/src/main/java/com/libwill/auth/config/SecurityConfig.java`
- `services/auth-service/src/main/java/com/libwill/auth/config/InternalApiKeyFilter.java`
- `services/venta-service/src/main/java/com/libwill/ventas/config/SecurityConfig.java`
- `services/venta-service/src/main/java/com/libwill/ventas/config/InternalApiKeyFilter.java`
- `services/delivery-service/src/main/java/com/libwill/delivery/config/SecurityConfig.java`
- `services/delivery-service/src/main/java/com/libwill/delivery/config/InternalApiKeyFilter.java`
- `services/catalogo-service/src/main/java/com/libwill/catalogo/config/SecurityConfig.java`
- `services/tienda-service/src/main/java/com/libwill/tienda/config/SecurityConfig.java`
- `services/inventario-service/src/main/java/com/libwill/inventario/config/SecurityConfig.java`
- `services/auditoria-service/src/main/java/com/libwill/auditoria/config/SecurityConfig.java`

### Tests
- `infra/gateway/src/test/java/com/upeu/gateway/GatewayApplicationTests.java`
- `infra/gateway/src/test/resources/application-test.yml`
- `services/auth-service/src/test/java/com/libwill/auth/service/InternalApiKeyFilterTest.java`
- `services/venta-service/src/test/java/com/libwill/ventas/service/InternalApiKeyFilterTest.java`
- `services/delivery-service/src/test/java/com/libwill/delivery/InternalApiKeyFilterTest.java`
- `services/auth-service/pom.xml`
- `services/venta-service/pom.xml`

### Configuracion
- `infra/config-repo/*-service-dev.yml` y `*-service-prod.yml` de servicios reales.
- `infra/config-repo/gateway-dev.yml`
- `infra/config-repo/gateway-prod.yml`
- Archivos legacy marcados: `auth-*`, `catalogo-*`, `producto-*`, `pago-ms-*`, `orden-ms-*`.

## Rutas que quedaron publicas

- `GET /actuator/health`
- `POST /api/auth/login`
- `POST /api/auth/register`
- `GET /api/auth/health`
- `GET /api/productos/publicos`
- `GET /api/productos/publicos/*`
- `POST /api/ventas/online/rapida`
- `GET /api/ventas/online/rapida/*`
- `POST /api/pagos/online/rapida/**`
- Swagger y Prometheus solo si el ambiente define explicitamente `swagger-public: true` o `actuator-prometheus-public: true`.

## Rutas protegidas relevantes

- `/api/clientes/**`: protegido por roles, salvo `POST /api/clientes/validar-documento` si se habilita explicitamente.
- `/api/inventario/**`: protegido por roles, salvo consulta puntual de stock si se habilita explicitamente.
- `/api/auth/internal/**`: `ROLE_INTERNAL` + `X-Internal-Api-Key` valida.
- `/api/ventas/internal/**`: `ROLE_INTERNAL` + `X-Internal-Api-Key` valida.
- `/api/delivery/internal/**`: `ROLE_INTERNAL` + `X-Internal-Api-Key` valida.
- `/actuator/prometheus`: `ROLE_ADMIN` en prod.
- `/swagger-ui/**` y `/v3/api-docs/**`: `ROLE_ADMIN` en prod o deshabilitado por `springdoc`.

## Como probar en Postman

### Publico: login
```http
POST http://localhost:7091/api/auth/login
Content-Type: application/json

{"username":"admin","password":"admin"}
```

### Publico: productos web
```http
GET http://localhost:7091/api/productos/publicos
```

### Protegido: clientes ya no publico
```http
GET http://localhost:7091/api/clientes
```
Esperado sin token: `401 Unauthorized`.

### Protegido: inventario ya no publico
```http
POST http://localhost:7091/api/inventario/descontar
Content-Type: application/json

{}
```
Esperado sin token: `401 Unauthorized`.

### Interno: venta delivery context
```http
GET http://localhost:8087/api/ventas/internal/1/delivery-context
X-Internal-Api-Key: <INTERNAL_API_KEY>
```
Esperado con API key valida: pasa la seguridad y ejecuta validacion del controller.
Esperado sin API key: `401/403`.

### Tecnico prod: Prometheus
```http
GET http://localhost:7091/actuator/prometheus
Authorization: Bearer <token-admin>
```
Esperado con ADMIN: permitido. Sin token: `401`. Con rol no ADMIN: `403`.

## Comandos ejecutados

```powershell
mvn -q test  # infra/gateway
mvn -q test  # services/auth-service
mvn -q test  # services/venta-service
mvn -q test  # services/delivery-service
mvn -q test  # services/catalogo-service
mvn -q test  # services/tienda-service
mvn -q test  # services/inventario-service
mvn -q test  # services/auditoria-service
```

## Resultado de compilacion y tests

Todos los comandos Maven anteriores terminaron con exit code 0.

Notas observadas durante tests:
- Config Server no estaba levantado; la importacion es optional y los tests continuaron correctamente.
- Algunos tests muestran warnings esperados de auditoria/Feign sin servicios registrados.
- SpringDoc advierte que Swagger esta habilitado en tests/dev; en prod queda deshabilitado por configuracion.

## Riesgos pendientes

- Aun no hay mTLS ni token interno firmado entre servicios; la API key interna es mejora incremental, no seguridad zero-trust completa.
- Conviene mover secretos reales a Vault, Docker secrets o gestor equivalente.
- Falta rate limiting en Gateway para login, compra rapida y pagos rapidos.
- Falta auditoria de accesos a endpoints tecnicos y administrativos.
- Falta revisar despliegue Docker para asegurar que `INTERNAL_API_KEY`, `JWT_SECRET`, `DB_USERNAME` y `DB_PASSWORD` se inyecten en prod.
- Los archivos legacy siguen presentes por seguridad operativa; deben eliminarse solo cuando se confirme que ningun despliegue antiguo los consume.
