# Decisiones Tecnicas

## Microservicios

Se eligieron microservicios porque el sistema tiene dominios claros: auth, catalogo, tiendas, inventario, ventas, auditoria y delivery. Esto permite evolucionar cada modulo con menor acoplamiento.

## Base De Datos Por Servicio

Cada servicio tiene su propia base MySQL para evitar acoplamiento directo entre modelos. La comunicacion entre dominios ocurre por APIs, no por joins entre bases.

## JWT

JWT permite autenticar una vez y enviar el token al gateway y servicios protegidos. Los roles y claims permiten aplicar reglas por tipo de usuario y por tiendas asignadas.

## Reserva Y Confirmacion De Stock

La venta online no descuenta stock definitivamente al crear la venta. Primero reserva, luego confirma al aprobar pago o libera al expirar/anular. Esto reduce sobreventa y permite manejar pagos en revision.

## Auditoria

La auditoria registra eventos importantes para trazabilidad. Se usa en modo best-effort para no bloquear una venta o actualizacion si el servicio de auditoria falla temporalmente.

## Outbox Y Compensaciones

`venta-service` incluye outbox y compensaciones para mejorar robustez ante fallos parciales entre servicios, especialmente inventario, venta y delivery.

## Pendientes

- Pagos reales.
- SUNAT/comprobantes electronicos.
- Despliegue productivo.
- HTTPS.
- Gestion avanzada de secretos.
- Hardening de CORS, rate limiting y politicas de seguridad.
