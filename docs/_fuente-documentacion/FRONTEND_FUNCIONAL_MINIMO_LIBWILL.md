# FRONTEND FUNCIONAL MINIMO LIBWILL

Fecha: 2026-06-29
Frontend: D:\Aplicaciones_distribuidas\LibWill-Front
Gateway backend: http://localhost:7091

## 1. Cambios realizados

Se implemento la fase FRONTEND FUNCIONAL MINIMO sin redisenar la aplicacion y sin tocar backend.

Cambios principales:
- Auth fortalecido con `GET /api/auth/me`.
- Login mantiene `POST /api/auth/login` y ahora redirige tambien `ROLE_REPARTIDOR`.
- Roles normalizados y `ROLE_INTERNAL` filtrado para que no se use en frontend.
- Productos publicos alineados a `/api/productos/publicos` y `/api/productos/publicos/{id}`.
- Servicios HTTP corregidos contra endpoints reales documentados.
- Servicios nuevos: `DeliveryService` y `OperacionesVentaService`.
- Modelos nuevos: delivery/repartidor/seguimiento y operaciones/compensaciones/outbox.
- Rutas nuevas para repartidor, admin operaciones de venta, admin delivery y seguimiento delivery cliente.
- Pantallas nuevas con HTML simple: tablas, botones, formularios y mensajes.
- Se elimino el uso efectivo de productos demo en landing/catalogo publico; ante error se muestra estado offline/lista vacia.

## 2. Archivos modificados

Modificados:
- `src/app/app.routes.ts`
- `src/app/app.spec.ts`
- `src/app/core/auth/auth.service.ts`
- `src/app/core/models/auth.models.ts`
- `src/app/core/services/auditoria.service.ts`
- `src/app/core/services/comprobante.service.ts`
- `src/app/core/services/inventario.service.ts`
- `src/app/core/services/pago.service.ts`
- `src/app/core/services/producto.service.ts`
- `src/app/core/services/reporte.service.ts`
- `src/app/core/services/terminal.service.ts`
- `src/app/core/services/tienda.service.ts`
- `src/app/core/services/venta.service.ts`
- `src/app/features/public/login/login.ts`
- `src/app/features/public/catalogo/catalogo.ts`
- `src/app/features/public/producto-detalle/producto-detalle.ts`
- `src/app/features/public/landing/landing.ts`
- `src/app/features/public/landing/landing.html`
- `src/app/layouts/admin-layout/admin-layout.ts`
- `src/app/layouts/client-layout/client-layout.html`

Creados:
- `src/app/core/models/delivery.model.ts`
- `src/app/core/models/operaciones-venta.model.ts`
- `src/app/core/services/delivery.service.ts`
- `src/app/core/services/operaciones-venta.service.ts`
- `src/app/features/admin/operaciones-ventas/operaciones-ventas.ts`
- `src/app/features/admin/operaciones-ventas/operaciones-ventas.html`
- `src/app/features/admin/delivery/delivery.ts`
- `src/app/features/admin/delivery/delivery.html`
- `src/app/features/cliente/seguimiento-delivery/seguimiento-delivery.ts`
- `src/app/features/cliente/seguimiento-delivery/seguimiento-delivery.html`
- `src/app/layouts/repartidor-layout/repartidor-layout.ts`
- `src/app/layouts/repartidor-layout/repartidor-layout.html`
- `src/app/features/repartidor/perfil/perfil.ts`
- `src/app/features/repartidor/perfil/perfil.html`
- `src/app/features/repartidor/solicitudes/solicitudes.ts`
- `src/app/features/repartidor/solicitudes/solicitudes.html`
- `src/app/features/repartidor/entrega-activa/entrega-activa.ts`
- `src/app/features/repartidor/entrega-activa/entrega-activa.html`
- `src/app/features/repartidor/mis-entregas/mis-entregas.ts`
- `src/app/features/repartidor/mis-entregas/mis-entregas.html`

