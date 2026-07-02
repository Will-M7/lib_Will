# FASE 2 - Robustez empresarial del core backend LibWill

Fecha: 2026-06-28
Proyecto: D:\Aplicaciones_distribuidas\LibWill-Microservicios
Alcance: solo backend. No se implemento Kafka/RabbitMQ, no se separaron pago-service ni comprobante-service y no se modifico frontend.

## Resultado final

APTO para pasar a FASE 3.

La FASE 2 refuerza el core validado en FASE 1/1.5 sin cambiar rutas funcionales existentes ni contratos Postman de negocio. Los cambios se enfocaron en errores API, tolerancia a fallos Feign, idempotencia, compensaciones pendientes y pruebas de concurrencia/idempotencia.

## Cambios realizados

### 1. Contrato comun ApiError

Se estandarizo el formato de error en los servicios backend tocados:

```json
{
  "timestamp": "2026-06-28T16:00:00",
  "status": 400,
  "error": "Bad Request",
  "messages": ["detalle del error"],
  "path": "/api/..."
}
```

Servicios actualizados:

- auth-service
- catalogo-service
- inventario-service
- venta-service
- tienda-service
- delivery-service
- auditoria-service

Se ajustaron los `GlobalExceptionHandler` para construir respuestas con `HttpServletRequest` y `path`, manteniendo codigos HTTP existentes.

### 2. Feign, timeouts, retry y circuit breaker

Se agregaron timeouts Feign por defecto y se habilito circuit breaker OpenFeign donde aplica:

- `connect-timeout: 2000`
- `read-timeout: 5000`
- `spring.cloud.openfeign.circuitbreaker.enabled: true`

En venta-service se agregaron retries controlados con Resilience4j solo en lecturas/validaciones:

- catalogoProductos: 2 intentos
- clientes: 2 intentos
- tiendaService: 2 intentos
- inventario: 1 intento, sin reintento efectivo, para evitar duplicar operaciones sensibles

En inventario-service se agregaron retries en validadores externos de catalogo y tienda. No se agregaron retries a mutaciones de inventario.

En delivery-service se configuraron timeouts Feign sin introducir nuevas dependencias de Resilience4j.

### 3. Idempotencia reforzada con operacionId

Venta ya usaba `operacionId` como barrera de idempotencia. Se reforzo con prueba concurrente para confirmar que dos requests simultaneas con el mismo `operacionId` no duplican descuento de inventario.

Comprobantes:

- Se agrego busqueda por `operacionId` antes de generar comprobante.
- Se agrego indice unico sobre `comprobantes_venta(operacion_id)`.
- Se agrego test para confirmar que no se duplica comprobante por `operacionId`.

Pagos e inventario conservan sus mecanismos existentes basados en `operacionId`; se evito agregar retries automaticos sobre mutaciones para no romper idempotencia practica.

### 4. Compensaciones pendientes

Se agrego un mecanismo interno en venta-service para registrar compensaciones no resueltas cuando falla la compensacion inmediata tras un error de inventario.

Tipos soportados:

- `REPONER_STOCK`
- `LIBERAR_RESERVA`

Estados soportados:

- `PENDIENTE`
- `RESUELTA`

Endpoints protegidos:

- `GET /api/ventas/compensaciones-pendientes`
- `POST /api/ventas/compensaciones-pendientes/{id}/reintentar`

Acceso permitido solo a `ROLE_ADMIN` y `ROLE_ADMIN_TIENDA`, respetando alcance de tienda para administradores de tienda.

### 5. Pruebas de concurrencia

Inventario:

- Se conservaron y ejecutaron pruebas de concurrencia existentes contra sobreventa.
- Suite: `InventarioConcurrencyIntegrationTest` con 3 pruebas OK.

Venta:

- Se agrego prueba `operacionConcurrenteConMismoOperacionIdNoDuplicaDescuentoInventario`.
- Verifica que dos solicitudes concurrentes con el mismo `operacionId` no dupliquen llamada a `descontarStock`.

