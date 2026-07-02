# Inventario de microservicios

| Microservicio | Puerto DEV | Puerto PROD | Base de datos | Responsabilidad | Estado actual | Cambios pendientes |
|---|---:|---:|---|---|---|---|
| `config-server` | 7071 | 7071 | No aplica | Configuracion centralizada | Existe | Limpiar configuraciones heredadas en una fase posterior |
| `registry-server` / Eureka | 7081 | 7081 | No aplica | Registro y descubrimiento | Existe | Restringir acceso y completar monitoreo |
| `gateway` | 7091 | 7091 | No aplica | Entrada principal, rutas y JWT | Existe | Mejorar autorizacion por rol y evitar acceso directo a backends |
| `auth-service` | 8041 | 8042 | `db_auth` | Login, JWT, usuarios, roles y clientes comerciales | Existe; propietario de clientes | Mantener separados Usuario y Cliente |
| `catalogo-service` | 8081 | 8082 | `db_catalogo` | Catalogo de productos y categorias | Existe; nombre tecnico definitivo | Completar pruebas end-to-end |
| `inventario-service` | 8085 | 8086 | `db_inventario` | Stock, reservas y movimientos por producto y tienda | Existe; idempotencia por `operacionId + lineaId`, reserva, confirmacion, liberacion y reposicion | Concurrencia avanzada y saga |
| `venta-service` | 8087 | 8088 | `db_venta` | Ventas fisicas y online por tienda | Existe; maneja canal, pago, reservas online y lineas separadas | Scheduler de expiracion y pasarela real de pagos |
| `tienda-service` | 8083 | 8084 | `db_tiendas` | Tiendas, terminales POS y zonas de cobertura | Existe; usado por Inventario y Ventas | Validar pertenencia de `terminalId` a la tienda |
| `facturacion-service` | Por definir | Por definir | `db_facturacion` | Facturacion electronica | Futuro | Crear solo cuando se implemente integracion fiscal real |

## Estado de transicion

- El servicio, discovery, Gateway, Feign y observabilidad usan `catalogo-service`.
- El dominio principal es `Producto` y `/api/productos` es la unica ruta de catalogo.
- `LIBRO` existe unicamente como valor de `tipoProducto`, no como dominio ni endpoint.
- La Fase 4.2 completo la migracion: Inventario y Ventas usan `productoId`,
  `StockProducto` y `nombreProductoSnapshot`.
- La Fase 6 adapta Inventario para manejar stock por `productoId + tiendaId`.
- La Fase 7.1 retira los endpoints legacy de Inventario; las operaciones requieren
  `tiendaId`.
- La Fase 7 adapta Ventas para registrar `tiendaId`, aceptar `terminalId` opcional y
  descontar stock de Inventario usando la tienda indicada.
- La Fase 8 agrega `operacionId` en Ventas e Inventario para evitar descuentos duplicados
  ante reintentos basicos.
- La Fase 9 agrega anulacion de venta con reposicion idempotente de stock mediante
  `POST /api/inventario/reponer`.
- La Fase 10 separa venta `FISICA` y `ONLINE`: la fisica descuenta stock; la online reserva
  por 1 hora, confirma pago manualmente o libera reserva por expiracion.
- Inventario adopto Flyway y Hibernate valida el esquema con `ddl-auto: validate`.
- El stock no pertenece a Catalogo; pertenece exclusivamente a Inventario.
- Gateway envia `/api/clientes/**` a `auth-service`.
- Venta Service consulta clientes en `auth-service` conservando la ruta `/api/clientes/**`.
- `cliente-service` fue retirado en la Fase 3. Sus rutas y consumidores apuntan a
  `auth-service`.
- `db_cliente` no forma parte de la operacion. Se conserva temporalmente como respaldo
  legacy en el volumen Docker `libwill-cliente-dev_mysql_cliente_dev_data`; su contenedor
  DEV queda detenido para evitar escrituras.
- `tienda-service` fue creado en la Fase 5 como propietario de tiendas, terminales POS y
  zonas de cobertura. Inventario y Ventas lo consultan para validar tiendas.