## 3. Servicios alineados

- `AuthService`: `POST /api/auth/login`, `GET /api/auth/me`, token/usuario local, roles reales.
- `ProductoService`: publico `/api/productos/publicos`, admin `/api/productos`.
- `VentaService`: listados/detalle/crear/anular/confirmar pago, venta online rapida.
- `PagoService`: listar/consultar/crear pago por venta, comprobante, aprobar/rechazar, pago rapido publico.
- `InventarioService`: inventario por tienda/productos, stock, ingresos, movimientos.
- `ComprobanteService`: comprobantes, por venta plural, generar, anular, representacion.
- `AuditoriaService`: `/api/auditoria/eventos`.
- `ReporteService`: ventas resumen, ventas por tienda/canal, pagos/comprobantes resumen, stock bajo.
- `TerminalService`: terminales anidadas por tienda y sync.
- `TiendaService`: tiendas, estado, online/offline.
- `DeliveryService`: repartidor, solicitudes, estados, ubicacion, seguimiento y admin basico.
- `OperacionesVentaService`: estado operativo, compensaciones, outbox.

## 4. Rutas nuevas/corregidas

Nuevas:
- `/cliente/seguimiento-delivery`
- `/admin/operaciones-ventas`
- `/admin/delivery`
- `/repartidor`
- `/repartidor/perfil`
- `/repartidor/solicitudes`
- `/repartidor/entrega-activa`
- `/repartidor/mis-entregas`

Corregidas funcionalmente:
- `/catalogo` consume productos publicos.
- `/productos/:id` consume detalle publico.
- `/login` redirige por rol real, incluido repartidor.

## 5. Pantallas nuevas

- Admin operaciones ventas: estado, compensaciones, reintento elegibles, outbox y procesar pendientes.
- Admin delivery: solicitudes, mis deliveries y busqueda de seguimiento por venta.
- Cliente seguimiento delivery: busqueda por ventaId y tabla de seguimiento.
- Repartidor perfil: datos y disponible/no disponible.
- Repartidor solicitudes: lista y aceptar.
- Repartidor entrega activa: estados y ubicacion.
- Repartidor mis entregas: tabla simple.

## 6. Endpoints conectados

