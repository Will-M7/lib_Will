# FASE 3 - Observabilidad y compensaciones backend LibWill

Fecha: 2026-06-28
Proyecto: D:\Aplicaciones_distribuidas\LibWill-Microservicios
Alcance: solo backend. No se implemento Kafka/RabbitMQ, no se modifico frontend y no se separaron pago-service ni comprobante-service.

## Resultado final

APTO para pasar a FASE 4.

FASE 3 quedo enfocada en mejorar observabilidad operativa y automatizar parcialmente la recuperacion de fallos ya modelados en FASE 2. No cambia los flujos validados de FASE 1.5/FASE 2: venta fisica, venta online, pago, comprobante, delivery, inventario y auditoria conservan sus rutas y contratos funcionales.

## Cambios realizados

### 1. Scheduler de compensaciones pendientes

Se agrego un scheduler en venta-service para reintentar compensaciones pendientes de forma controlada.

Caracteristicas:

- Usa ShedLock para evitar ejecuciones concurrentes entre instancias.
- Se puede habilitar/deshabilitar por configuracion.
- Aplica backoff exponencial configurable.
- Respeta maximo de intentos configurable.
- No introduce mensajeria ni workers externos.
- Reutiliza la logica de compensacion ya creada en FASE 2.

Configuracion DEV agregada:

```yaml
libwill:
  ventas:
    compensaciones:
      scheduler-enabled: true
      fixed-delay-ms: 120000
      initial-delay-ms: 45000
      lock-at-most-for: PT5M
      lock-at-least-for: PT10S
      max-intentos: 5
      backoff-base-seconds: 60
      backoff-max-seconds: 900
```

En PROD los valores quedan parametrizados con variables de entorno equivalentes.

### 2. Metricas Micrometer agregadas

Se agrego `VentaOperationalMetrics` en venta-service para exponer metricas operativas por `/actuator/prometheus`.

Metricas nuevas:

- `libwill_compensaciones_pendientes`: gauge con cantidad actual de compensaciones pendientes.
- `libwill_compensaciones_exitosas_total`: counter de compensaciones resueltas correctamente.
- `libwill_compensaciones_fallidas_total`: counter de compensaciones fallidas o reintentos fallidos.
- `libwill_circuitbreakers_abiertos`: gauge de circuit breakers abiertos en venta-service.
- `libwill_feign_retries_total`: counter de eventos de retry Resilience4j sobre clientes Feign.
- `libwill_ventas_fallidas_total`: counter de ventas que terminan fallidas o en compensacion pendiente durante el flujo.
- `libwill_ventas_fallidas`: gauge con ventas actualmente en estado FALLIDA.
- `libwill_reservas_expiradas_total`: counter de reservas expiradas por procesamiento.
- `libwill_reservas_expiradas`: gauge con ventas actualmente en estado EXPIRADA.

Nota: Resilience4j tambien expone metricas propias de circuit breaker/retry si el actuator/prometheus esta habilitado.

### 3. CorrelationId en Feign y respuesta HTTP

Se agrego `X-Correlation-Id` en venta-service:

- Si llega en la request, se conserva.
- Si no llega, se genera un UUID.
- Se agrega al MDC como `correlationId`.
- Se devuelve en la respuesta HTTP.
- Se propaga en clientes Feign desde venta-service.

Tambien se agrego propagacion ligera de `X-Correlation-Id` en interceptores Feign existentes de:

- auth-service
- catalogo-service
- tienda-service
- inventario-service
- delivery-service
- venta-service

### 4. Logs operativos enriquecidos

Se ajustaron logs de compensaciones para incluir informacion operativa relevante cuando aplica:

- `correlationId`
- `operacionId`
- `ventaId`
- `lineaId`
- `productoId`
- `tiendaId`
- intento de compensacion
- mensaje de error

### 5. Endpoints administrativos nuevos

Endpoints protegidos agregados en venta-service:

