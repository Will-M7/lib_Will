# Resumen para exposicion backend

## Que es LibWill
LibWill es un sistema distribuido para una libreria/papeleria con varias tiendas. Permite vender en tienda fisica y online, controlar inventario por tienda, registrar pagos, emitir comprobantes, gestionar delivery, auditar operaciones y monitorear el sistema.

## Que hace el backend
El backend recibe solicitudes por Gateway, autentica usuarios con JWT, consulta productos, controla stock, registra ventas, pagos, comprobantes, delivery y auditoria.

## Por que microservicios
Porque cada dominio puede crecer por separado: autenticacion, catalogo, tienda, inventario, ventas, auditoria y delivery. Esto permite escalar, mantener y desplegar partes del sistema de forma independiente.

## Microservicios
- config-server: configuracion.
- registry-server: descubrimiento.
- gateway: entrada.
- auth-service: usuarios/JWT/roles/clientes.
- catalogo-service: productos/categorias.
- tienda-service: tiendas/terminales.
- inventario-service: stock.
- venta-service: ventas/pagos/comprobantes/outbox.
- auditoria-service: trazabilidad.
- delivery-service: entregas/repartidores.

## Como se comunican
El usuario entra por Gateway. Los servicios se encuentran por Eureka. `venta-service` llama a otros servicios por Feign cuando necesita validar cliente, tienda, producto, inventario o delivery.

## Quien orquesta
`venta-service` orquesta la venta fisica y online. `delivery-service` orquesta la entrega despues de que venta/pago lo habilitan.

## Venta online
Cliente crea venta, se reserva stock, queda pendiente de pago, sube voucher, vendedor asignado aprueba, se confirma reserva, se genera comprobante y se activa delivery si corresponde.

## Venta fisica
Vendedor crea venta desde tienda/terminal, se valida alcance, se descuenta stock, se confirma venta y se genera comprobante.

## Seguridad
Auth genera JWT con roles y claims. Gateway y servicios validan token. Los roles controlan que admin, vendedor, cliente y repartidor solo hagan lo permitido.

## Evitar vender sin stock
Inventario maneja stock disponible/reservado por tienda. Ventas online reservan stock; ventas fisicas descuentan stock. Operaciones usan idempotencia.

## Auditoria y monitoreo
Los servicios envian eventos a auditoria. Prometheus/Grafana/Loki permiten monitorear health, metricas, logs, compensaciones y outbox.

## Preparacion para crecer
El backend esta preparado para crecer, pero a futuro debe incorporar broker de eventos, tracing distribuido, seguridad avanzada y despliegue productivo.

## Hallazgos clave
- LibWill tiene arquitectura de microservicios real.
- La venta online es el flujo mas completo.
- El sistema ya incluye patrones empresariales como compensaciones, idempotencia y outbox.
