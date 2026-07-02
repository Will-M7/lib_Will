# Bases de datos backend

## Base por microservicio
| Servicio | BD DEV | URL DEV | Flyway | ddl-auto |
| --- | --- | --- | --- | --- |
| config-server | No aplica | No aplica | No detectado | No encontrado |
| registry-server | No aplica | No aplica | No detectado | No encontrado |
| gateway | No aplica | No aplica | No detectado | No encontrado |
| auth-service | db_auth | jdbc:mysql://localhost:3315/db_auth?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Lima | Si | validate |
| catalogo-service | db_catalogo | jdbc:mysql://localhost:3311/db_catalogo?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Lima | Si | validate |
| tienda-service | db_tiendas | jdbc:mysql://localhost:3312/db_tiendas?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Lima | Si | validate |
| inventario-service | db_inventario | jdbc:mysql://localhost:3313/db_inventario?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Lima | Si | validate |
| venta-service | db_venta | jdbc:mysql://localhost:3314/db_venta?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Lima | Si | validate |
| auditoria-service | db_auditoria | jdbc:mysql://localhost:3316/db_auditoria?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Lima | Si | validate |
| delivery-service | db_delivery | jdbc:mysql://localhost:3317/db_delivery?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Lima | Si | validate |

## Entidades JPA y enums
| Servicio | Entidad/Enum | Tabla o valores | Archivo |
| --- | --- | --- | --- |
| auth-service | AsistenciaVendedor | asistencias_vendedores | services\auth-service\src\main\java\com\libwill\auth\entity\AsistenciaVendedor.java |
| auth-service | Cliente | clientes | services\auth-service\src\main\java\com\libwill\auth\entity\Cliente.java |
| auth-service | EstadoAsistencia | Enum: ABIERTA, CERRADA, CERRADA_MANUAL | services\auth-service\src\main\java\com\libwill\auth\entity\EstadoAsistencia.java |
| auth-service | Rol | roles | services\auth-service\src\main\java\com\libwill\auth\entity\Rol.java |
| auth-service | TipoDocumento | Enum: DNI, RUC, CE, PASAPORTE, CONSUMIDOR_FINAL | services\auth-service\src\main\java\com\libwill\auth\entity\TipoDocumento.java |
| auth-service | Usuario | usuarios | services\auth-service\src\main\java\com\libwill\auth\entity\Usuario.java |
| auth-service | UsuarioTienda | usuarios_tiendas | services\auth-service\src\main\java\com\libwill\auth\entity\UsuarioTienda.java |
| catalogo-service | Categoria | categorias | services\catalogo-service\src\main\java\com\libwill\catalogo\entity\Categoria.java |
| catalogo-service | Producto | productos | services\catalogo-service\src\main\java\com\libwill\catalogo\entity\Producto.java |
| catalogo-service | TipoProducto | Enum: GENERAL, LIBRO, PAPELERIA, OFICINA, ESCOLAR, ARTEFACTO | services\catalogo-service\src\main\java\com\libwill\catalogo\entity\TipoProducto.java |
| tienda-service | EstadoTienda | Enum: ACTIVA, INACTIVA, OFFLINE, MANTENIMIENTO | services\tienda-service\src\main\java\com\libwill\tienda\entity\EstadoTienda.java |
| tienda-service | TerminalPos | terminales_pos | services\tienda-service\src\main\java\com\libwill\tienda\entity\TerminalPos.java |
| tienda-service | Tienda | tiendas | services\tienda-service\src\main\java\com\libwill\tienda\entity\Tienda.java |
| tienda-service | ZonaCobertura | zonas_cobertura | services\tienda-service\src\main\java\com\libwill\tienda\entity\ZonaCobertura.java |
| inventario-service | MovimientoInventario | movimientos_inventario | services\inventario-service\src\main\java\com\libwill\inventario\entity\MovimientoInventario.java |
| inventario-service | StockProducto | stock_productos | services\inventario-service\src\main\java\com\libwill\inventario\entity\StockProducto.java |
| inventario-service | TipoMovimiento | Enum: INGRESO, SALIDA, RESERVA, LIBERACION_RESERVA, CONFIRMACION_RESERVA, REPOSICION, AJUSTE | services\inventario-service\src\main\java\com\libwill\inventario\entity\TipoMovimiento.java |
| venta-service | AsignacionVendedorOnline | asignacion_vendedores_online | services\venta-service\src\main\java\com\libwill\ventas\entity\AsignacionVendedorOnline.java |
| venta-service | CanalVenta | Enum: FISICA, ONLINE | services\venta-service\src\main\java\com\libwill\ventas\entity\CanalVenta.java |
| venta-service | CompensacionPendiente | compensaciones_pendientes | services\venta-service\src\main\java\com\libwill\ventas\entity\CompensacionPendiente.java |
| venta-service | ComprobanteVenta | comprobantes_venta | services\venta-service\src\main\java\com\libwill\ventas\entity\ComprobanteVenta.java |
| venta-service | ComprobanteVentaDetalle | comprobantes_venta_detalle | services\venta-service\src\main\java\com\libwill\ventas\entity\ComprobanteVentaDetalle.java |
| venta-service | EstadoCompensacion | Enum: PENDIENTE, RESUELTA, FALLIDA | services\venta-service\src\main\java\com\libwill\ventas\entity\EstadoCompensacion.java |
| venta-service | EstadoComprobante | Enum: GENERADO, ANULADO | services\venta-service\src\main\java\com\libwill\ventas\entity\EstadoComprobante.java |
| venta-service | EstadoPago | Enum: PENDIENTE, EN_REVISION, APROBADO, RECHAZADO, ANULADO, PAGADO, FALLIDO, EXPIRADO | services\venta-service\src\main\java\com\libwill\ventas\entity\EstadoPago.java |
| venta-service | EstadoVenta | Enum: REGISTRADA, PENDIENTE_PAGO, CONFIRMADA, ENTREGADA, ANULADA, EXPIRADA, FALLIDA, COMPENSACION_PENDIENTE | services\venta-service\src\main\java\com\libwill\ventas\entity\EstadoVenta.java |
| venta-service | MetodoPago | Enum: EFECTIVO, YAPE, PLIN, TARJETA, TRANSFERENCIA, DEPOSITO, TARJETA_MANUAL | services\venta-service\src\main\java\com\libwill\ventas\entity\MetodoPago.java |
| venta-service | OutboxEvent | outbox_events | services\venta-service\src\main\java\com\libwill\ventas\entity\OutboxEvent.java |
| venta-service | OutboxStatus | Enum: PENDIENTE, PROCESADO, FALLIDO | services\venta-service\src\main\java\com\libwill\ventas\entity\OutboxStatus.java |
| venta-service | PagoVenta | pagos_venta | services\venta-service\src\main\java\com\libwill\ventas\entity\PagoVenta.java |
| venta-service | SerieComprobante | series_comprobante | services\venta-service\src\main\java\com\libwill\ventas\entity\SerieComprobante.java |
| venta-service | TipoCliente | Enum: REGISTRADO, INVITADO | services\venta-service\src\main\java\com\libwill\ventas\entity\TipoCliente.java |
| venta-service | TipoCompensacion | Enum: LIBERAR_RESERVA, REPONER_STOCK | services\venta-service\src\main\java\com\libwill\ventas\entity\TipoCompensacion.java |
| venta-service | TipoComprobante | Enum: TICKET, BOLETA, FACTURA | services\venta-service\src\main\java\com\libwill\ventas\entity\TipoComprobante.java |
| venta-service | Venta | ventas | services\venta-service\src\main\java\com\libwill\ventas\entity\Venta.java |
| venta-service | VentaItem | venta_items | services\venta-service\src\main\java\com\libwill\ventas\entity\VentaItem.java |
| auditoria-service | EventoAuditoria | eventos_auditoria | services\auditoria-service\src\main\java\com\libwill\auditoria\entity\EventoAuditoria.java |
| auditoria-service | ResultadoAuditoria | Enum: EXITOSO, FALLIDO, RECHAZADO | services\auditoria-service\src\main\java\com\libwill\auditoria\entity\ResultadoAuditoria.java |
| delivery-service | EstadoDelivery | Enum: PENDIENTE_CREACION, PENDIENTE_APROBACION_PAGO, BUSCANDO_REPARTIDOR, ASIGNADO, REPARTIDOR_EN_TIENDA, RECOGIDO, EN_CAMINO, ENTREGADO, CANCELADO, FALLIDO, EXPIRADO | services\delivery-service\src\main\java\com\libwill\delivery\entity\EstadoDelivery.java |
| delivery-service | EstadoSolicitudRepartidor | Enum: PENDIENTE, APROBADA, RECHAZADA | services\delivery-service\src\main\java\com\libwill\delivery\entity\EstadoSolicitudRepartidor.java |
| delivery-service | Repartidor | repartidores | services\delivery-service\src\main\java\com\libwill\delivery\entity\Repartidor.java |
| delivery-service | SolicitudDelivery | solicitudes_delivery | services\delivery-service\src\main\java\com\libwill\delivery\entity\SolicitudDelivery.java |
| delivery-service | SolicitudRepartidor | solicitudes_repartidor | services\delivery-service\src\main\java\com\libwill\delivery\entity\SolicitudRepartidor.java |
| delivery-service | TipoVehiculo | Enum: BICICLETA, MOTO, AUTO, CAMINANDO | services\delivery-service\src\main\java\com\libwill\delivery\entity\TipoVehiculo.java |