- `GET /api/ventas/operaciones/estado`
- `POST /api/ventas/compensaciones-pendientes/reintentar-elegibles`

Permisos:

- `ROLE_ADMIN`
- `ROLE_ADMIN_TIENDA`

Se mantienen protegidos los endpoints ya existentes:

- `GET /api/ventas/compensaciones-pendientes`
- `POST /api/ventas/compensaciones-pendientes/{id}/reintentar`

No se abrieron endpoints publicos nuevos.

## Archivos modificados

### venta-service

- `services/venta-service/src/main/java/com/libwill/ventas/config/CorrelationIdFilter.java`
- `services/venta-service/src/main/java/com/libwill/ventas/config/FeignAuthPropagationConfig.java`
- `services/venta-service/src/main/java/com/libwill/ventas/config/FeignAuthRelayConfig.java`
- `services/venta-service/src/main/java/com/libwill/ventas/config/SecurityConfig.java`
- `services/venta-service/src/main/java/com/libwill/ventas/controller/VentaController.java`
- `services/venta-service/src/main/java/com/libwill/ventas/dto/EstadoOperativoVentaResponse.java`
- `services/venta-service/src/main/java/com/libwill/ventas/dto/ReintentoCompensacionesResponse.java`
- `services/venta-service/src/main/java/com/libwill/ventas/repository/CompensacionPendienteRepository.java`
- `services/venta-service/src/main/java/com/libwill/ventas/repository/VentaRepository.java`
- `services/venta-service/src/main/java/com/libwill/ventas/service/CompensacionPendienteScheduler.java`
- `services/venta-service/src/main/java/com/libwill/ventas/service/VentaOperationalMetrics.java`
- `services/venta-service/src/main/java/com/libwill/ventas/service/VentaService.java`
- `services/venta-service/src/test/java/com/libwill/ventas/service/CompensacionPendienteSchedulerTest.java`
- `services/venta-service/src/test/java/com/libwill/ventas/service/VentaOperationalMetricsTest.java`
- `services/venta-service/src/test/java/com/libwill/ventas/service/VentaServiceTest.java`

### Otros servicios con propagacion Feign de correlationId

- `services/auth-service/src/main/java/com/libwill/auth/config/FeignAuthPropagationConfig.java`
- `services/catalogo-service/src/main/java/com/libwill/catalogo/config/FeignAuthPropagationConfig.java`
- `services/tienda-service/src/main/java/com/libwill/tienda/config/FeignAuthPropagationConfig.java`
- `services/inventario-service/src/main/java/com/libwill/inventario/config/FeignInternalApiKeyConfig.java`
- `services/delivery-service/src/main/java/com/libwill/delivery/config/FeignRelayConfig.java`

### Configuracion

- `infra/config-repo/venta-service-dev.yml`
- `infra/config-repo/venta-service-prod.yml`

## Como ver metricas en Prometheus/Grafana

### Prometheus directo

En DEV, si `libwill.security.actuator-prometheus-public=true`, consultar:

```http
GET http://localhost:8087/actuator/prometheus
```

Por Gateway DEV, si la ruta/flag de actuator esta permitido segun FASE 1:

```http
GET {{base_url}}/actuator/prometheus
```

Buscar metricas con nombres como:

```promql
libwill_compensaciones_pendientes
libwill_compensaciones_exitosas_total
libwill_compensaciones_fallidas_total
libwill_circuitbreakers_abiertos
libwill_feign_retries_total
libwill_ventas_fallidas_total
libwill_reservas_expiradas_total
```

### Consultas PromQL sugeridas

Compensaciones pendientes actuales:

```promql
libwill_compensaciones_pendientes
```

Tasa de compensaciones fallidas en 5 minutos:

```promql
rate(libwill_compensaciones_fallidas_total[5m])
```

Circuit breakers abiertos:

```promql
libwill_circuitbreakers_abiertos
```

Retries Feign por minuto:

```promql
rate(libwill_feign_retries_total[1m])
```

Reservas expiradas por hora:

