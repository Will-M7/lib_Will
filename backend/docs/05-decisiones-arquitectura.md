# Decisiones de arquitectura

## DA-001: Microservicios por dominio

El sistema se divide por capacidades de negocio, no por tablas. Cada servicio es propietario
de sus reglas y datos.

## DA-002: Retiro de Cliente Service

`cliente-service` fue retirado como servicio independiente en la Fase 3. Su codigo,
configuraciones, rutas operativas y observabilidad fueron eliminados. Gateway y Ventas
consumen el modulo de clientes de Auth.

`db_cliente` queda fuera de operacion como respaldo legacy temporal. No debe recibir
escrituras nuevas. Su eliminacion requiere respaldo verificado y una decision operativa
separada.

## DA-003: Clientes dentro de Auth

Los datos basicos de clientes comerciales pasaran a `auth-service`, pero usuarios internos y
clientes comerciales seguiran siendo conceptos, entidades y tablas diferentes.

No todos los clientes tienen login. En el futuro un usuario podra asociarse opcionalmente a
un cliente.

## DA-004: Catalogo de Productos

El servicio oficial es `catalogo-service` y opera con el agregado `Producto`.

- `/api/productos` es la ruta oficial.
- `LIBRO` es solamente un valor de `tipoProducto` para datos bibliograficos opcionales.
- La entidad, repositorio, servicio y DTOs principales usan `Producto`.
- La tabla de catalogo anterior fue migrada a `productos` conservando IDs.
- La carpeta, artifact, aplicacion Spring, Eureka, Gateway, Feign y Prometheus usan
  `catalogo-service`.

La Fase 4.2 cerro la migracion de los consumidores:

- Inventario usa `StockProducto`, `productoId` y columnas `producto_id`.
- Ventas usa `productoId` y `nombreProductoSnapshot`.
- No existe un dominio alternativo al producto. `LIBRO` solo es una clasificacion de
  `TipoProducto`.

El stock no forma parte del Catalogo. Catalogo administra identidad, clasificacion,
presentacion, precios, datos tributarios y visibilidad; Inventario administra existencias.

## DA-005: Inventario por tienda

Inventario maneja la combinacion `productoId + tiendaId`, con stock disponible, reservado,
minimo y movimientos por tienda.

Desde la Fase 7.1, Inventario no expone contratos legacy por solo `productoId`. Las consultas,
ingresos, reservas, descuentos y liberaciones deben incluir `tiendaId`.

Desde la Fase 8, Inventario registra `operacionId` en movimientos. Si recibe otra vez el
mismo `operacionId + productoId + tiendaId + tipoMovimiento`, devuelve el stock actual sin
aplicar un segundo descuento, reserva o liberacion.

Desde la Fase 9, Inventario expone `POST /api/inventario/reponer` para devolver stock por
anulaciones o compensaciones controladas. La reposicion registra el movimiento
`REPOSICION` y usa la misma llave idempotente:
`operacionId + productoId + tiendaId + tipoMovimiento`.

Desde la Fase 10, la idempotencia de Inventario incluye `lineaId`:
`operacionId + lineaId + productoId + tiendaId + tipoMovimiento`. Esto permite vender el
mismo producto en dos lineas distintas sin que la segunda sea interpretada como duplicado.
Tambien se agrega `POST /api/inventario/confirmar-reserva` para convertir una reserva en
salida definitiva cuando se confirma el pago online.

## DA-006: Contexto obligatorio de una venta

Ventas debe manejar:

- `tiendaId`
- `terminalId`
- `operacionId`

Estos datos permiten trazabilidad, sincronizacion offline e idempotencia.

Desde la Fase 7, `venta-service` registra `tiendaId` de forma obligatoria y `terminalId`
como dato opcional. El descuento de stock se realiza contra Inventario usando la tienda de
la venta.

Desde la Fase 8, `venta-service` acepta o genera `operacionId`. Si recibe una solicitud con
un `operacionId` ya registrado, devuelve la venta existente y no vuelve a llamar a
Inventario.

Desde la Fase 9, una venta creada correctamente queda `CONFIRMADA`. Al anular, Ventas llama
a Inventario para reponer cada item antes de marcar la venta como `ANULADA`. Si la venta ya
esta anulada, devuelve la venta existente y no intenta reponer stock otra vez.

