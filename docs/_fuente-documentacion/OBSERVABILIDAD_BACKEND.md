# Observabilidad backend

## Componentes
- Actuator en servicios.
- Prometheus para scraping.
- Grafana para dashboards.
- Loki/Promtail para logs.
- CorrelationId propagado en Gateway/Feign principalmente en `venta-service`.

## Configuracion observability detectada
- `observability/prometheus/prometheus.yml`
- `observability/prometheus/prometheus-dev.yml`
- `observability/docker-compose.yml`
- `observability/docker-compose-dev.yml`
- `observability/loki/config.yml`
- `observability/promtail/config.yml`
- `observability/grafana/provisioning/datasources/datasources.yml`

## Actuator
Servicios exponen health/info/prometheus y en algunos casos circuitbreakers/circuitbreakerevents.

## Metricas operativas importantes
- Outbox: `libwill_outbox_eventos_pendientes`, `libwill_outbox_eventos_procesados`, `libwill_outbox_eventos_fallidos`.
- Compensaciones: `libwill_compensaciones_pendientes`, `libwill_compensaciones_exitosas_total`, `libwill_compensaciones_fallidas_total`.
- Ventas: `libwill_ventas_fallidas_total`.
- Reservas: `libwill_reservas_expiradas_total`.
- Resilience4j: `resilience4j_circuitbreaker_state`, `resilience4j_retry_calls`.

## Logs utiles
- Errores de Feign y compensacion en `venta-service`.
- Rechazos de seguridad.
- Eventos de aprobacion/rechazo de pagos.
- Activacion/cancelacion de delivery.
- Fallos de auditoria no bloqueantes.

## Dashboards recomendados
- Salud por servicio.
- Latencia y errores HTTP por servicio.
- Ventas por canal y estado.
- Pagos pendientes/en revision/aprobados.
- Stock bajo y movimientos por tienda.
- Compensaciones pendientes.
- Outbox pendiente/fallido.
- Circuit breakers abiertos.
- Delivery por estado.

## Falta para observabilidad empresarial
- OpenTelemetry/tracing distribuido.
- Alertas formales por SLA.
- Logs estructurados JSON uniformes.
- Dashboards por tienda/canal.
- Retencion y politicas de Loki/Prometheus.

## Hallazgos clave
- Ya existe base completa Prometheus/Grafana/Loki.
- Las metricas custom de FASE 3/4 cubren riesgos operativos reales.
- El siguiente salto es trazabilidad distribuida completa.
