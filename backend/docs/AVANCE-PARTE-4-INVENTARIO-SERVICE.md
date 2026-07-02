# Avance Parte 4 - inventario-service

## Responsabilidad

`inventario-service` administra stock de productos por tienda, ingresos, descuentos,
reservas, liberaciones e historial de movimientos con idempotencia basica.

## Modelo actual

- `StockProducto`: stock disponible, reservado, minimo y estado por `productoId + tiendaId`.
- `MovimientoInventario`: trazabilidad de cambios por `productoId + tiendaId`,
  `operacionId` y `lineaId`.
- `TipoMovimiento`: `INGRESO`, `SALIDA`, `RESERVA`, `LIBERACION_RESERVA`, `REPOSICION`,
  `CONFIRMACION_RESERVA`, `AJUSTE`.
- `CatalogoProductosClient`: valida productos mediante `GET /api/productos/{id}`.

El cliente Feign descubre el Catalogo mediante el nombre definitivo `catalogo-service`.

## Endpoints

| Metodo | Ruta | Descripcion |
|---|---|---|
| GET | `/api/inventario/tiendas/{tiendaId}/productos/{productoId}/stock` | Consulta stock |
| POST | `/api/inventario/tiendas/{tiendaId}/productos/{productoId}/ingresos` | Registra un ingreso |
| POST | `/api/inventario/descontar` | Descuenta stock |
| POST | `/api/inventario/reservar` | Reserva stock |
| POST | `/api/inventario/liberar-reserva` | Libera una reserva |
| POST | `/api/inventario/confirmar-reserva` | Convierte reserva en salida definitiva |
| POST | `/api/inventario/reponer` | Repone stock de forma idempotente |
| GET | `/api/inventario/movimientos` | Lista movimientos |
| GET | `/api/inventario/tiendas/{tiendaId}/productos/{productoId}/movimientos` | Lista movimientos de un producto en una tienda |

## Persistencia

- Base DEV: `db_inventario`.
- Flyway administra las migraciones.
- Hibernate usa `ddl-auto: validate`.
- `V1__create_legacy_inventario_schema.sql` representa el esquema historico para bases
  nuevas.
- `V2__migrate_stock_to_producto.sql` conserva datos y renombra la tabla y columnas al
  dominio Producto.
- `V3__add_tienda_to_stock.sql` agrega `tienda_id`.
- `V4__add_operacion_id_to_movimientos.sql` agrega `operacion_id` e indice idempotente.
- `V5__allow_reposicion_tipo_movimiento.sql` permite registrar el tipo `REPOSICION`.
- `V6__add_linea_to_movimientos.sql` agrega `linea_id` y cambia la llave idempotente.
- `baseline-on-migrate: true` con version 1 se usa temporalmente para adoptar bases
  existentes.

## Ejemplos

Ingreso:

```json
{
  "cantidad": 20,
  "motivo": "Ingreso inicial",
  "referencia": "COMPRA-001",
  "stockMinimo": 5
}
```

Reserva o descuento:

```json
{
  "operacionId": "11111111-1111-1111-1111-111111111111",
  "lineaId": "L1",
  "productoId": 2,
  "tiendaId": 1,
  "cantidad": 1,
  "motivo": "Venta",
  "referencia": "VENTA-001"
}
```

Reposicion:

```json
{
  "operacionId": "33333333-3333-3333-3333-333333333333",
  "operacionOrigenId": "11111111-1111-1111-1111-111111111111",
  "lineaId": "L1",
  "productoId": 2,
  "tiendaId": 1,
  "cantidad": 1,
  "motivo": "Anulacion de venta",
  "referencia": "VENTA-123"
}
```

## Pendientes

- Agregar control de concurrencia avanzado.
- Implementar saga/eventos para compensaciones asincronas.
- Retirar `baseline-on-migrate` cuando todos los ambientes tengan historial Flyway.
