# Avance Parte 5 - venta-service

## Responsabilidad

`venta-service` registra ventas fisicas y online, calcula importes, conserva snapshots de
productos y opera stock en `inventario-service` usando `operacionId + lineaId`. El cliente
es opcional. La anulacion repone stock o libera reserva segun el estado de la venta.

## Modelo actual

- `VentaItem.productoId` identifica el producto vendido.
- `VentaItem.lineaId` conserva cada linea de venta; los productos repetidos no se
  consolidan.
- `VentaItem.nombreProductoSnapshot` conserva el nombre al momento de la venta.
- `Venta.operacionId` identifica idempotentemente la venta.
- `Venta.tiendaId` es obligatorio y `terminalId` es opcional.
- `canalVenta=FISICA` queda `CONFIRMADA/PAGADO` y descuenta stock.
- `canalVenta=ONLINE` queda `PENDIENTE_PAGO/PENDIENTE` y reserva stock por 1 hora.
- Si una venta ya esta `ANULADA`, una segunda anulacion devuelve la venta sin reponer stock
  otra vez.
- `CatalogoProductosClient` consulta `GET /api/productos/{id}`.
- `InventarioClient` consulta `GET /api/inventario/tiendas/{tiendaId}/productos/{productoId}/stock`.
- `ClienteClient` consulta clientes en `auth-service` solo cuando existe `clienteId`.

El cliente Feign descubre el Catalogo mediante el nombre definitivo `catalogo-service`.

## Endpoints

- `POST /api/ventas`
- `GET /api/ventas`
- `GET /api/ventas/{id}`
- `GET /api/ventas/{id}/detalle`
- `PATCH /api/ventas/{id}/anular`
- `PATCH /api/ventas/{id}/confirmar-pago`
- `PATCH /api/ventas/{id}/expirar-reserva`
- `POST /api/ventas/expirar-reservas-vencidas`

## Persistencia

- Base DEV: `db_venta`.
- Flyway administra las migraciones.
- Hibernate usa `ddl-auto: validate`.
- `V3__migrate_venta_items_to_producto.sql` conserva los items existentes y renombra sus
  columnas al dominio Producto.
- `V4__add_tienda_terminal_to_ventas.sql` agrega tienda y terminal.
- `V5__add_operacion_id_to_ventas.sql` agrega `operacion_id` unico.
- `V6__add_anulacion_fields_to_ventas.sql` agrega fecha y motivo de anulacion.
- `V7__add_linea_to_venta_items.sql` agrega `linea_id` a los items.
- `V8__add_canal_pago_to_ventas.sql` agrega canal, estado de pago y fechas de pago/reserva.

## Ejemplo sin cliente

```json
{
  "operacionId": "11111111-1111-1111-1111-111111111111",
  "canalVenta": "FISICA",
  "tiendaId": 1,
  "terminalId": 1,
  "metodoPago": "EFECTIVO",
  "observacion": "Venta rapida",
  "items": [
    {
      "lineaId": "L1",
      "productoId": 2,
      "cantidad": 1
    }
  ]
}
```

## Ejemplo con cliente

```json
{
  "operacionId": "22222222-2222-2222-2222-222222222222",
  "canalVenta": "ONLINE",
  "tiendaId": 1,
  "terminalId": 1,
  "clienteId": 1,
  "metodoPago": "TARJETA",
  "observacion": "Venta con cliente",
  "items": [
    {
      "lineaId": "L1",
      "productoId": 2,
      "cantidad": 2
    }
  ]
}
```

## Pendientes

- Integrar pasarela real de pagos.
- Reemplazar expiracion local por eventos/job distribuido si hay varias instancias.
- Implementar saga/eventos para compensacion asincrona.
- Separar facturacion cuando exista integracion fiscal real.