## Archivos modificados

### Configuracion

- `infra/config-repo/venta-service-dev.yml`
- `infra/config-repo/venta-service-prod.yml`
- `infra/config-repo/inventario-service-dev.yml`
- `infra/config-repo/inventario-service-prod.yml`
- `infra/config-repo/delivery-service-dev.yml`
- `infra/config-repo/delivery-service-prod.yml`

### ApiError y handlers

- `services/auth-service/src/main/java/com/libwill/auth/exception/ApiError.java`
- `services/auth-service/src/main/java/com/libwill/auth/exception/GlobalExceptionHandler.java`
- `services/catalogo-service/src/main/java/com/libwill/catalogo/exception/ApiError.java`
- `services/catalogo-service/src/main/java/com/libwill/catalogo/exception/GlobalExceptionHandler.java`
- `services/inventario-service/src/main/java/com/libwill/inventario/exception/ApiError.java`
- `services/inventario-service/src/main/java/com/libwill/inventario/exception/GlobalExceptionHandler.java`
- `services/venta-service/src/main/java/com/libwill/ventas/exception/ApiError.java`
- `services/venta-service/src/main/java/com/libwill/ventas/exception/GlobalExceptionHandler.java`
- `services/tienda-service/src/main/java/com/libwill/tienda/exception/ApiError.java`
- `services/tienda-service/src/main/java/com/libwill/tienda/exception/GlobalExceptionHandler.java`
- `services/delivery-service/src/main/java/com/libwill/delivery/exception/ApiError.java`
- `services/delivery-service/src/main/java/com/libwill/delivery/exception/GlobalExceptionHandler.java`
- `services/auditoria-service/src/main/java/com/libwill/auditoria/exception/ApiError.java`
- `services/auditoria-service/src/main/java/com/libwill/auditoria/exception/GlobalExceptionHandler.java`

### Feign / resiliencia

- `services/venta-service/src/main/java/com/libwill/ventas/service/ExternalServiceFacade.java`
- `services/inventario-service/src/main/java/com/libwill/inventario/service/CatalogoProductoValidator.java`
- `services/inventario-service/src/main/java/com/libwill/inventario/service/TiendaValidator.java`

### Venta, comprobantes y compensaciones

- `services/venta-service/src/main/java/com/libwill/ventas/entity/EstadoCompensacion.java`
- `services/venta-service/src/main/java/com/libwill/ventas/entity/TipoCompensacion.java`
- `services/venta-service/src/main/java/com/libwill/ventas/entity/CompensacionPendiente.java`
- `services/venta-service/src/main/java/com/libwill/ventas/dto/CompensacionPendienteResponse.java`
- `services/venta-service/src/main/java/com/libwill/ventas/repository/CompensacionPendienteRepository.java`
- `services/venta-service/src/main/java/com/libwill/ventas/repository/ComprobanteVentaRepository.java`
- `services/venta-service/src/main/java/com/libwill/ventas/service/VentaService.java`
- `services/venta-service/src/main/java/com/libwill/ventas/service/ComprobanteService.java`
- `services/venta-service/src/main/java/com/libwill/ventas/controller/VentaController.java`
- `services/venta-service/src/main/java/com/libwill/ventas/config/SecurityConfig.java`
- `services/venta-service/src/main/resources/db/migration/V15__add_compensaciones_pendientes.sql`

### Tests

- `services/inventario-service/src/test/java/com/libwill/inventario/exception/GlobalExceptionHandlerTest.java`
- `services/venta-service/src/test/java/com/libwill/ventas/service/VentaServiceTest.java`
- `services/venta-service/src/test/java/com/libwill/ventas/service/ComprobanteServiceTest.java`

## Rutas nuevas o relevantes

Publicas: sin cambios respecto a FASE 1/1.5.

Protegidas nuevas:

