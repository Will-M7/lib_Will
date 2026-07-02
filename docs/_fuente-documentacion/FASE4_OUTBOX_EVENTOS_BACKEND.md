# FASE 4 - Outbox y eventos de dominio backend LibWill

Fecha: 2026-06-28
Proyecto: D:\Aplicaciones_distribuidas\LibWill-Microservicios
Alcance: backend, empezando por venta-service. No se implemento Kafka/RabbitMQ, no se modifico frontend y no se separaron pago-service ni comprobante-service.

## Resultado final

APTO para pasar a FASE 5.

FASE 4 incorpora un outbox transaccional interno en venta-service para preparar una futura arquitectura asincrona. El procesamiento actual es interno y marca eventos como PROCESADO sin broker externo.

## Cambios realizados

### 1. Outbox interno en venta-service

Se agrego entidad `OutboxEvent` con estados:

- `PENDIENTE`
- `PROCESADO`
- `FALLIDO`

Campos principales:

- `eventId`
- `aggregateType`
- `aggregateId`
- `eventType`
- `payload`
- `status`
- `attempts`
- `errorMessage`
- `createdAt`
- `processedAt`

### 2. Migracion Flyway

Se agrego:

- `V16__add_outbox_events.sql`

Crea tabla `outbox_events` con indices por estado/fecha y agregado.

### 3. Eventos de dominio registrados

Eventos implementados:

- `VENTA_CREADA`
- `VENTA_CONFIRMADA`
- `PAGO_APROBADO`
- `COMPROBANTE_GENERADO`
- `DELIVERY_ACTIVADO`
- `COMPENSACION_PENDIENTE`
- `COMPENSACION_RESUELTA`

Los eventos se registran en puntos ya existentes del flujo para no cambiar contratos funcionales.

### 4. Servicio y repositorio Outbox

Se agregaron:

- `OutboxEventRepository`
- `OutboxService`

Funciones principales:

- Registrar eventos pendientes.
- Listar eventos outbox.
- Procesar pendientes internamente.
- Marcar pendientes como `PROCESADO` sin publicar a broker externo.

### 5. Scheduler interno

Se agrego `OutboxScheduler` con ShedLock:

- Procesa eventos `PENDIENTE`.
- Los marca como `PROCESADO`.
- No usa Kafka/RabbitMQ.
- Configurable por ambiente.

Configuracion DEV:

```yaml
libwill:
  ventas:
    outbox:
      scheduler-enabled: true
      fixed-delay-ms: 60000
      initial-delay-ms: 30000
      lock-at-most-for: PT5M
      lock-at-least-for: PT5S
```

En PROD queda parametrizado por variables `OUTBOX_*`.

### 6. Endpoint administrativo protegido

Endpoints nuevos:

- `GET /api/ventas/outbox`
- `POST /api/ventas/outbox/procesar-pendientes`

Roles permitidos:

- `ROLE_ADMIN`
- `ROLE_ADMIN_TIENDA`

No se abrieron endpoints publicos nuevos.

### 7. Metricas Micrometer nuevas

Metricas agregadas:

- `libwill_outbox_eventos_registrados_total`
- `libwill_outbox_eventos_procesados_total`
- `libwill_outbox_eventos_fallidos_total`
- `libwill_outbox_eventos_pendientes`
- `libwill_outbox_eventos_procesados`
- `libwill_outbox_eventos_fallidos`

Se exponen por `/actuator/prometheus` cuando esta habilitado segun configuracion de FASE 1/3.

## Archivos modificados

### Nuevos archivos

- `services/venta-service/src/main/java/com/libwill/ventas/entity/OutboxEvent.java`
- `services/venta-service/src/main/java/com/libwill/ventas/entity/OutboxStatus.java`
- `services/venta-service/src/main/java/com/libwill/ventas/dto/OutboxEventResponse.java`
- `services/venta-service/src/main/java/com/libwill/ventas/dto/OutboxProcessResponse.java`
- `services/venta-service/src/main/java/com/libwill/ventas/repository/OutboxEventRepository.java`
- `services/venta-service/src/main/java/com/libwill/ventas/service/OutboxService.java`
- `services/venta-service/src/main/java/com/libwill/ventas/service/OutboxMetrics.java`
- `services/venta-service/src/main/java/com/libwill/ventas/service/OutboxScheduler.java`
- `services/venta-service/src/main/java/com/libwill/ventas/service/DomainEventPayload.java`
- `services/venta-service/src/main/java/com/libwill/ventas/controller/OutboxController.java`
- `services/venta-service/src/main/resources/db/migration/V16__add_outbox_events.sql`
- `services/venta-service/src/test/java/com/libwill/ventas/service/OutboxServiceTest.java`
- `services/venta-service/src/test/java/com/libwill/ventas/service/OutboxSchedulerTest.java`
- `services/venta-service/src/test/java/com/libwill/ventas/service/OutboxMetricsTest.java`

