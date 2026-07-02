# Prompts Codex mejoras backend

## Mejorar seguridad
```text
Revisa y mejora la seguridad backend LibWill. No modifiques frontend. Endurece Gateway, servicios, roles, endpoints internos, Swagger/Actuator PROD, secretos por ambiente y agrega tests por rol sin romper Postman.
```

## Mejorar observabilidad
```text
Agrega observabilidad profesional al backend LibWill: logs JSON, correlationId completo, OpenTelemetry, metricas por dominio, dashboards Prometheus/Grafana y alertas. No agregar Kafka/RabbitMQ.
```

## Mejorar manejo de errores
```text
Estandariza errores ApiError en todos los servicios LibWill, revisa GlobalExceptionHandler, codigos HTTP, mensajes, validaciones y pruebas por endpoint critico.
```

## Mejorar transacciones/saga
```text
Fortalece la saga de venta online LibWill: idempotencia, compensaciones, estados, reintentos, backoff, tests de fallo parcial y documentacion. No usar broker todavia.
```

## Implementar eventos
```text
Evoluciona Outbox LibWill a eventos asincronos con broker, consumidores idempotentes, DLQ, versionado de payloads, metricas y tests. Mantener compatibilidad de flujos actuales.
```

## Mejorar auditoria
```text
Haz auditoria LibWill mas robusta: eventos criticos por outbox, busqueda avanzada, retencion, correlacion con operacionId/correlationId y dashboards.
```

## Fortalecer inventario
```text
Fortalece inventario LibWill contra sobreventa: locks optimistas/pesimistas segun convenga, pruebas de concurrencia, idempotencia, stock reservado, stock bajo y compensaciones.
```

## Preparar produccion
```text
Prepara backend LibWill para produccion: perfiles prod seguros, variables de entorno, Docker/compose, health readiness/liveness, backups, restore, migraciones y checklist de despliegue.
```

## Mejorar delivery
```text
Mejora delivery LibWill: estados, asignacion de repartidor, reintentos de activacion, trazabilidad, reglas por rol y pruebas E2E sin cambiar frontend.
```

## Mejorar pagos
```text
Fortalece pagos LibWill: validaciones de voucher, aprobacion/rechazo, conciliacion futura, idempotencia, seguridad por vendedor asignado y auditoria.
```

## Mejorar comprobantes
```text
Fortalece comprobantes LibWill: series/correlativos, anulacion, representacion PDF, auditoria, idempotencia y preparacion SUNAT futura.
```

## Hallazgos clave
- Los prompts estan listos para pegar en Codex.
- Cada prompt mantiene restricciones de backend y compatibilidad.