- `GET /api/ventas/compensaciones-pendientes` requiere `ROLE_ADMIN` o `ROLE_ADMIN_TIENDA`.
- `POST /api/ventas/compensaciones-pendientes/{id}/reintentar` requiere `ROLE_ADMIN` o `ROLE_ADMIN_TIENDA`.

No se abrio `/api/clientes/**`, `/api/inventario/**` ni `/internal/**`.

## Como probar en Postman

Variables existentes de FASE 1.5 se mantienen:

- `base_url`
- `token_admin`
- `token_admin_tienda`
- `token_vendedor`
- `token_cliente`
- `token_repartidor`
- `internal_api_key`

Pruebas sugeridas:

1. Con `token_admin`: `GET {{base_url}}/api/ventas/compensaciones-pendientes` debe responder 200.
2. Con `token_admin_tienda`: la misma ruta debe responder 200 y devolver solo compensaciones de sus tiendas.
3. Con `token_vendedor` o `token_cliente`: debe responder 403.
4. Sin token: debe responder 401/403 segun Gateway/security chain.
5. Para reintentar: `POST {{base_url}}/api/ventas/compensaciones-pendientes/{id}/reintentar` con admin o admin tienda valido.

No se actualizaron colecciones Postman porque no cambiaron rutas existentes, cabeceras ni passwords DEV; solo se agregaron endpoints administrativos nuevos.

## Comandos ejecutados

```powershell
Push-Location services\venta-service; mvn -q test; $code=$LASTEXITCODE; Pop-Location; exit $code
Push-Location services\inventario-service; mvn -q test; $code=$LASTEXITCODE; Pop-Location; exit $code
$modules=@('services\auth-service','services\catalogo-service','services\tienda-service','services\delivery-service','services\auditoria-service'); foreach($module in $modules){ Push-Location $module; mvn -q test; $code=$LASTEXITCODE; Pop-Location; if($code -ne 0){ exit $code } }
```

## Resultado de tests

Total consolidado: 155 tests OK, 0 failures, 0 errors.

Resumen por areas relevantes:

- auth-service: OK
- catalogo-service: OK
- tienda-service: OK
- inventario-service: OK, incluyendo `InventarioConcurrencyIntegrationTest` con 3 tests
- venta-service: OK, incluyendo `VentaServiceTest` con 38 tests y `ComprobanteServiceTest` con 10 tests
- delivery-service: OK
- auditoria-service: OK

Durante tests aparecieron warnings esperados por Config Server opcional no levantado y clientes de auditoria no disponibles en contexto de prueba. No fueron errores de build.

## Flujos validados por pruebas automatizadas

- Login/JWT y servicios de auth existentes.
- Seguridad interna con filtros de API key existentes.
- Catalogo y tienda sobre pruebas existentes.
- Inventario con concurrencia, reservas/descuentos y errores estandarizados.
- Venta fisica, venta online, pagos, comprobantes, delivery integration y expiracion de reservas segun suites existentes.
- Idempotencia de venta por `operacionId` ante duplicidad concurrente.
- Idempotencia de comprobante por `operacionId`.
- Registro y reintento de compensacion pendiente.

## Riesgos pendientes

- Las compensaciones pendientes son manuales/administrativas. FASE 3 podria agregar scheduler de reintentos con backoff y limite de intentos si se decide.
- No se agrego mensajeria por restriccion explicita; por tanto las compensaciones siguen siendo sincronas/manuales.
- Los retries se dejaron deliberadamente conservadores para no duplicar mutaciones; cualquier retry de endpoints mutables debe revisarse endpoint por endpoint.
- Recomendable validar en runtime DEV una vez mas si se desea observar tablas reales de compensacion y migracion V15 sobre MySQL existente.

## Recomendacion siguiente

Pasar a FASE 3 con foco en observabilidad operacional de compensaciones, metricas de circuit breaker/retry y estrategia de recuperacion automatica controlada, manteniendo la prohibicion de Kafka/RabbitMQ hasta que se apruebe explicitamente.
