# VALIDACION RUNTIME FRONTEND LIBWILL

Fecha: 2026-06-29 18:49:04 -05:00
Frontend: D:\Aplicaciones_distribuidas\LibWill-Front
Backend: D:\Aplicaciones_distribuidas\LibWill-Microservicios
Gateway: http://localhost:7091
Frontend DEV: http://127.0.0.1:4200

## 1. Servicios backend levantados

Contenedores MySQL DEV levantados y healthy:

- mysql-auth-dev: 3315
- mysql-catalogo-dev: 3311
- mysql-tienda-dev: 3312
- mysql-inventario-dev: 3313
- mysql-venta-dev: 3314
- mysql-auditoria-dev: 3316
- mysql-delivery-dev: 3317

Procesos Java DEV levantados:

- config-server: 7071
- registry-server / Eureka: 7081
- gateway: 7091
- auth-service: 8041
- catalogo-service: 8081
- tienda-service: 8083
- inventario-service: 8085
- venta-service: 8087
- auditoria-service: 8089
- delivery-service: 8091

Gateway validado:

- GET http://localhost:7091/actuator/health -> 200

Eureka validado con estado UP para:

- AUTH-SERVICE
- CATALOGO-SERVICE
- TIENDA-SERVICE
- INVENTARIO-SERVICE
- VENTA-SERVICE
- AUDITORIA-SERVICE
- DELIVERY-SERVICE
- GATEWAY

Observacion runtime: en el primer arranque algunos servicios se lanzaron antes de que config-server/Eureka estuvieran listos. Se corrigio por reinicio ordenado de procesos, sin cambios de codigo backend.

## 2. Frontend levantado

Angular DEV levantado en:

- http://127.0.0.1:4200

Validacion HTTP:

- GET http://127.0.0.1:4200/ -> 200

## 3. Rutas frontend probadas

Todas respondieron 200 y sirvieron el shell Angular con `app-root`:

- /
- /catalogo
- /productos/101
- /login
- /cliente/compras
- /cliente/checkout
- /cliente/voucher/1
- /cliente/seguimiento-delivery
- /admin
- /admin/productos
- /admin/inventario
- /admin/ventas
- /admin/pagos
- /admin/comprobantes
- /admin/auditoria
- /admin/reportes
- /admin/operaciones-ventas
- /admin/delivery
- /pos
- /repartidor
- /repartidor/perfil
- /repartidor/solicitudes
- /repartidor/entrega-activa
- /repartidor/mis-entregas

Limitacion: el navegador Playwright local no tenia Chromium instalado y la webview del plugin Browser no adjunto en esta sesion. No se instalaron dependencias nuevas. La validacion de rutas se hizo por servidor Angular y la validacion funcional por llamadas reales al Gateway.

## 4. Usuarios y roles probados

Login y GET /api/auth/me OK:

- admin / admin123 -> 200, roles: ROLE_ADMIN, ROLE_REPARTIDOR
- admin.tienda / tienda123 -> 200, roles: ROLE_ADMIN_TIENDA
- vendedor / vendedor123 -> 200, roles: ROLE_VENDEDOR
- cliente / cliente123 -> 200, roles: ROLE_CLIENTE, ROLE_REPARTIDOR
- repartidor: se uso cliente / cliente123 segun ambiente DEV, roles: ROLE_CLIENTE, ROLE_REPARTIDOR

Correccion aplicada: el login frontend priorizaba ROLE_REPARTIDOR antes de ROLE_CLIENTE. Como el usuario DEV `cliente` tiene ambos roles, redirigia a /repartidor. Se cambio la prioridad para que ROLE_CLIENTE redirija a /cliente/compras, manteniendo acceso manual a rutas /repartidor si el usuario tiene ese rol.

Archivo corregido:

- D:\Aplicaciones_distribuidas\LibWill-Front\src\app\features\public\login\login.ts

## 5. Endpoints y flujos OK

Endpoints base por Gateway OK:

- GET /api/productos/publicos -> 200
- GET /api/productos/publicos/101 -> 200
- GET /api/productos -> 200
- GET /api/tiendas -> 200
- GET /api/tiendas/1/terminales -> 200
- GET /api/ventas -> 200
- GET /api/pagos -> 200
- GET /api/comprobantes -> 200
- GET /api/auditoria/eventos -> 200
- GET /api/reportes/ventas/resumen -> 200
- GET /api/ventas/operaciones/estado -> 200
- GET /api/ventas/outbox -> 200
- GET /api/delivery/repartidor/perfil -> 200
- GET /api/delivery/repartidor/solicitudes-disponibles -> 200
- GET /api/delivery/repartidor/entrega-activa -> 204 sin entrega activa
- GET /api/delivery/repartidor/mis-entregas -> 200

Flujos validados:

- Catalogo publico carga productos reales por /api/productos/publicos.
- Login devuelve accessToken y /api/auth/me carga usuario real.
- Admin puede consultar ventas, pagos, comprobantes, auditoria, reportes, operaciones, outbox.
- POS/vendedor crea venta fisica real:
  - POST /api/ventas
  - payload: tiendaId=1, terminalId=1, canalVenta=FISICA, tipoComprobante=TICKET, metodoPago=EFECTIVO, productoId=101, cantidad=1
  - resultado: 201, venta id 37, estado CONFIRMADA, estadoPago PAGADO.