## Migraciones Flyway
| Servicio | Migracion | Tablas detectadas |
| --- | --- | --- |
| auth-service | services\auth-service\src\main\resources\db\migration\V1__create_auth_schema.sql | roles, usuarios, usuarios_roles |
| auth-service | services\auth-service\src\main\resources\db\migration\V2__create_clientes_table.sql | clientes |
| auth-service | services\auth-service\src\main\resources\db\migration\V3__add_usuario_scope.sql | usuarios_tiendas |
| auth-service | services\auth-service\src\main\resources\db\migration\V4__create_seller_attendance.sql | asistencias_vendedores |
| auth-service | services\auth-service\src\main\resources\db\migration\V5__add_role_repartidor.sql | Sin CREATE TABLE directo |
| catalogo-service | services\catalogo-service\src\main\resources\db\migration\V1__create_legacy_catalog_schema.sql | categorias, libros |
| catalogo-service | services\catalogo-service\src\main\resources\db\migration\V2__migrate_libros_to_productos.sql | productos |
| tienda-service | services\tienda-service\src\main\resources\db\migration\V1__create_tienda_schema.sql | tiendas, terminales_pos, zonas_cobertura |
| inventario-service | services\inventario-service\src\main\resources\db\migration\V1__create_legacy_inventario_schema.sql | stock_libros, movimientos_inventario |
| inventario-service | services\inventario-service\src\main\resources\db\migration\V2__migrate_stock_to_producto.sql | Sin CREATE TABLE directo |
| inventario-service | services\inventario-service\src\main\resources\db\migration\V3__add_tienda_to_stock.sql | Sin CREATE TABLE directo |
| inventario-service | services\inventario-service\src\main\resources\db\migration\V4__add_operacion_id_to_movimientos.sql | Sin CREATE TABLE directo |
| inventario-service | services\inventario-service\src\main\resources\db\migration\V5__allow_reposicion_tipo_movimiento.sql | Sin CREATE TABLE directo |
| inventario-service | services\inventario-service\src\main\resources\db\migration\V6__add_linea_to_movimientos.sql | Sin CREATE TABLE directo |
| inventario-service | services\inventario-service\src\main\resources\db\migration\V7__add_store_product_visibility.sql | Sin CREATE TABLE directo |
| venta-service | services\venta-service\src\main\resources\db\migration\V10__create_pagos_venta_table.sql | pagos_venta |
| venta-service | services\venta-service\src\main\resources\db\migration\V11__create_comprobantes_venta_tables.sql | series_comprobante, comprobantes_venta, comprobantes_venta_detalle |
| venta-service | services\venta-service\src\main\resources\db\migration\V12__normalize_venta_estado_column.sql | Sin CREATE TABLE directo |
| venta-service | services\venta-service\src\main\resources\db\migration\V13__expand_comprobante_operacion_id.sql | Sin CREATE TABLE directo |
| venta-service | services\venta-service\src\main\resources\db\migration\V14__add_sales_assignment_and_guest.sql | asignacion_vendedores_online |
| venta-service | services\venta-service\src\main\resources\db\migration\V15__add_compensaciones_pendientes.sql | compensaciones_pendientes |
| venta-service | services\venta-service\src\main\resources\db\migration\V16__add_outbox_events.sql | outbox_events |
| venta-service | services\venta-service\src\main\resources\db\migration\V1__create_venta_schema.sql | ventas, venta_items |
| venta-service | services\venta-service\src\main\resources\db\migration\V2__allow_null_cliente_id.sql | Sin CREATE TABLE directo |
| venta-service | services\venta-service\src\main\resources\db\migration\V3__migrate_venta_items_to_producto.sql | Sin CREATE TABLE directo |
| venta-service | services\venta-service\src\main\resources\db\migration\V4__add_tienda_terminal_to_ventas.sql | Sin CREATE TABLE directo |
| venta-service | services\venta-service\src\main\resources\db\migration\V5__add_operacion_id_to_ventas.sql | Sin CREATE TABLE directo |
| venta-service | services\venta-service\src\main\resources\db\migration\V6__add_anulacion_fields_to_ventas.sql | Sin CREATE TABLE directo |
| venta-service | services\venta-service\src\main\resources\db\migration\V7__add_linea_to_venta_items.sql | Sin CREATE TABLE directo |
| venta-service | services\venta-service\src\main\resources\db\migration\V8__add_canal_pago_to_ventas.sql | Sin CREATE TABLE directo |
| venta-service | services\venta-service\src\main\resources\db\migration\V9__create_shedlock_table.sql | shedlock |
| auditoria-service | services\auditoria-service\src\main\resources\db\migration\V1__create_auditoria_schema.sql | eventos_auditoria |
| delivery-service | services\delivery-service\src\main\resources\db\migration\V1__create_delivery_schema.sql | solicitudes_repartidor, repartidores |
| delivery-service | services\delivery-service\src\main\resources\db\migration\V2__create_delivery_requests.sql | solicitudes_delivery |
| delivery-service | services\delivery-service\src\main\resources\db\migration\V3__add_delivery_completion.sql | Sin CREATE TABLE directo |

