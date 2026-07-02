# Uso Del Sistema

## Login

El login se realiza en `POST /api/auth/login`. La respuesta entrega un JWT que el frontend envia como `Authorization: Bearer <token>`.

## Roles

- `ROLE_ADMIN`: administra globalmente.
- `ROLE_ADMIN_TIENDA`: administra tiendas asignadas.
- `ROLE_VENDEDOR`: opera POS y ventas dentro de tiendas asignadas.
- `ROLE_CLIENTE`: compra online, paga y consulta sus comprobantes.
- `ROLE_REPARTIDOR`: gestiona solicitudes y entregas delivery.

## Flujo Cliente

1. Explora catalogo publico.
2. Agrega productos al carrito.
3. Inicia sesion o usa usuario DEV cliente.
4. Ejecuta checkout.
5. Registra pago y sube voucher.
6. Consulta compras, comprobantes y seguimiento delivery.

## Flujo Administrador

1. Inicia sesion como admin.
2. Gestiona productos, categorias, tiendas, terminales e inventario.
3. Revisa ventas, pagos, comprobantes, auditoria y reportes.
4. Aprueba o rechaza pagos DEV.

## Flujo Vendedor POS

1. Inicia sesion como vendedor.
2. Entra a `/pos`.
3. Selecciona tienda, terminal, cliente y productos.
4. Registra venta fisica.
5. El sistema descuenta stock y deja la venta confirmada.

## Flujo Admin Tienda

Opera como administrador acotado a sus tiendas asignadas por JWT. Puede gestionar informacion operativa, ventas, pagos e inventario dentro de su alcance.

## Flujo Repartidor

1. Inicia sesion con rol repartidor.
2. Revisa perfil.
3. Cambia disponibilidad.
4. Consulta solicitudes disponibles.
5. Acepta una entrega y cambia estados: en tienda, recogido, en camino, entregado o fallido.