Desde la Fase 10, Ventas distingue `canalVenta=FISICA` y `canalVenta=ONLINE`. La venta
fisica descuenta stock inmediatamente y queda `CONFIRMADA/PAGADO`. La venta online reserva
stock por una hora y queda `PENDIENTE_PAGO/PENDIENTE`; luego puede confirmar pago o expirar
la reserva de forma manual. Los items ya no se consolidan: cada linea conserva su `lineaId`.

Desde la Fase 11, `venta-service` expira automaticamente reservas online vencidas cada 5
minutos. Tambien existe el endpoint administrativo
`POST /api/ventas/expirar-reservas-vencidas` para ejecutar el proceso manualmente. No hay
pasarela real de pagos ni eventos asincronos todavia.

## DA-007: Tienda offline

Si una tienda esta OFFLINE, no atiende ventas online y su stock no se ofrece en la web. Solo
vuelve al canal online cuando esta conectada y sincronizada.

## DA-008: Tienda Service

`tienda-service` es el propietario de tiendas, terminales POS y zonas de cobertura.
La Fase 5 crea sus contratos y persistencia inicial, pero Inventario y Ventas todavia no
dependen de `tiendaId`.

Las terminales y zonas pertenecen al mismo dominio de Tiendas, por lo que pueden usar
relaciones internas dentro de `db_tiendas`. No se agregan referencias entre bases de datos de
microservicios distintos.

Una tienda en estado `OFFLINE` siempre queda con `atiendeOnline=false`. Para volver al canal
online debe cambiar a `ACTIVA` mediante el contrato del servicio.

## DA-009: Servicios diferidos

Pedidos Online, Envios, Reportes y Pagos como servicio separado quedan para fases futuras.
No se crearan hasta que exista una necesidad de dominio y operacion concreta.

## DA-010: Facturacion

El comprobante simple puede vivir temporalmente dentro de Ventas. `facturacion-service` se
separara cuando se implemente facturacion electronica real, incluyendo series, correlativos,
integracion fiscal, reintentos y seguimiento de estados.

## DA-011: Integridad entre microservicios

No se implementan foreign keys entre bases de datos de servicios distintos. Los IDs externos
son referencias logicas y se validan mediante contratos de servicio, eventos o
reconciliacion.

## DA-012: Migraciones de base de datos

Cada microservicio es propietario de sus migraciones Flyway y las empaqueta en
`src/main/resources/db/migration`.

La operacion del esquema sigue este orden:

1. Docker o la plataforma levanta la base de datos.
2. Flyway aplica migraciones versionadas.
3. Hibernate valida el resultado con `ddl-auto: validate`.

No se usa `ddl-auto: update` en DEV ni PROD para Auth, Catalogo, Inventario y Ventas. Los cambios de
esquema deben quedar registrados como migraciones reproducibles.

Durante la adopcion de bases creadas previamente por Hibernate se usa
`baseline-on-migrate: true` con version 1. La opcion se retirara cuando todos los ambientes
tengan historial Flyway.

Las migraciones que cruzan bases de microservicios, como copiar clientes desde `db_cliente`
hacia `db_auth`, son procesos operativos manuales y no migraciones automaticas del arranque.

Catalogo adopta Flyway con una V1 que representa el esquema historico y una V2 que crea
`productos`, migra los registros de `libros` conservando IDs y elimina la tabla legacy.
`baseline-on-migrate: true` con version 1 es temporal para bases existentes sin historial.

Inventario adopta Flyway con una V1 historica para instalaciones nuevas, una V2 que
renombra la tabla y columnas de stock y movimientos al vocabulario de Producto, una V3 que
agrega `tienda_id`, una V4 que agrega `operacion_id` a movimientos y una V5 que permite el
tipo `REPOSICION`, y una V6 que agrega `linea_id` a movimientos. Ventas aplica una V3 que
renombra las columnas de sus items, una V4 que agrega tienda/terminal, una V5 que agrega
`operacion_id`, una V6 que agrega datos de anulacion, una V7 que agrega `linea_id` a items y
una V8 que agrega canal y estado de pago. Las migraciones conservan IDs y datos existentes.