- Repartidor cambia disponibilidad:
  - POST /api/delivery/repartidor/disponible -> 200
- Repartidor consulta solicitudes:
  - GET /api/delivery/repartidor/solicitudes-disponibles -> 200, lista vacia en este estado DEV.
- Repartidor consulta entrega activa:
  - GET /api/delivery/repartidor/entrega-activa -> 204, no hay entrega activa.
- Repartidor actualiza ubicacion:
  - POST /api/delivery/repartidor/ubicacion -> 200.

## 6. Errores encontrados

### 6.1 Redireccion cliente/repartidor

Pantalla afectada: /login

Causa: usuario DEV `cliente` tiene roles ROLE_CLIENTE y ROLE_REPARTIDOR. El frontend evaluaba ROLE_REPARTIDOR antes de ROLE_CLIENTE.

Correccion frontend aplicada:

- Priorizar ROLE_CLIENTE antes de ROLE_REPARTIDOR en `redirectAfterLogin()`.

Resultado:

- CLIENTE redirige a /cliente/compras.
- REPARTIDOR sigue pudiendo entrar a /repartidor si tiene rol.

### 6.2 Venta online autenticada con usuario seed cliente

Endpoint:

- POST /api/ventas

Payload probado:

```json
{
  "clienteId": 5,
  "tiendaId": 1,
  "canalVenta": "ONLINE",
  "tipoComprobante": "BOLETA",
  "metodoPago": "YAPE",
  "items": [{ "productoId": 101, "cantidad": 1 }]
}
```

Respuesta:

- status: 403
- body: `Un repartidor no puede operar como comprador`

Analisis:

- El backend esta aplicando regla de negocio documentada en FASE5.
- El usuario DEV `cliente` tiene tambien ROLE_REPARTIDOR.
- Se creo un usuario temporal por POST /api/auth/register y quedo con ROLE_CLIENTE puro, pero sin `clienteId`; por tanto el checkout frontend lo bloquea correctamente con mensaje de cliente no asociado.
- No se modifico backend ni base de datos.

Estado del flujo:

- Pantalla checkout esta conectada y envia contrato correcto.
- Runtime DEV no tiene credencial cliente limpia y enlazada para completar compra online desde frontend sin tocar backend/datos.

### 6.3 Voucher/pago cliente

No se completo pago/voucher cliente porque depende de una venta online creada por cliente limpio. El servicio/pantalla estan conectados, pero el flujo queda bloqueado por el punto 6.2 en datos DEV.

### 6.4 Aceptar entrega/cambiar estados

Las rutas y endpoints de repartidor estan conectados. En el estado DEV actual `solicitudes-disponibles` devuelve lista vacia y `entrega-activa` devuelve 204. Por tanto no se pudo aceptar ni avanzar estados de entrega en runtime sin generar previamente una venta online delivery valida.

## 7. Resultado de npm test

Comando:

```powershell
npm.cmd test
```

Resultado:

- OK
- Test Files: 1 passed
- Tests: 2 passed

## 8. Resultado de npm run build

Comando:

```powershell
npm.cmd run build
```

Resultado:

- OK
- Application bundle generation complete
- Output: D:\Aplicaciones_distribuidas\LibWill-Front\dist\libwill-front

## 9. Limpieza final

Limpieza ejecutada al cierre de la validacion:

- Frontend Angular detenido: proceso node/ng de LibWill-Front finalizado.
- Backend Java detenido: sin procesos java.exe con LibWill-Microservicios.
- Contenedores DEV detenidos: mysql-auth-dev, mysql-catalogo-dev, mysql-tienda-dev, mysql-inventario-dev, mysql-venta-dev, mysql-auditoria-dev, mysql-delivery-dev.
- Confirmacion `docker ps`: vacio.
- Confirmacion procesos Java LibWill: sin resultados.
- Confirmacion procesos ng/node frontend levantados manualmente: sin resultados.

## 10. Estado final

Estado: FRONTEND RUNTIME APTO CON OBSERVACION DE DATOS DEV.

Justificacion:

- Backend completo levantado y registrado en Eureka.
- Gateway operativo.
- Frontend Angular levantado.
- Rutas requeridas sirven la app.
- Login, JWT y /api/auth/me funcionan.
- Endpoints reales principales responden por Gateway.
- POS crea venta fisica real.
- Admin consulta ventas, pagos, comprobantes, auditoria, reportes, operaciones/outbox.
- Repartidor consulta perfil/solicitudes/entrega y actualiza disponibilidad/ubicacion.
- Tests y build OK.

Observacion bloqueante de flujo cliente completo:

- El ambiente DEV no expone una credencial de CLIENTE puro enlazado a `clienteId` para compra online. El usuario seed `cliente` tiene ROLE_REPARTIDOR y el backend rechaza compras por regla de negocio. Para una validacion E2E cliente completa se recomienda agregar/seedear una credencial DEV cliente pura con ficha cliente enlazada, o documentar oficialmente la credencial temporal usada en FASE5.

