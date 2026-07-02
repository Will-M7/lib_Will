# Riesgos y deuda tecnica backend

| Prioridad | Problema | Servicio afectado | Impacto | Evidencia | Recomendacion | Esfuerzo | Antes de produccion |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Alto | Acoplamiento sincrono Feign | venta-service | Cascada de fallos | Multiples Feign clients | Migrar a eventos/outbox broker | Alto | Si |
| Alto | Outbox sin broker real | venta-service | Eventos solo se marcan procesados | OutboxScheduler interno | Kafka/RabbitMQ futuro | Medio | Antes de gran escala |
| Alto | Configs legadas | config-repo | Confusion operativa | pago-ms/orden-ms/producto | Marcar legado o retirar controladamente | Bajo | Antes de produccion |
| Medio | Swagger/Prometheus DEV publicos | gateway/servicios | Exposicion si flag mal configurado | security flags | Tests de perfil prod | Bajo | Si |
| Medio | Cliente con rol repartidor no compra | auth/venta | Confusion UX si se mezclan roles | Regla en VentaService | Separar cuentas o UX clara | Medio | No bloqueante |
| Medio | Auditoria no bloqueante | todos/auditoria | Perdida de trazas si auditoria cae | AuditoriaClientService warnings | Outbox auditoria | Medio | Antes de auditoria legal |
| Medio | Sin tracing distribuido completo | todos | Diagnostico dificil | correlationId parcial | OpenTelemetry | Medio | Antes de produccion |
| Bajo | Flyway/MySQL version warning | servicios DB | Compatibilidad futura | Flyway advierte MySQL 8.4 | Actualizar Flyway cuando corresponda | Bajo | No urgente |

## Hallazgos clave
- No hay riesgos criticos abiertos tras FASE 5 para DEV.
- Para produccion, los mayores riesgos son asincronia, observabilidad distribuida y configuracion segura.
