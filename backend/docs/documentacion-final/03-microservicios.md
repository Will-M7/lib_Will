# Microservicios

## config-server

- Puerto DEV/PROD: `7071`.
- Funcion: centraliza configuracion YAML de los servicios.
- Importancia: evita duplicar configuracion y permite cambiar parametros por perfil.

## registry-server

- Puerto DEV/PROD: `7081`.
- Tecnologia: Eureka.
- Funcion: permite que los microservicios se registren y se descubran por nombre logico.

## gateway

- Puerto DEV/PROD: `7091`.
- Funcion: entrada unica al backend.
- Responsabilidades: rutas, CORS, validacion JWT y reenvio a servicios registrados en Eureka.
- Rutas principales:
  - `/api/auth/**` -> `auth-service`
  - `/api/clientes/**` -> `auth-service`
  - `/api/productos/**` -> `catalogo-service`
  - `/api/categorias/**` -> `catalogo-service`
  - `/api/tiendas/**` -> `tienda-service`
  - `/api/inventario/**` -> `inventario-service`
  - `/api/ventas/**` -> `venta-service`
  - `/api/pagos/**` -> `venta-service`
  - `/api/comprobantes/**` -> `venta-service`
  - `/api/reportes/ventas/**` -> `venta-service`
  - `/api/reportes/pagos/**` -> `venta-service`
  - `/api/reportes/comprobantes/**` -> `venta-service`
  - `/api/reportes/inventario/**` -> `inventario-service`
  - `/api/auditoria/**` -> `auditoria-service`

## auth-service

- Puerto DEV: `8041`.
- Puerto PROD: `8042`.
- Base: `db_auth`.
- Funciones:
  - login;
  - registro;
  - emision de JWT;
  - usuarios;
  - roles;
  - clientes comerciales.
- Endpoints principales:
  - `/api/auth/login`
  - `/api/auth/register`
  - `/api/auth/me`
  - `/api/clientes`

Usuario y Cliente no son lo mismo. Un usuario tiene login, password y roles. Un cliente representa comprador, persona o empresa, y puede no tener login.

## catalogo-service

- Puerto DEV: `8081`.
- Puerto PROD: `8082`.
- Base: `db_catalogo`.
- Dominio oficial: Producto.
- Endpoints:
  - `/api/productos`
  - `/api/categorias`

Los productos se clasifican por tipo; `TipoProducto.LIBRO` representa una categoria de producto.

## tienda-service

- Puerto DEV: `8083`.
- Puerto PROD: `8084`.
- Base: `db_tiendas`.
- Funciones:
  - tiendas;
  - terminales POS;
  - zonas de cobertura;
  - estados `ACTIVA`, `INACTIVA`, `OFFLINE`, `MANTENIMIENTO`.
- Regla clave: si una tienda esta `OFFLINE`, no atiende ventas online.

## inventario-service

- Puerto DEV: `8085`.
- Puerto PROD: `8086`.
- Base: `db_inventario`.
- Funciones:
  - stock por `productoId + tiendaId`;
  - ingresos;
  - descuentos;
  - reservas;
  - liberacion de reservas;
  - confirmacion de reservas;
  - reposicion por anulacion;
  - historial de movimientos;
  - reportes de stock bajo y movimientos.
- Idempotencia:
  - `operacionId + lineaId + productoId + tiendaId + tipoMovimiento`.

## venta-service

- Puerto DEV: `8087`.
- Puerto PROD: `8088`.
- Base: `db_venta`.
- Funciones:
  - venta fisica;
  - venta online;
  - reserva por 1 hora;
  - confirmacion de pago online;
  - expiracion manual y automatica de reservas;
  - anulacion;
  - lineas separadas con `lineaId`;
  - pagos DEV con voucher;
  - comprobantes internos DEV;
  - reportes basicos de ventas, pagos y comprobantes.
- Estados de venta:
  - `PENDIENTE_PAGO`
  - `CONFIRMADA`
  - `ANULADA`
  - `EXPIRADA`
  - `FALLIDA`
  - `COMPENSACION_PENDIENTE`
- Estados de pago:
  - `PENDIENTE`
  - `EN_REVISION`
  - `APROBADO`
  - `RECHAZADO`
  - `PAGADO`
  - `FALLIDO`
  - `EXPIRADO`

## auditoria-service

- Puerto DEV: `8089`.
- Puerto PROD: `8089`.
- Base: `db_auditoria`.
- Funciones:
  - recepcion centralizada de eventos;
  - consulta administrativa con filtros;
  - trazabilidad best-effort de auth, catalogo, tienda, inventario y venta.
- Endpoints:
  - `/api/auditoria/eventos`
  - `/api/auditoria/eventos/{id}`
