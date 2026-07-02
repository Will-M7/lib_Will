# Endpoints backend completos

> Documento generado desde controladores Java reales. La columna de rol requerido debe verificarse contra `SecurityConfig` de cada servicio porque algunas reglas son por metodo HTTP, ruta y validacion interna.

## Auth
| Servicio | Metodo | Ruta real | Gateway deducido | Controller | Rol/proteccion detectada |
| --- | --- | --- | --- | --- | --- |
| auth-service | POST | /api/asistencias/entrada | /api/asistencias/entrada | AsistenciaController |  |
| auth-service | POST | /api/asistencias/salida | /api/asistencias/salida | AsistenciaController |  |
| auth-service | GET | /api/asistencias/mis-horas | /api/asistencias/mis-horas | AsistenciaController |  |
| auth-service | GET | /api/asistencias/tiendas/{tiendaId} | /api/asistencias/tiendas/{tiendaId} | AsistenciaController |  |
| auth-service | POST | /api/auth/login | /api/auth/login | AuthController | PUBLICO |
| auth-service | POST | /api/auth/register | /api/auth/register | AuthController | PUBLICO |
| auth-service | GET | /api/auth/me | /api/auth/me | AuthController | AUTENTICADO/segun anyRequest o validacion interna |
| auth-service | POST | /api/auth/admin/usuarios | /api/auth/admin/usuarios | AuthController |  |
| auth-service | GET | /api/auth/health | /api/auth/health | AuthController | PUBLICO |
| auth-service | GET | /api/clientes | /api/clientes | ClienteController |  |
| auth-service | GET | /api/clientes/{id} | /api/clientes/{id} | ClienteController |  |
| auth-service | GET | /api/clientes/documento/{tipoDocumento}/{numeroDocumento} | /api/clientes/documento/{tipoDocumento}/{numeroDocumento} | ClienteController |  |
| auth-service | POST | /api/clientes | /api/clientes | ClienteController | AUTENTICADO/segun anyRequest o validacion interna |
| auth-service | PUT | /api/clientes/{id} | /api/clientes/{id} | ClienteController |  |
| auth-service | PATCH | /api/clientes/{id}/desactivar | /api/clientes/{id}/desactivar | ClienteController |  |
| auth-service | POST | /api/clientes/validar-documento | /api/clientes/validar-documento | ClienteController |  |
| auth-service | PATCH | /api/auth/internal/usuarios/{usuarioId}/roles/repartidor | /api/auth/internal/usuarios/{usuarioId}/roles/repartidor | InternalUsuarioRolController |  |
| auth-service | GET | /api/auth/internal/tiendas/{tiendaId}/vendedores | /api/auth/internal/tiendas/{tiendaId}/vendedores | InternalVendedorController |  |
## Catalogo
| Servicio | Metodo | Ruta real | Gateway deducido | Controller | Rol/proteccion detectada |
| --- | --- | --- | --- | --- | --- |
| catalogo-service | GET | /api/categorias | /api/categorias | CategoriaController | AUTENTICADO/segun anyRequest o validacion interna |
| catalogo-service | GET | /api/categorias/{id} | /api/categorias/{id} | CategoriaController | AUTENTICADO/segun anyRequest o validacion interna |
| catalogo-service | POST | /api/categorias | /api/categorias | CategoriaController | AUTENTICADO/segun anyRequest o validacion interna |
| catalogo-service | PUT | /api/categorias/{id} | /api/categorias/{id} | CategoriaController |  |
| catalogo-service | DELETE | /api/categorias/{id} | /api/categorias/{id} | CategoriaController |  |
| catalogo-service | GET | /api/productos/publicos | /api/productos/publicos | ProductoController | PUBLICO |
| catalogo-service | GET | /api/productos/publicos/{id} | /api/productos/publicos/{id} | ProductoController | PUBLICO |
| catalogo-service | GET | /api/productos | /api/productos | ProductoController | AUTENTICADO/segun anyRequest o validacion interna |
| catalogo-service | GET | /api/productos/{id} | /api/productos/{id} | ProductoController | AUTENTICADO/segun anyRequest o validacion interna |
| catalogo-service | GET | /api/productos/sku/{sku} | /api/productos/sku/{sku} | ProductoController | AUTENTICADO/segun anyRequest o validacion interna |
| catalogo-service | POST | /api/productos | /api/productos | ProductoController | AUTENTICADO/segun anyRequest o validacion interna |
| catalogo-service | PUT | /api/productos/{id} | /api/productos/{id} | ProductoController |  |
| catalogo-service | DELETE | /api/productos/{id} | /api/productos/{id} | ProductoController |  |
## Tiendas
| Servicio | Metodo | Ruta real | Gateway deducido | Controller | Rol/proteccion detectada |
| --- | --- | --- | --- | --- | --- |
| tienda-service | GET | /api/tiendas/{tiendaId}/terminales | /api/tiendas/{tiendaId}/terminales | TerminalPosController |  |
| tienda-service | GET | /api/tiendas/{tiendaId}/terminales/{terminalId} | /api/tiendas/{tiendaId}/terminales/{terminalId} | TerminalPosController |  |
| tienda-service | POST | /api/tiendas/{tiendaId}/terminales | /api/tiendas/{tiendaId}/terminales | TerminalPosController | AUTENTICADO/segun anyRequest o validacion interna |
| tienda-service | PATCH | /api/tiendas/{tiendaId}/terminales/{terminalId}/sync | /api/tiendas/{tiendaId}/terminales/{terminalId}/sync | TerminalPosController |  |
| tienda-service | GET | /api/tiendas | /api/tiendas | TiendaController | AUTENTICADO/segun anyRequest o validacion interna |
| tienda-service | GET | /api/tiendas/{id} | /api/tiendas/{id} | TiendaController |  |
| tienda-service | GET | /api/tiendas/codigo/{codigo} | /api/tiendas/codigo/{codigo} | TiendaController |  |
| tienda-service | POST | /api/tiendas | /api/tiendas | TiendaController |  |
| tienda-service | PUT | /api/tiendas/{id} | /api/tiendas/{id} | TiendaController |  |
| tienda-service | PATCH | /api/tiendas/{id}/estado | /api/tiendas/{id}/estado | TiendaController |  |
| tienda-service | PATCH | /api/tiendas/{id}/online | /api/tiendas/{id}/online | TiendaController |  |
| tienda-service | PATCH | /api/tiendas/{id}/offline | /api/tiendas/{id}/offline | TiendaController |  |
| tienda-service | GET | /api/tiendas/{tiendaId}/zonas | /api/tiendas/{tiendaId}/zonas | ZonaCoberturaController |  |
| tienda-service | POST | /api/tiendas/{tiendaId}/zonas | /api/tiendas/{tiendaId}/zonas | ZonaCoberturaController | AUTENTICADO/segun anyRequest o validacion interna |
| tienda-service | DELETE | /api/tiendas/{tiendaId}/zonas/{zonaId} | /api/tiendas/{tiendaId}/zonas/{zonaId} | ZonaCoberturaController | AUTENTICADO/segun anyRequest o validacion interna |
## Inventario
| Servicio | Metodo | Ruta real | Gateway deducido | Controller | Rol/proteccion detectada |
| --- | --- | --- | --- | --- | --- |
| inventario-service | GET | /api/inventario/tiendas/{tiendaId}/productos | /api/inventario/tiendas/{tiendaId}/productos | InventarioController |  |
| inventario-service | GET | /api/inventario/tiendas/{tiendaId}/productos/{productoId}/stock | /api/inventario/tiendas/{tiendaId}/productos/{productoId}/stock | InventarioController |  |
| inventario-service | POST | /api/inventario/tiendas/{tiendaId}/productos/{productoId}/ingresos | /api/inventario/tiendas/{tiendaId}/productos/{productoId}/ingresos | InventarioController |  |
| inventario-service | POST | /api/inventario/descontar | /api/inventario/descontar | InventarioController |  |
| inventario-service | POST | /api/inventario/reservar | /api/inventario/reservar | InventarioController |  |
| inventario-service | POST | /api/inventario/liberar-reserva | /api/inventario/liberar-reserva | InventarioController |  |
| inventario-service | POST | /api/inventario/confirmar-reserva | /api/inventario/confirmar-reserva | InventarioController |  |
| inventario-service | POST | /api/inventario/reponer | /api/inventario/reponer | InventarioController |  |
| inventario-service | GET | /api/inventario/movimientos | /api/inventario/movimientos | InventarioController |  |
| inventario-service | GET | /api/inventario/tiendas/{tiendaId}/productos/{productoId}/movimientos | /api/inventario/tiendas/{tiendaId}/productos/{productoId}/movimientos | InventarioController |  |
| inventario-service | GET | /api/reportes/inventario/stock-bajo | /api/reportes/inventario/stock-bajo | ReporteInventarioController |  |
| inventario-service | GET | /api/reportes/inventario/movimientos/resumen | /api/reportes/inventario/movimientos/resumen | ReporteInventarioController |  |
## Ventas/Pagos/Comprobantes
| Servicio | Metodo | Ruta real | Gateway deducido | Controller | Rol/proteccion detectada |
| --- | --- | --- | --- | --- | --- |
| venta-service | POST | /api/comprobantes/ventas/{ventaId} | /api/comprobantes/ventas/{ventaId} | ComprobanteController |  |
| venta-service | GET | /api/comprobantes/{id} | /api/comprobantes/{id} | ComprobanteController |  |
| venta-service | GET | /api/comprobantes/ventas/{ventaId} | /api/comprobantes/ventas/{ventaId} | ComprobanteController |  |
| venta-service | GET | /api/comprobantes | /api/comprobantes | ComprobanteController | AUTENTICADO/segun anyRequest o validacion interna |
| venta-service | PATCH | /api/comprobantes/{id}/anular | /api/comprobantes/{id}/anular | ComprobanteController |  |
| venta-service | GET | /api/comprobantes/{id}/representacion | /api/comprobantes/{id}/representacion | ComprobanteController |  |
| venta-service | GET | /api/ventas/internal/{ventaId}/delivery-context | /api/ventas/internal/{ventaId}/delivery-context | InternalVentaDeliveryController |  |
| venta-service | PATCH | /api/ventas/internal/{ventaId}/entregada | /api/ventas/internal/{ventaId}/entregada | InternalVentaDeliveryController |  |
| venta-service | GET | /api/ventas/outbox | /api/ventas/outbox | OutboxController |  |
| venta-service | POST | /api/ventas/outbox/procesar-pendientes | /api/ventas/outbox/procesar-pendientes | OutboxController |  |
| venta-service | POST | /api/pagos/online/rapida/{codigoSeguimiento} | /api/pagos/online/rapida/{codigoSeguimiento} | PagoController | PUBLICO |
| venta-service | POST | /api/pagos/online/rapida/{codigoSeguimiento}/{pagoId}/comprobante | /api/pagos/online/rapida/{codigoSeguimiento}/{pagoId}/comprobante | PagoController | PUBLICO |
| venta-service | POST | /api/pagos/ventas/{ventaId} | /api/pagos/ventas/{ventaId} | PagoController |  |
| venta-service | POST | /api/pagos/{pagoId}/comprobante | /api/pagos/{pagoId}/comprobante | PagoController |  |
| venta-service | GET | /api/pagos/{pagoId} | /api/pagos/{pagoId} | PagoController |  |
| venta-service | GET | /api/pagos/ventas/{ventaId} | /api/pagos/ventas/{ventaId} | PagoController |  |
| venta-service | GET | /api/pagos | /api/pagos | PagoController | AUTENTICADO/segun anyRequest o validacion interna |
| venta-service | PATCH | /api/pagos/{pagoId}/aprobar | /api/pagos/{pagoId}/aprobar | PagoController |  |
| venta-service | PATCH | /api/pagos/{pagoId}/rechazar | /api/pagos/{pagoId}/rechazar | PagoController |  |
| venta-service | GET | /api/pagos/{pagoId}/comprobante | /api/pagos/{pagoId}/comprobante | PagoController |  |
| venta-service | GET | /api/reportes/ventas/resumen | /api/reportes/ventas/resumen | ReporteVentaController |  |
| venta-service | GET | /api/reportes/ventas/por-tienda | /api/reportes/ventas/por-tienda | ReporteVentaController |  |
| venta-service | GET | /api/reportes/ventas/por-canal | /api/reportes/ventas/por-canal | ReporteVentaController |  |
| venta-service | GET | /api/reportes/pagos/resumen | /api/reportes/pagos/resumen | ReporteVentaController |  |
| venta-service | GET | /api/reportes/comprobantes/resumen | /api/reportes/comprobantes/resumen | ReporteVentaController |  |
| venta-service | POST | /api/ventas/online/rapida | /api/ventas/online/rapida | VentaController | PUBLICO |
| venta-service | GET | /api/ventas/online/rapida/{codigoSeguimiento} | /api/ventas/online/rapida/{codigoSeguimiento} | VentaController | PUBLICO |
| venta-service | POST | /api/ventas | /api/ventas | VentaController |  |
| venta-service | GET | /api/ventas/compensaciones-pendientes | /api/ventas/compensaciones-pendientes | VentaController |  |
| venta-service | POST | /api/ventas/compensaciones-pendientes/reintentar-elegibles | /api/ventas/compensaciones-pendientes/reintentar-elegibles | VentaController |  |
| venta-service | POST | /api/ventas/compensaciones-pendientes/{id}/reintentar | /api/ventas/compensaciones-pendientes/{id}/reintentar | VentaController |  |
| venta-service | GET | /api/ventas/operaciones/estado | /api/ventas/operaciones/estado | VentaController |  |
| venta-service | POST | /api/ventas/expirar-reservas-vencidas | /api/ventas/expirar-reservas-vencidas | VentaController |  |
| venta-service | GET | /api/ventas | /api/ventas | VentaController |  |
| venta-service | GET | /api/ventas/{id} | /api/ventas/{id} | VentaController |  |
| venta-service | GET | /api/ventas/{id}/detalle | /api/ventas/{id}/detalle | VentaController |  |
| venta-service | PATCH | /api/ventas/{id}/anular | /api/ventas/{id}/anular | VentaController |  |
| venta-service | PATCH | /api/ventas/{id}/confirmar-pago | /api/ventas/{id}/confirmar-pago | VentaController |  |
| venta-service | PATCH | /api/ventas/{id}/expirar-reserva | /api/ventas/{id}/expirar-reserva | VentaController |  |
## Delivery
| Servicio | Metodo | Ruta real | Gateway deducido | Controller | Rol/proteccion detectada |
| --- | --- | --- | --- | --- | --- |
| delivery-service | GET | /api/delivery/admin/repartidores/solicitudes | /api/delivery/admin/repartidores/solicitudes | AdminRepartidorController |  |
| delivery-service | PATCH | /api/delivery/admin/repartidores/solicitudes/{id}/aprobar | /api/delivery/admin/repartidores/solicitudes/{id}/aprobar | AdminRepartidorController |  |
| delivery-service | PATCH | /api/delivery/admin/repartidores/solicitudes/{id}/rechazar | /api/delivery/admin/repartidores/solicitudes/{id}/rechazar | AdminRepartidorController |  |
| delivery-service | PATCH | /api/delivery/internal/ventas/{ventaId}/activar | /api/delivery/internal/ventas/{ventaId}/activar | InternalDeliveryController |  |
| delivery-service | PATCH | /api/delivery/internal/ventas/{ventaId}/cancelar | /api/delivery/internal/ventas/{ventaId}/cancelar | InternalDeliveryController |  |
| delivery-service | POST | /api/delivery/repartidores/solicitudes | /api/delivery/repartidores/solicitudes | RepartidorController |  |
| delivery-service | GET | /api/delivery/repartidores/solicitudes/mia | /api/delivery/repartidores/solicitudes/mia | RepartidorController |  |
| delivery-service | POST | /api/delivery/repartidor/disponible | /api/delivery/repartidor/disponible | RepartidorController |  |
| delivery-service | POST | /api/delivery/repartidor/no-disponible | /api/delivery/repartidor/no-disponible | RepartidorController |  |
| delivery-service | GET | /api/delivery/repartidor/perfil | /api/delivery/repartidor/perfil | RepartidorController |  |
| delivery-service | GET | /api/delivery/repartidor/solicitudes-disponibles | /api/delivery/repartidor/solicitudes-disponibles | RepartidorEntregaController |  |
| delivery-service | POST | /api/delivery/solicitudes/{id}/aceptar | /api/delivery/solicitudes/{id}/aceptar | RepartidorEntregaController |  |
| delivery-service | GET | /api/delivery/repartidor/entrega-activa | /api/delivery/repartidor/entrega-activa | RepartidorEntregaController |  |
| delivery-service | GET | /api/delivery/repartidor/mis-entregas | /api/delivery/repartidor/mis-entregas | RepartidorEntregaController |  |
| delivery-service | PATCH | /api/delivery/solicitudes/{id}/en-tienda | /api/delivery/solicitudes/{id}/en-tienda | RepartidorEntregaController |  |
| delivery-service | PATCH | /api/delivery/solicitudes/{id}/recogido | /api/delivery/solicitudes/{id}/recogido | RepartidorEntregaController |  |
| delivery-service | PATCH | /api/delivery/solicitudes/{id}/en-camino | /api/delivery/solicitudes/{id}/en-camino | RepartidorEntregaController |  |
| delivery-service | PATCH | /api/delivery/solicitudes/{id}/entregado | /api/delivery/solicitudes/{id}/entregado | RepartidorEntregaController |  |
| delivery-service | PATCH | /api/delivery/solicitudes/{id}/fallido | /api/delivery/solicitudes/{id}/fallido | RepartidorEntregaController |  |
| delivery-service | POST | /api/delivery/repartidor/ubicacion | /api/delivery/repartidor/ubicacion | RepartidorEntregaController |  |
| delivery-service | GET | /api/delivery/ventas/{ventaId}/seguimiento | /api/delivery/ventas/{ventaId}/seguimiento | RepartidorEntregaController |  |
| delivery-service | POST | /api/delivery/ventas/{ventaId}/cotizar | /api/delivery/ventas/{ventaId}/cotizar | SolicitudDeliveryController |  |
| delivery-service | POST | /api/delivery/ventas/{ventaId}/solicitar | /api/delivery/ventas/{ventaId}/solicitar | SolicitudDeliveryController |  |
| delivery-service | GET | /api/delivery/ventas/{ventaId} | /api/delivery/ventas/{ventaId} | SolicitudDeliveryController |  |
| delivery-service | GET | /api/delivery/mis-deliveries | /api/delivery/mis-deliveries | SolicitudDeliveryController |  |
## Auditoria
| Servicio | Metodo | Ruta real | Gateway deducido | Controller | Rol/proteccion detectada |
| --- | --- | --- | --- | --- | --- |
| auditoria-service | POST | /api/auditoria/eventos | /api/auditoria/eventos | EventoAuditoriaController |  |
| auditoria-service | GET | /api/auditoria/eventos | /api/auditoria/eventos | EventoAuditoriaController |  |
| auditoria-service | GET | /api/auditoria/eventos/{id} | /api/auditoria/eventos/{id} | EventoAuditoriaController |  |
## Infra/Gateway
No encontrado.

## Observabilidad
- `GET /actuator/health`: publico basico en servicios.
- `GET /actuator/prometheus`: publico en DEV si `libwill.security.actuator-prometheus-public=true`; protegido/deshabilitado en PROD.
- Swagger: `/swagger-ui/**` y `/v3/api-docs/**` por servicio; por Gateway existe ruteo con prefijo de servicio.

## Ejemplos Postman
- Login: `POST {base_url}/api/auth/login`.
- Productos publicos: `GET {base_url}/api/productos/publicos`.
- Venta fisica: `POST {base_url}/api/ventas` con `Bearer {token_vendedor}`.
- Venta online: `POST {base_url}/api/ventas` con `Bearer {token_cliente}`.
- Outbox admin: `GET {base_url}/api/ventas/outbox` con `Bearer {token_admin}`.

## Hallazgos clave
- La superficie HTTP es amplia pero organizada por dominio.
- Las rutas internas `/internal/**` deben permanecer fuera del borde publico operativo.
- Pagos y comprobantes estan bajo rutas de `venta-service`.
