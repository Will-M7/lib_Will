# Orquestacion, transacciones y sagas

## Procesos que requieren consistencia distribuida
- Venta online con reserva de inventario.
- Confirmacion de pago con confirmacion de reserva.
- Venta fisica con descuento de stock.
- Pago aprobado con comprobante y delivery.
- Anulacion/rechazo con liberacion o reposicion.

## Como se resuelve actualmente
- Orquestacion sincrona en `venta-service`.
- Transacciones locales por servicio.
- Idempotencia con `operacionId`.
- Compensaciones pendientes en `venta-service`.
- Scheduler de compensaciones con backoff.
- Outbox interno en `venta-service`.

## Saga ligera actual
La saga no esta modelada como framework separado, pero existe una saga orquestada por codigo:
1. Crear venta.
2. Reservar/descontar inventario.
3. Si falla, compensar o registrar compensacion pendiente.
4. Registrar pago.
5. Aprobar/rechazar pago.
6. Confirmar/liberar reserva.
7. Generar comprobante.
8. Activar/cancelar delivery.
9. Auditar y registrar outbox.

## Estados detectados
**Venta:** REGISTRADA, PENDIENTE_PAGO, CONFIRMADA, ENTREGADA, ANULADA, EXPIRADA, FALLIDA, COMPENSACION_PENDIENTE

**Pago:** PENDIENTE, EN_REVISION, APROBADO, RECHAZADO, ANULADO, PAGADO, FALLIDO, EXPIRADO

**Delivery:** PENDIENTE_CREACION, PENDIENTE_APROBACION_PAGO, BUSCANDO_REPARTIDOR, ASIGNADO, REPARTIDOR_EN_TIENDA, RECOGIDO, EN_CAMINO, ENTREGADO, CANCELADO, FALLIDO, EXPIRADO

**Comprobante:** GENERADO, ANULADO

**Compensacion:** PENDIENTE, RESUELTA, FALLIDA

## Riesgos de inconsistencia
- Feign falla despues de crear venta pero antes de reservar stock.
- Pago aprobado pero falla confirmacion de reserva.
- Comprobante falla despues de venta confirmada.
- Delivery no se activa si solicitud llega en orden no esperado.
- Auditoria puede fallar sin bloquear negocio.

## Recomendacion empresarial
- Mantener Outbox como fuente transaccional.
- En Fase futura agregar Kafka/RabbitMQ.
- Consumidores idempotentes por `eventId`/`operacionId`.
- DLQ para eventos fallidos.
- Trazabilidad con correlationId en todos los eventos.
- Dashboard de compensaciones y outbox.

## Hallazgos clave
- Ya existe base solida para saga ligera.
- La consistencia se protege con idempotencia y compensaciones, pero no con transacciones distribuidas.
- Outbox es correcto y debe ser el puente hacia asincronia.