Conectados en frontend:
- `/api/auth/login`
- `/api/auth/me`
- `/api/productos/publicos`
- `/api/productos/publicos/{id}`
- `/api/productos`
- `/api/categorias`
- `/api/inventario/tiendas/{tiendaId}/productos`
- `/api/inventario/tiendas/{tiendaId}/productos/{productoId}/stock`
- `/api/inventario/tiendas/{tiendaId}/productos/{productoId}/ingresos`
- `/api/inventario/movimientos`
- `/api/ventas`
- `/api/ventas/{id}`
- `/api/ventas/{id}/detalle`
- `/api/ventas/{id}/anular`
- `/api/ventas/{id}/confirmar-pago`
- `/api/ventas/online/rapida`
- `/api/ventas/online/rapida/{codigoSeguimiento}`
- `/api/pagos`
- `/api/pagos/{pagoId}`
- `/api/pagos/ventas/{ventaId}`
- `/api/pagos/{pagoId}/comprobante`
- `/api/pagos/{pagoId}/aprobar`
- `/api/pagos/{pagoId}/rechazar`
- `/api/pagos/online/rapida/{codigoSeguimiento}`
- `/api/pagos/online/rapida/{codigoSeguimiento}/{pagoId}/comprobante`
- `/api/comprobantes`
- `/api/comprobantes/{id}`
- `/api/comprobantes/ventas/{ventaId}`
- `/api/comprobantes/{id}/anular`
- `/api/comprobantes/{id}/representacion`
- `/api/auditoria/eventos`
- `/api/auditoria/eventos/{id}`
- `/api/reportes/ventas/resumen`
- `/api/reportes/ventas/por-tienda`
- `/api/reportes/ventas/por-canal`
- `/api/reportes/pagos/resumen`
- `/api/reportes/comprobantes/resumen`
- `/api/reportes/inventario/stock-bajo`
- `/api/tiendas`
- `/api/tiendas/{id}`
- `/api/tiendas/{id}/estado`
- `/api/tiendas/{id}/online`
- `/api/tiendas/{id}/offline`
- `/api/tiendas/{tiendaId}/terminales`
- `/api/tiendas/{tiendaId}/terminales/{terminalId}`
- `/api/tiendas/{tiendaId}/terminales/{terminalId}/sync`
- `/api/delivery/repartidor/perfil`
- `/api/delivery/repartidor/disponible`
- `/api/delivery/repartidor/no-disponible`
- `/api/delivery/repartidor/solicitudes-disponibles`
- `/api/delivery/solicitudes/{id}/aceptar`
- `/api/delivery/repartidor/entrega-activa`
- `/api/delivery/repartidor/mis-entregas`
- `/api/delivery/solicitudes/{id}/en-tienda`
- `/api/delivery/solicitudes/{id}/recogido`
- `/api/delivery/solicitudes/{id}/en-camino`
- `/api/delivery/solicitudes/{id}/entregado`
- `/api/delivery/solicitudes/{id}/fallido`
- `/api/delivery/repartidor/ubicacion`
- `/api/delivery/ventas/{ventaId}/seguimiento`
- `/api/ventas/operaciones/estado`
- `/api/ventas/compensaciones-pendientes`
- `/api/ventas/compensaciones-pendientes/reintentar-elegibles`
- `/api/ventas/outbox`
- `/api/ventas/outbox/procesar-pendientes`

## 7. Flujos funcionales cubiertos

- Login y token JWT.
- Hidratar usuario con `/api/auth/me`.
- Redireccion por rol ADMIN, ADMIN_TIENDA, VENDEDOR, CLIENTE y REPARTIDOR.
- Catalogo publico real.
- Detalle publico real.
- Carrito local.
- Checkout de venta online usando venta real.
- Registro/subida de voucher.
- Mis compras y comprobantes con servicios reales disponibles.
- Seguimiento delivery por venta.
- POS con productos, tiendas, terminales, stock y venta fisica.
- Admin inventario, auditoria, reportes y comprobantes con rutas corregidas.
- Admin operaciones de ventas/outbox.
- Admin delivery basico.
- Repartidor perfil, solicitudes, entrega activa, estados, ubicacion y mis entregas.

## 8. Validacion

Comandos ejecutados:
- `npm.cmd test`: OK. 1 archivo de test, 2 tests pasados.
- `npm.cmd run build`: OK. Bundle generado en `dist/libwill-front`.

No se hizo validacion runtime contra backend vivo desde navegador en esta fase. Si el Gateway no esta corriendo al probar, la UI muestra errores simples.

## 9. Pendientes

- Validar runtime con Gateway y usuarios DEV reales por rol.
- Confirmar filtros backend no explicitos, especialmente `clienteId` en ventas/comprobantes/pagos si algun endpoint no filtra como espera la UI.
- Revisar payload exacto de venta fisica/online si el backend responde 400 en runtime.
- Ajustar nombres de campos multipart de voucher si el backend exige otro nombre distinto de `archivo`.
- Mejorar manejo global de 401/403 si se requiere cierre automatico de sesion.
- Limpiar textos con codificacion mojibake heredada en varios HTML/TS cuando ya no haya presion funcional.

## 10. Recomendacion siguiente fase

Siguiente fase recomendada: validacion runtime DEV completa con backend levantado, registrando por pantalla los errores HTTP reales. No tocar backend salvo bloqueo confirmado. Ajustar payloads y filtros desde frontend segun respuesta del Gateway.

Estado final: FRONTEND FUNCIONAL MINIMO APTO para validacion runtime DEV.