```promql
increase(libwill_reservas_expiradas_total[1h])
```

### Grafana

Crear paneles con datasource Prometheus:

- Stat: `libwill_compensaciones_pendientes`
- Time series: `rate(libwill_compensaciones_fallidas_total[5m])`
- Time series: `rate(libwill_compensaciones_exitosas_total[5m])`
- Stat/alert: `libwill_circuitbreakers_abiertos > 0`
- Time series: `rate(libwill_feign_retries_total[1m])`
- Stat: `libwill_ventas_fallidas`
- Time series: `increase(libwill_reservas_expiradas_total[1h])`

Alertas recomendadas:

- Compensaciones pendientes mayor a 0 por mas de 15 minutos.
- Compensaciones fallidas con tasa mayor a 0 durante 10 minutos.
- Circuit breakers abiertos mayor a 0.
- Retries Feign sostenidos por encima del baseline normal.

## Como probar endpoints administrativos

Variables Postman existentes de FASE 1.5/2 se mantienen.

Con `token_admin` o `token_admin_tienda`:

```http
GET {{base_url}}/api/ventas/operaciones/estado
```

Debe devolver resumen operativo:

```json
{
  "compensacionesPendientes": 0,
  "compensacionesResueltas": 0,
  "ventasFallidas": 0,
  "ventasEnCompensacionPendiente": 0,
  "reservasExpiradas": 0,
  "circuitBreakersAbiertos": 0,
  "timestamp": "2026-06-28T17:00:00"
}
```

Reintentar compensaciones elegibles:

```http
POST {{base_url}}/api/ventas/compensaciones-pendientes/reintentar-elegibles
```

Respuesta esperada:

```json
{
  "candidatas": 0,
  "reintentadas": 0,
  "resueltas": 0,
  "fallidas": 0,
  "omitidasPorBackoff": 0,
  "omitidasPorMaxIntentos": 0
}
```

Con `token_cliente`, `token_vendedor` o sin token debe responder 401/403 segun el caso.

## Tests ejecutados

Comando ejecutado:

```powershell
$modules=@('services\auth-service','services\catalogo-service','services\tienda-service','services\inventario-service','services\delivery-service','services\venta-service'); foreach($module in $modules){ Write-Output "== TEST $module =="; Push-Location $module; mvn -q test; $code=$LASTEXITCODE; Pop-Location; if($code -ne 0){ exit $code } }
```

Resultado consolidado:

- Total: 156 tests OK.
- Failures: 0.
- Errors: 0.

Suites nuevas o relevantes:

- `CompensacionPendienteSchedulerTest`: 3 tests OK.
- `VentaOperationalMetricsTest`: 1 test OK.
- `VentaServiceTest`: 39 tests OK.
- `InventarioConcurrencyIntegrationTest`: 3 tests OK.

Warnings observados:

- Config Server opcional no levantado durante tests.
- Clientes de auditoria/delivery no disponibles en ciertos tests unitarios/controlados.

No fueron errores de build.

## Riesgos pendientes

- El scheduler reintenta compensaciones con backoff, pero no crea una cola persistente avanzada ni dead-letter queue por restriccion explicita de no usar Kafka/RabbitMQ.
- El estado `PENDIENTE` se mantiene para compensaciones que superan maximos de intento; quedan visibles para operacion/admin y no se auto-marcan como descartadas.
- Los logs usan MDC en venta-service; otros servicios propagan `X-Correlation-Id`, pero no todos tienen filtro propio para generar/inyectar MDC localmente.
- Conviene validar en runtime DEV con Prometheus/Grafana levantado para revisar nombres exactos con sufijos de Micrometer segun el scrape real.

## Recomendacion siguiente

FASE 4 puede enfocarse en pruebas runtime de observabilidad, dashboards/alertas definitivas y estrategia de recuperacion operativa mas madura, manteniendo la restriccion de no introducir Kafka/RabbitMQ hasta aprobacion explicita.
