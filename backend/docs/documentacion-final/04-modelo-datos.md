# Modelo de datos

LibWill usa base de datos por microservicio. No hay foreign keys entre bases de datos de servicios distintos; solo referencias logicas por ID.

## db_auth

Tablas principales:

- `usuarios`: credenciales, estado y datos de autenticacion.
- `roles`: roles disponibles, por ejemplo `ROLE_ADMIN`, `ROLE_VENDEDOR`, `ROLE_CLIENTE`.
- `usuario_roles`: relacion interna usuario-rol.
- `clientes`: clientes comerciales, con documento, nombres, razon social, correo, telefono y estado.

## db_catalogo

El servicio oficial es `catalogo-service` y el dominio es Producto.

Tablas principales:

- `productos`: nombre, descripcion, SKU, codigo de barras, presentacion, categoria, precios, datos tributarios, visibilidad web, estado, datos bibliograficos opcionales.
- `categorias`: clasificacion de productos.

## db_tiendas

Tablas principales:

- `tiendas`: codigo, nombre, direccion, ubigeo, coordenadas, estado, `atiendeOnline`, `permiteVentaOffline`.
- `terminales_pos`: terminales asociadas a una tienda.
- `zonas_cobertura`: zonas atendidas por tienda, costo y tiempo estimado.

## db_inventario

Tablas principales:

- `stock_productos`: stock disponible, reservado, minimo y activo por `productoId + tiendaId`.
- `movimientos_inventario`: historial de ingresos, salidas, reservas, liberaciones, confirmaciones y reposiciones.

No existe una tabla separada de reservas; la reserva se representa con `cantidadReservada` en stock y movimientos de tipo `RESERVA` / `LIBERACION_RESERVA` / `CONFIRMACION_RESERVA`.

## db_venta

Tablas principales:

- `ventas`: operacion, cliente, tienda, terminal, canal, estado de venta, estado de pago, fechas e importes.
- `venta_items`: lineas de venta con `lineaId`, producto, snapshot de nombre, cantidad, precio y subtotal.
- `pagos_venta`: pagos DEV de ventas online, estado de revision, metodo, monto, referencia y metadatos del voucher.
- `comprobantes_venta`: comprobantes internos DEV por venta, tipo, serie, numero, estado, importes y datos snapshot.
- `comprobantes_venta_detalle`: detalle textual del comprobante interno.
- `series_comprobante`: control de correlativos por tipo y serie (`T001`, `B001`, `F001`).
- `shedlock`: lock JDBC del scheduler de expiracion de reservas.

Los pagos y comprobantes siguen dentro de `venta-service` para cierre DEV. Una pasarela real o facturacion tributaria pueden mover estos conceptos a modulos posteriores.

## db_auditoria

Tablas principales:

- `eventos_auditoria`: servicio origen, accion, entidad, usuario, rol, tienda, cliente, operacion, resultado, detalle y fecha.

La auditoria es best-effort: no debe romper la operacion principal si `auditoria-service` no esta disponible.
