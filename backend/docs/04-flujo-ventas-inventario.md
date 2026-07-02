# Flujo futuro de Ventas e Inventario

Este documento define el flujo objetivo. No describe una transaccion distribuida XA. La
consistencia se resolvera mediante una saga orquestada, operaciones idempotentes y
reconciliacion.

## Flujo de confirmacion

1. Venta genera o recibe un `operacionId` UUID.
2. Venta guarda la cabecera y sus items con estado `PENDIENTE_STOCK`.
3. Venta valida que cada `productoId` exista y este activo en Catalogo.
4. Venta valida que `tiendaId` y `terminalId` sean validos en Tiendas.
5. Venta solicita a Inventario el descuento del lote completo, enviando `operacionId`,
   `tiendaId` y todos los items.
6. Inventario descuenta atomica y concurrentemente por `productoId + tiendaId`.
7. Si Inventario confirma el lote completo, Venta cambia a `CONFIRMADA`.
8. Si la validacion o el descuento falla antes de modificar stock, Venta cambia a
   `FALLIDA`.
9. Si Inventario desconto pero Venta no pudo completar su confirmacion, Venta queda en
   `COMPENSACION_PENDIENTE`.
10. Un proceso de reconciliacion reintenta la confirmacion o solicita la compensacion usando
    el mismo `operacionId`.

## Reglas de Inventario

- El descuento debe aceptar el lote completo, no una llamada independiente por item.
- `operacionId` debe ser unico e idempotente.
- Repetir una solicitud ya confirmada debe devolver su resultado anterior sin volver a
  descontar.
- El lote se confirma completo o no modifica ninguna fila.
- La disponibilidad se calcula por producto y tienda.
- El control concurrente debe usar versionado, bloqueo o actualizacion atomica condicionada.

## Anulacion

Al anular una venta confirmada:

1. Ventas genera una operacion de compensacion vinculada a la venta.
2. Inventario repone el lote completo de forma idempotente.
3. Solo despues de confirmar la reposicion, la venta cambia a `ANULADA`.
4. Si la reposicion no puede confirmarse, queda en `COMPENSACION_PENDIENTE`.

Una repeticion de la anulacion nunca debe duplicar la reposicion.

## Tiendas offline

Una tienda offline puede aplicar la politica local autorizada para venta presencial, pero no
participa en disponibilidad online. La tienda vuelve a ofrecer stock a la web solo cuando
esta online y su sincronizacion fue confirmada.