### Archivos actualizados

- `services/venta-service/src/main/java/com/libwill/ventas/config/SecurityConfig.java`
- `services/venta-service/src/main/java/com/libwill/ventas/service/VentaService.java`
- `services/venta-service/src/main/java/com/libwill/ventas/service/PagoService.java`
- `services/venta-service/src/main/java/com/libwill/ventas/service/ComprobanteService.java`
- `services/venta-service/src/main/java/com/libwill/ventas/service/DeliveryIntegrationService.java`
- `infra/config-repo/venta-service-dev.yml`
- `infra/config-repo/venta-service-prod.yml`
- `services/venta-service/src/test/java/com/libwill/ventas/service/VentaServiceTest.java`
- `services/venta-service/src/test/java/com/libwill/ventas/service/PagoServiceTest.java`
- `services/venta-service/src/test/java/com/libwill/ventas/service/ComprobanteServiceTest.java`
- `services/venta-service/src/test/java/com/libwill/ventas/service/DeliveryIntegrationServiceTest.java`

## Como probar en Postman

Con `token_admin` o `token_admin_tienda`:

```http
GET {{base_url}}/api/ventas/outbox?page=0&size=20
```

Procesar pendientes manualmente:

```http
POST {{base_url}}/api/ventas/outbox/procesar-pendientes
```

Respuesta esperada:

```json
{
  "pendientes": 1,
  "procesados": 1,
  "fallidos": 0
}
```

Con `token_cliente`, `token_vendedor` o sin token debe responder 401/403 segun el caso.

## Como ver metricas en Prometheus/Grafana

Prometheus DEV directo:

```http
GET http://localhost:8087/actuator/prometheus
```

Consultas PromQL sugeridas:

```promql
libwill_outbox_eventos_pendientes
rate(libwill_outbox_eventos_registrados_total[5m])
rate(libwill_outbox_eventos_procesados_total[5m])
rate(libwill_outbox_eventos_fallidos_total[5m])
libwill_outbox_eventos_fallidos
```

Paneles Grafana sugeridos:

- Stat: eventos pendientes.
- Time series: tasa de eventos registrados.
- Time series: tasa de eventos procesados.
- Alert: eventos fallidos mayor a 0.
- Alert: eventos pendientes mayor a 0 durante mas de 15 minutos.

## Tests ejecutados

Comando ejecutado:

```powershell
Push-Location services\venta-service; mvn -q test; $code=$LASTEXITCODE; Pop-Location; exit $code
```

Resultado:

- `venta-service`: 92 tests OK.
- Failures: 0.
- Errors: 0.

Suites relevantes:

- `OutboxServiceTest`: 2 tests OK.
- `OutboxSchedulerTest`: 3 tests OK.
- `OutboxMetricsTest`: 1 test OK.
- `VentaServiceTest`: 39 tests OK.
- `PagoServiceTest`: 15 tests OK.
- `ComprobanteServiceTest`: 10 tests OK.
- `DeliveryIntegrationServiceTest`: 3 tests OK.

## Riesgos pendientes

- El outbox aun no publica a un broker real. Solo prepara el modelo y marca eventos como procesados internamente.
- No existe aun consumidor externo ni contratos versionados de eventos.
- `payload` es JSON simple interno; FASE futura deberia definir schema/version de evento.
- Eventos `FALLIDO` solo ocurririan ante errores del procesamiento interno actual; no hay reintento sofisticado ni dead-letter queue.
- Antes de introducir Kafka/RabbitMQ, se recomienda validar volumen, ordenamiento por agregado e idempotencia de consumidores.

## Recomendacion siguiente

FASE 5 puede enfocarse en versionado de contratos de eventos, trazabilidad runtime del outbox y preparacion de consumidores idempotentes, manteniendo la restriccion de no activar Kafka/RabbitMQ hasta aprobacion explicita.