## Relaciones internas por dominio
- Auth: usuarios, roles, usuario_tienda, clientes, asistencias.
- Catalogo: categorias y productos.
- Tienda: tiendas, terminales_pos, zonas_cobertura.
- Inventario: stock_producto y movimientos_inventario.
- Venta: ventas, venta_items, pagos_venta, comprobantes, compensaciones, outbox.
- Auditoria: eventos_auditoria.
- Delivery: solicitudes_delivery, repartidores, solicitudes_repartidor.

## Riesgos de integridad
- Cada servicio tiene integridad local, no FK entre bases.
- IDs externos entre servicios dependen de validaciones Feign.
- Si Feign falla, puede quedar compensacion pendiente.
- Es fundamental mantener `operacionId` unico en operaciones criticas.

## Recomendaciones empresariales
- Mantener `ddl-auto=validate` y Flyway como unica fuente de schema.
- Agregar indices a columnas de busqueda frecuente.
- Versionar contratos entre IDs externos.
- Auditar cambios de estado en ventas, pagos, comprobantes y delivery.
- Respaldos por base y pruebas de restore.

## Tablas criticas
- `stock_productos` y `movimientos_inventario`.
- `ventas`, `venta_items`, `pagos_venta`.
- `compensaciones_pendientes`.
- `outbox_events`.
- `eventos_auditoria`.
- `solicitudes_delivery`.

## Hallazgos clave
- Existe buena separacion de bases por servicio.
- Flyway esta muy presente y es obligatorio por `validate`.
- El riesgo principal no es local sino interservicio.
