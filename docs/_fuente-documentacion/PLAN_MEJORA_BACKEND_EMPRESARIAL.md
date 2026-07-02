# Plan mejora backend empresarial

## FASE 1: Correcciones obligatorias antes de cerrar backend
- Seguridad Gateway/servicios, Swagger/Actuator PROD, internal API key, secretos por ambiente.
- Prompt: "Endurece seguridad Gateway/servicios LibWill sin romper Postman, protege Swagger/Actuator PROD e internal endpoints."

## FASE 2: Robustez empresarial
- ApiError comun, Feign timeout/retry/circuit breaker, idempotencia, compensaciones, concurrencia inventario/venta.
- Prompt: "Implementa robustez core con ApiError, Resilience4j, idempotencia y compensaciones sin Kafka/RabbitMQ."

## FASE 3: Escalabilidad y eventos
- Evolucionar Outbox a publicacion real, consumidores idempotentes, DLQ, versionado de eventos.
- Prompt: "Implementa publicacion Outbox con broker y consumidores idempotentes manteniendo contratos actuales."

## FASE 4: Seguridad avanzada
- Rate limiting, rotacion secretos, refresh tokens si aplica, auditoria de permisos, tests por rol.
- Prompt: "Fortalece seguridad avanzada LibWill con matriz de permisos, rate limiting y rotacion de secretos."

## FASE 5: Observabilidad profesional
- OpenTelemetry, dashboards Grafana por dominio, alertas, logs JSON.
- Prompt: "Agrega tracing distribuido OpenTelemetry y dashboards/alertas operativas para LibWill backend."

## FASE 6: Preparacion para produccion
- Docker Compose/Helm, perfiles prod, backups, restore drills, health readiness/liveness.
- Prompt: "Prepara LibWill backend para produccion con perfiles seguros, health checks, backups y despliegue reproducible."

## FASE 7: Futuro SUNAT, pagos reales y operacion multitienda avanzada
- Integracion SUNAT, pasarelas reales, conciliacion, facturacion electronica, reposicion automatica.
- Prompt: "Diseña integracion SUNAT/pagos reales para LibWill con conciliacion, comprobantes electronicos y auditoria."

## Hallazgos clave
- FASE 1-5 ya fueron implementadas/validadas en este backend.
- El proximo salto empresarial real es broker/eventos, trazas distribuidas y produccion segura.
