# Flujo completo del sistema

## A. Login
1. Usuario llama `POST /api/auth/login` por Gateway.
2. Gateway enruta a `auth-service`.
3. `AuthService` autentica contra usuarios y roles.
4. `JwtService` genera JWT con claims: `sub`, `roles`, `usuarioId`, `clienteId` si aplica, `tiendaIds` si aplica.
5. Gateway y servicios de dominio validan JWT con el mismo secreto/issuer.

## B. Catalogo
1. Cliente consulta `GET /api/productos/publicos`.
2. Gateway enruta a `catalogo-service`.
3. `ProductoService` filtra productos activos y visibles web.
4. Productos pertenecen a categorias.
5. Productos inactivos o no visibles web no deben aparecer al comprador online.

## C. Inventario
1. Stock se maneja por producto y tienda en `StockProducto`.
2. Campos clave: disponible, reservado, minimo, activo.
3. `inventario-service` expone reserva, confirmacion, liberacion, descuento y reposicion.
4. Movimientos quedan en `MovimientoInventario` con tipo e `operacionId`.
5. Concurrencia: existe prueba `InventarioConcurrencyIntegrationTest` y excepcion `StockConcurrencyException`.
6. Idempotencia: `operacionId` en movimientos evita repetir operaciones criticas.

## D. Venta online
```mermaid
sequenceDiagram
    actor C as Cliente
    participant GW as Gateway
    participant V as venta-service
    participant A as auth-service
    participant T as tienda-service
    participant CATA as catalogo-service
    participant I as inventario-service
    participant AUD as auditoria-service
    C->>GW: POST /api/ventas
    GW->>V: JWT CLIENTE
    V->>A: validar cliente
    V->>T: validar tienda online
    V->>CATA: validar producto visibleWeb
    V->>I: reservar stock
    V->>V: crear venta PENDIENTE_PAGO
    V->>AUD: evento venta
```

Despues:
1. Cliente registra pago `POST /api/pagos/ventas/{ventaId}`.
2. Cliente sube voucher `POST /api/pagos/{pagoId}/comprobante`.
3. Vendedor asignado aprueba o rechaza.
4. Al aprobar: venta pasa a `CONFIRMADA/PAGADO`, inventario confirma reserva, se puede generar comprobante y activar delivery si existia solicitud pendiente.
5. Se registran eventos de auditoria y outbox.

## E. Venta fisica/POS
1. Vendedor autenticado llama `POST /api/ventas`.
2. `venta-service` valida `ROLE_VENDEDOR`, `tiendaIds`, tienda y terminal.
3. Valida productos.
4. Descuenta inventario directamente.
5. Venta queda confirmada/pagada segun metodo.
6. Genera comprobante si corresponde.
7. Audita la operacion.

## F. Pago
Metodos detectados en `MetodoPago`: `EFECTIVO`, `YAPE`, `PLIN`, `TARJETA`, `TRANSFERENCIA`, `DEPOSITO`, `TARJETA_MANUAL`.

Estados detectados en `EstadoPago`: PENDIENTE, EN_REVISION, APROBADO, RECHAZADO, ANULADO, PAGADO, FALLIDO, EXPIRADO.

Voucher:
- Requerido para revision manual en flujos online no inmediatos.
- Al subir comprobante, pago pasa a `EN_REVISION`.
- Solo vendedor asignado puede aprobar/rechazar.

## G. Comprobante
Tipos: `TICKET`, `BOLETA`, `FACTURA`.
Estados: GENERADO, ANULADO.

Usa series/correlativos en `SerieComprobante`. `ComprobanteService` genera representacion interna y permite anulacion.

## H. Auditoria
Servicios envian eventos a `auditoria-service` via Feign. Guarda servicio origen, accion, entidad, usuario, roles, tienda, terminal, cliente, operacion, canal, IP, estados, resultado, detalle y error.

## I. Delivery
1. Cliente cotiza `POST /api/delivery/ventas/{ventaId}/cotizar`.
2. Cliente solicita `POST /api/delivery/ventas/{ventaId}/solicitar`.
3. Si solicitud existe antes de aprobacion, al aprobar pago `venta-service` activa delivery internamente.
4. Estados de delivery: PENDIENTE_CREACION, PENDIENTE_APROBACION_PAGO, BUSCANDO_REPARTIDOR, ASIGNADO, REPARTIDOR_EN_TIENDA, RECOGIDO, EN_CAMINO, ENTREGADO, CANCELADO, FALLIDO, EXPIRADO.
5. Repartidor consulta disponibles, acepta, actualiza ubicacion y cambia estados.

## J. Expiracion de reservas
- `ExpiracionReservasScheduler` en `venta-service`.
- Usa ShedLock.
- Procesa ventas online con reserva vencida.
- Libera stock reservado y cambia estado cuando corresponde.
- Riesgo: si servicio cae, el scheduler no corre hasta que una instancia vuelva; ShedLock evita duplicidad.

## Hallazgos clave
- La venta online esta correctamente orquestada por `venta-service`.
- Inventario mantiene reserva/confirmacion/liberacion, necesario para evitar sobreventa.
- Delivery se activa correctamente cuando existe solicitud pendiente antes de aprobar pago.
- Auditoria cubre trazabilidad transversal.
