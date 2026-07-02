# Base De Datos

LibWill usa base de datos por servicio. En DEV todas son MySQL.

| Servicio | Base DEV | Puerto MySQL DEV |
| --- | --- | ---: |
| `auth-service` | `db_auth` | 3315 |
| `catalogo-service` | `db_catalogo` | 3311 |
| `tienda-service` | `db_tiendas` | 3312 |
| `inventario-service` | `db_inventario` | 3313 |
| `venta-service` | `db_venta` | 3314 |
| `auditoria-service` | `db_auditoria` | 3316 |
| `delivery-service` | `db_delivery` | 3317 |

## Entidades Principales

- Auth: `Usuario`, `Rol`, `Cliente`, `UsuarioTienda`, `AsistenciaVendedor`.
- Catalogo: `Producto`, `Categoria`, `TipoProducto`.
- Tienda: `Tienda`, `TerminalPos`, `ZonaCobertura`.
- Inventario: stock, movimientos, reservas y operaciones por producto/tienda.
- Venta: `Venta`, `VentaItem`, `PagoVenta`, `ComprobanteVenta`, `SerieComprobante`, `OutboxEvent`, `CompensacionPendiente`.
- Auditoria: `EventoAuditoria`.
- Delivery: solicitudes, repartidores y entregas.

## Migraciones

Los servicios incluyen migraciones Flyway bajo:

```text
backend/services/*/src/main/resources/db/migration
backend/infra/db/migrations
```

`ddl-auto` esta configurado como `validate` en los YAML DEV principales, por lo que la estructura debe venir de migraciones.

## Datos Demo

Los seeders DEV crean usuarios, roles, clientes, tiendas, terminales y perfiles necesarios para pruebas locales. Ver `README.md` principal para credenciales.
