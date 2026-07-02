# LibWill E2E DEV

Este checklist valida el flujo distribuido por Gateway usando los datos demo del Bloque B1.

## Archivos

- `docs/postman/libwill-e2e.postman_collection.json`
- `docs/postman/libwill-dev.postman_environment.json`

## Usuarios DEV

| Usuario | Password | Rol |
|---|---|---|
| `admin` | `admin123` | `ROLE_ADMIN` |
| `admin.tienda` | `LibWillTienda2026!` | `ROLE_ADMIN_TIENDA` |
| `vendedor` | `vendedor123` | `ROLE_VENDEDOR` |
| `cliente` | `LibWillCliente2026!` | `ROLE_CLIENTE` |

Estas credenciales son solo para `dev`. No se siembran en `prod`. En el volumen DEV activo, `admin` y `vendedor` conservan las credenciales historicas anteriores; el environment Postman refleja ese estado operativo real.

## Alcance C2.1 En Auth/JWT

Desde C2.1, `auth-service` agrega alcance al login y a `GET /api/auth/me`:

- `usuarioId`: identificador interno del usuario autenticado.
- `clienteId`: identificador del cliente asociado cuando el usuario representa a un comprador.
- `tiendaIds`: tiendas activas asociadas al usuario cuando aplica para `ROLE_ADMIN_TIENDA` o `ROLE_VENDEDOR`.

Relaciones demo:

- `admin`: `ROLE_ADMIN`, acceso global, sin restriccion de tienda en el token.
- `admin.tienda`: `ROLE_ADMIN_TIENDA`, asociado a `tiendaId=1`.
- `vendedor`: `ROLE_VENDEDOR`, asociado a `tiendaId=1`.
- `cliente`: `ROLE_CLIENTE`, asociado al cliente demo DNI `76543210`.

El modelo sigue permitiendo clientes sin usuario para compras o registros administrativos sin cuenta.

## Datos Demo Esperados

Los IDs listados son controlados por los seeders `dev` de catálogo y tienda para mantener consistencia con inventario. La colección Postman intenta refrescarlos desde respuestas reales por SKU, documento, código de tienda y código de terminal antes de usarlos.

- Categorias: `1 Libros`, `2 Papeleria`.
- Productos:
  - `101 / LIB-DEMO-001`: producto `TipoProducto.LIBRO`, visible web y activo.
  - `102 / PAP-DEMO-001`: papeleria visible web y activo.
  - `103 / FIS-DEMO-001`: producto solo tienda fisica, activo.
  - `104 / INA-DEMO-001`: producto inactivo para pruebas negativas.
- Tiendas:
  - `1 / TDA-CENTRAL`: activa y online.
  - `2 / TDA-NORTE`: offline.
- Terminales:
  - `1 / POS-CAJA-01`: Tienda Central.
  - `2 / POS-CAJA-02`: Tienda Norte.
- Cliente demo: DNI `76543210`.
- Stock inicial:
  - producto `101`, tienda `1`: disponible `30`, minimo `5`.
  - producto `102`, tienda `1`: disponible `40`, minimo `8`.
  - producto `103`, tienda `1`: disponible `15`, minimo `3`.
  - producto `101`, tienda `2`: disponible `8`, minimo `2`.

## Orden De Levantamiento

1. Levantar `config-server`.
2. Levantar `registry-server`.
3. Levantar `gateway`.
4. Levantar bases MySQL DEV de cada servicio.
5. Levantar `auth-service`, `catalogo-service`, `tienda-service`, `inventario-service`, `venta-service` y `auditoria-service` con perfil `dev`.

Si Docker no esta activo, levanta MySQL localmente con los puertos DEV configurados o espera a tener Docker Desktop disponible. No hay validacion Docker automatica en este checklist.

## Orden En Postman

1. Importar environment `LibWill DEV`.
2. Importar collection `LibWill E2E DEV`.
3. Seleccionar environment `LibWill DEV`.
4. Ejecutar la coleccion completa en orden.

Todas las llamadas funcionales pasan por `{{gateway_url}}`, normalmente `http://localhost:7091`.

## Interpretacion De Stock

- `cantidadDisponible`: unidades libres para venta inmediata.
- `cantidadReservada`: unidades retenidas por ventas online pendientes.
- `disponibilidadEfectiva`: disponible menos reservado.

Venta fisica descuenta `cantidadDisponible`. Venta online aumenta `cantidadReservada`; al confirmar pago reduce disponible y libera la reserva. Al expirar o anular pendiente se libera la reserva.

## Reglas B2 De Tienda, Terminal Y Canal

- Venta fisica requiere `tiendaId` y `terminalId`.
- La terminal debe existir, pertenecer a la tienda y estar activa.
- Venta fisica se permite en tienda `ACTIVA` u `OFFLINE`; `OFFLINE` representa operacion POS/local sin venta online.
- Venta fisica se bloquea si la tienda esta `INACTIVA` o `MANTENIMIENTO`.
- Venta online requiere `tiendaId` y no debe enviar `terminalId`.
- Venta online solo se permite si la tienda esta `ACTIVA` y `atiendeOnline=true`.
- Producto inactivo no se vende en ningun canal.
- Producto con `visibleWeb=false` puede venderse fisicamente, pero no online.

La coleccion incluye casos negativos para: fisica sin terminal, terminal inexistente, terminal de otra tienda, online con terminal, online en tienda offline, producto inactivo y producto no visible web en online.

## Matriz C1 De Seguridad Por Roles

El Gateway valida JWT y autoriza por rutas usando el claim `roles`. `venta-service` tambien valida JWT para aplicar la regla especial dependiente de `canalVenta`.

| Recurso | ROLE_ADMIN | ROLE_ADMIN_TIENDA | ROLE_VENDEDOR | ROLE_CLIENTE |
|---|---:|---:|---:|---:|
| `POST /api/auth/login` | Publico | Publico | Publico | Publico |
| `POST /api/auth/register` | Publico | Publico | Publico | Publico |
| `GET /api/auth/me` | Si | Si | Si | Si |
| `/api/auth/admin/**` | Si | No | No | No |
| `GET /api/productos/**`, `GET /api/categorias/**` | Si | Si | Si | Si |
| Crear/editar/eliminar productos o categorias | Si | No | No | No |
| `GET /api/tiendas/**` | Si | Si | Si | No |
| `GET /api/tiendas/{id}/zonas/**` | Si | Si | Si | Si |
| Crear/editar tiendas | Si | No | No | No |
| Marcar tienda online/offline | Si | Si | No | No |
| Crear terminales o zonas | Si | Si | No | No |
| `GET /api/inventario/**/stock` | Si | Si | Si | Si |
| `GET /api/inventario/**/movimientos` | Si | Si | No | No |
| Ingresos/reposicion/liberar reserva | Si | Si | No | No |
| Confirmar reserva | Si | Si | Si | No |
| `POST /api/inventario/descontar` | Si | Si | Si | No |
| `POST /api/inventario/reservar` | Si | Si | No | Si |
| `GET /api/ventas` | Si | Si | Si | No |
| `POST /api/ventas` FISICA | Si | Si | Si | No |
| `POST /api/ventas` ONLINE | Si | No | No | Si |
| Confirmar pago/anular venta | Si | Si | Si | No |
| Expirar reservas | Si | Si | No | No |

## Alcance C2.2

C2.2 aplica los claims de alcance en servicios que ya validan JWT:

- `mi tienda`: `ROLE_ADMIN_TIENDA` y `ROLE_VENDEDOR` solo pueden operar ventas de tiendas incluidas en `tiendaIds`.
- `mi cliente`: `ROLE_CLIENTE` solo puede usar el `clienteId` asociado en su JWT.
- `mi venta`: `ROLE_CLIENTE` solo puede consultar o anular ventas cuyo `clienteId` coincide con su JWT.

Reglas activas en `venta-service`:

- `ROLE_ADMIN` registra, consulta, confirma, anula y expira ventas de cualquier tienda.
- `ROLE_ADMIN_TIENDA` registra venta fisica, consulta, confirma, anula y expira reservas solo para sus `tiendaIds`.
- `ROLE_VENDEDOR` registra venta fisica, consulta, confirma y anula solo para sus `tiendaIds`.
- `ROLE_CLIENTE` registra venta online solo con su propio `clienteId`.
- `ROLE_CLIENTE` consulta solo sus ventas.
- `ROLE_CLIENTE` puede anular solo ventas online propias, respetando los estados ya definidos por venta.
- `ROLE_CLIENTE` no confirma pago ni expira reservas manualmente.

Reglas activas en `auth-service`:

- `ROLE_ADMIN` y `ROLE_ADMIN_TIENDA` pueden consultar clientes segun la politica C1.
- `ROLE_CLIENTE` puede consultar `GET /api/clientes/{id}` solo cuando `{id}` coincide con su `clienteId`.
- `ROLE_CLIENTE` no puede consultar clientes por documento ni listar clientes.

Limitaciones para C2.3: `tienda-service` sigue protegido principalmente por Gateway. `inventario-service` ya valida JWT como resource server para proteger reportes y operaciones administrativas basicas. Las llamadas internas de `venta-service` hacia inventario conservan la propagacion de `Authorization`; por eso `ROLE_CLIENTE` puede consultar stock basico durante venta online y `ROLE_VENDEDOR` puede confirmar reserva cuando aprueba un pago dentro de su tienda.

La coleccion incluye casos negativos de seguridad para: acceso sin token, cliente/vendedor intentando crear producto, cliente intentando venta fisica, vendedor intentando venta online, cliente intentando confirmar pago, cliente intentando anular venta ajena, cliente consultando cliente ajeno, cliente creando venta online con `clienteId` ajeno, vendedor intentando vender en tienda fuera de `tiendaIds` y encargado intentando operar una venta fuera de alcance.

## Idempotencia

La coleccion repite una venta con el mismo `operacionId`. El resultado esperado es que `venta-service` devuelva la venta ya creada y que Inventario no aplique un segundo descuento.

Para repetir manualmente:

1. Restablece el valor de `operacion_id` si quieres una nueva venta.
2. Conserva el mismo `operacion_id` si quieres probar idempotencia.
3. Consulta stock antes y despues para confirmar que no hay doble movimiento.

## Concurrencia D1

`inventario-service` usa bloqueo optimista sobre `StockProducto` mediante `@Version`. Si dos operaciones intentan modificar el mismo stock al mismo tiempo, el servicio reintenta la operacion de forma corta y controlada. Si el conflicto no puede resolverse, responde `409 Conflict` con el mensaje:

`El stock fue modificado por otra operacion. Intente nuevamente.`

La idempotencia de inventario se mantiene por la combinacion `operacionId + lineaId + productoId + tiendaId + tipoMovimiento`, respaldada por un indice unico en base de datos. Si dos requests identicos llegan al mismo tiempo, no deben duplicar movimientos ni aplicar doble descuento/reserva/reposicion.

Postman no es ideal para probar carreras reales porque ejecuta requests de forma secuencial en la coleccion. Para una prueba manual aproximada, envia dos requests iguales o dos descuentos/reservas sobre stock bajo desde dos pestañas o runners en paralelo y luego consulta:

- `GET {{gateway_url}}/api/inventario/tiendas/{{tienda_central_id}}/productos/{{producto_libro_id}}/stock`
- `GET {{gateway_url}}/api/inventario/tiendas/{{tienda_central_id}}/productos/{{producto_libro_id}}/movimientos`

Las pruebas reales de carrera estan automatizadas en `inventario-service` con `ExecutorService` y `CountDownLatch`: dos descuentos concurrentes, dos reservas concurrentes y dos operaciones identicas concurrentes.

## Scheduler Lock D2

`venta-service` usa ShedLock con JDBC/MySQL para que el scheduler de expiracion de reservas online vencidas se ejecute en una sola instancia a la vez. Esto evita que, en un despliegue con multiples replicas de `venta-service`, todas intenten expirar las mismas reservas simultaneamente.

Flyway crea la tabla `shedlock` en la base de datos de venta. Esa tabla guarda el nombre del lock, hasta cuando esta tomado, cuando se tomo y que instancia lo tomo. El lock del job programado se llama:

`libwill-venta-expirar-reservas-vencidas`

Propiedades configurables:

- `libwill.ventas.reservas.scheduler-enabled`: habilita o deshabilita el scheduler.
- `libwill.ventas.reservas.fixed-delay-ms`: frecuencia entre ejecuciones.
- `libwill.ventas.reservas.initial-delay-ms`: espera inicial al arrancar.
- `libwill.ventas.reservas.lock-at-most-for`: limite maximo de retencion del lock si la instancia muere.
- `libwill.ventas.reservas.lock-at-least-for`: tiempo minimo de retencion para evitar ejecuciones demasiado seguidas.

Valores DEV/PROD actuales:

- `scheduler-enabled=true`
- `fixed-delay-ms=300000`
- `initial-delay-ms=60000`
- `lock-at-most-for=PT10M`
- `lock-at-least-for=PT30S`

Cuando Docker este disponible, una verificacion manual razonable es levantar dos instancias de `venta-service` contra la misma base `db_venta`, esperar una ventana del scheduler y revisar que solo una instancia actualice el registro de `shedlock` para ese ciclo. El endpoint manual `POST {{gateway_url}}/api/ventas/expirar-reservas-vencidas` sigue disponible para pruebas controladas; el lock D2 protege el job programado, no reemplaza ese endpoint.

## Consistencia Venta-Inventario D3

`venta-service` no usa transacciones distribuidas con `inventario-service`. D3 reduce el riesgo de fallos parciales con una saga ligera local:

1. Valida tienda, terminal, cliente, productos y stock.
2. Guarda la venta como `REGISTRADA`.
3. Procesa inventario linea por linea.
4. Si todo termina bien:
   - venta fisica queda `CONFIRMADA` y `PAGADO`;
   - venta online queda `PENDIENTE_PAGO` y `PENDIENTE`.
5. Si inventario falla:
   - compensa solo las lineas ya procesadas;
   - venta fisica repone stock descontado;
   - venta online libera reservas ya creadas;
   - la venta queda `FALLIDA` si la compensacion termina bien;
   - la venta queda `COMPENSACION_PENDIENTE` si alguna compensacion falla.

Los estados tecnicos `FALLIDA` y `COMPENSACION_PENDIENTE` no representan una venta comercial exitosa. Sirven para trazabilidad y revision operativa. Si se repite el mismo `operacionId` de una venta fallida, el sistema no crea otra venta; devuelve error controlado para evitar duplicados.

Los errores esperados desde inventario, incluyendo conflicto de concurrencia `409`, stock insuficiente o servicio no disponible, se devuelven como errores de negocio controlados desde `venta-service`. No se intenta 2PC ni outbox completo en D3.

Postman no simula bien fallos parciales entre lineas sin apagar servicios o forzar errores. Para probar manualmente:

- Apaga `inventario-service` y registra una venta para validar error controlado.
- Usa stock insuficiente para validar rechazo de inventario.
- Ejecuta requests concurrentes sobre stock bajo para provocar un `409` desde inventario.
- Consulta `GET {{gateway_url}}/api/ventas` con un usuario autorizado y revisa si alguna venta quedo `FALLIDA` o `COMPENSACION_PENDIENTE`.

Las pruebas automatizadas de `venta-service` cubren: venta fisica y online exitosas, fallo en primera linea, fallo en linea posterior, compensacion fisica, compensacion online, compensacion fallida e idempotencia con `operacionId` fallido.

## Paso E Auditoria

LibWill centraliza eventos de auditoria en `auditoria-service`. El objetivo es responder quien hizo que, cuando, desde que servicio, sobre que entidad, con que operacion y con que resultado. La auditoria es best-effort: si `auditoria-service` esta caido, la operacion principal no debe fallar.

`auditoria-service` expone:

- `POST {{gateway_url}}/api/auditoria/eventos`: recepcion de eventos.
- `GET {{gateway_url}}/api/auditoria/eventos`: consulta paginada con filtros.
- `GET {{gateway_url}}/api/auditoria/eventos/{id}`: detalle de evento.
- `GET /actuator/health` y `GET /actuator/prometheus` para observabilidad del servicio.

Filtros principales:

- `fechaDesde`, `fechaHasta`
- `servicioOrigen`
- `accion`
- `entidad`, `entidadId`
- `usuarioId`
- `tiendaId`
- `clienteId`
- `operacionId`
- `resultado`
- `page`, `size`

Seguridad:

- Solo `ROLE_ADMIN` consulta eventos.
- `ROLE_CLIENTE` y `ROLE_VENDEDOR` no pueden consultar auditoria.
- El `POST` de eventos queda protegido por JWT en DEV y se permite a roles existentes para soportar llamadas propagadas desde servicios. En una etapa posterior conviene separar credenciales internas de servicio.

Eventos activos en este paso:

- `auth-service`: login exitoso, login fallido, creacion de cliente, creacion de usuario administrativo y consulta de cliente ajeno rechazada para `ROLE_CLIENTE`.
- `catalogo-service`: producto creado, producto actualizado, cambio de activo/visibleWeb, categoria creada y categoria actualizada.
- `tienda-service`: tienda creada, tienda actualizada, cambio de estado, online/offline, terminal creada, sync de terminal y zona de cobertura creada.
- `venta-service`: venta registrada, venta creada, venta fallida por inventario, confirmacion, anulacion, expiracion de reserva, compensacion exitosa y compensacion fallida.
- `inventario-service`: ingreso, descuento, reserva, liberacion de reserva, confirmacion de reserva y reposicion.
- `auditoria-service`: guarda fecha/hora en backend y no almacena passwords ni tokens.

Limitaciones DEV:

- `auth-service` puede registrar `usuarioId`, `username`, `roles` y `clienteId` cuando los datos estan disponibles en el flujo autenticado o en la entidad creada.
- `catalogo-service` y `tienda-service` no se convirtieron a resource server completo en este cierre; por eso sus eventos administrativos registran principalmente servicio, accion, entidad, entidadId, tiendaId/terminalId cuando aplica y detalle breve. El header `Authorization` se propaga al llamar a auditoria.
- Si un servicio no propaga `Authorization`, el evento puede fallar con 401/403 y se registra un warning local, sin romper la operacion principal.
- Postman consulta auditoria despues de ejecutar ventas/anulaciones y tambien permite filtrar por `auth-service`, `catalogo-service` y `tienda-service`. Si `auditoria-service` no esta levantado, esos checks pueden no encontrar eventos.

Variables Postman nuevas:

- `auditoria_evento_id`
- `auditoria_servicio`
- `auditoria_entidad`
- `auditoria_operacion_id`

## Paso F Pagos realistas DEV

LibWill maneja pagos DEV dentro de `venta-service`. No usa Culqi, Niubiz, SUNAT ni pasarela real. El flujo simula una operacion real con registro de pago, voucher/comprobante subido, revision manual y aprobacion o rechazo.

Flujo online esperado:

1. Crear una venta `ONLINE`.
2. La venta queda `PENDIENTE_PAGO` y `estadoPago=PENDIENTE`.
3. `ROLE_CLIENTE` registra un pago con `POST {{gateway_url}}/api/pagos/ventas/{ventaId}`.
4. El pago queda `PENDIENTE`.
5. `ROLE_CLIENTE` sube voucher con `POST {{gateway_url}}/api/pagos/{pagoId}/comprobante`.
6. El pago pasa a `EN_REVISION`.
7. `ROLE_ADMIN`, `ROLE_ADMIN_TIENDA` o `ROLE_VENDEDOR` aprueba o rechaza.
8. Si se aprueba, el pago pasa a `APROBADO` y la venta confirma pago usando el flujo existente de reservas: la reserva se convierte en descuento y la venta queda `CONFIRMADA` / `PAGADO`.
9. Si se rechaza, el pago pasa a `RECHAZADO`; la venta queda `PENDIENTE_PAGO` mientras no expire o se anule, y el cliente puede registrar otro pago.

Estados de pago DEV:

- `PENDIENTE`
- `EN_REVISION`
- `APROBADO`
- `RECHAZADO`
- `ANULADO`

Metodos de pago DEV:

- `EFECTIVO`
- `YAPE`
- `TRANSFERENCIA`
- `DEPOSITO`
- `TARJETA_MANUAL`

Tambien se mantienen valores historicos compatibles como `PLIN` y `TARJETA` si ya existen en datos o requests anteriores.

Archivos permitidos:

- `image/jpeg`
- `image/png`
- `image/webp`
- `application/pdf`

El tamano maximo DEV es `5 MB`. La ruta local se configura con:

- `libwill.pagos.storage-path`
- `libwill.pagos.max-file-size`

Por defecto en DEV se usa `storage/pagos/comprobantes`. Los archivos no se guardan en `src/main/resources`, no se expone el path fisico y el nombre fisico se genera de forma segura. El environment Postman usa `docs/postman/fixtures/voucher-demo.pdf` como comprobante de prueba.

Seguridad y alcance:

- `ROLE_CLIENTE` solo registra, sube y consulta pagos de sus ventas online propias.
- `ROLE_CLIENTE` no aprueba ni rechaza pagos.
- `ROLE_ADMIN` ve y opera todos los pagos.
- `ROLE_ADMIN_TIENDA` y `ROLE_VENDEDOR` ven/aprueban/rechazan solo pagos de sus `tiendaIds`.
- La descarga `GET /api/pagos/{pagoId}/comprobante` respeta el mismo alcance y no expone rutas fisicas.

Reglas de negocio:

- Solo se registran pagos por este flujo para ventas `ONLINE` en `PENDIENTE_PAGO`.
- El monto debe coincidir exactamente con el total de la venta.
- No se permite otro pago activo si ya existe uno `PENDIENTE`, `EN_REVISION` o `APROBADO` para la misma venta.
- Si el pago anterior fue `RECHAZADO`, el cliente puede registrar otro.
- La aprobacion es idempotente: si ya esta `APROBADO`, devuelve el estado actual.

Eventos auditados:

- `PAGO_REGISTRADO`
- `PAGO_COMPROBANTE_SUBIDO`
- `PAGO_APROBADO`
- `PAGO_RECHAZADO`
- `PAGO_CONSULTA_RECHAZADA`
- `PAGO_ARCHIVO_RECHAZADO`
- `PAGO_CONFIRMACION_VENTA_FALLIDA`

La auditoria sigue siendo best-effort. Si `auditoria-service` esta caido, el pago no debe fallar por ese motivo.

## Paso G Comprobantes internos DEV

LibWill genera comprobantes internos DEV dentro de `venta-service`. Esta etapa no implementa SUNAT, XML UBL, firma digital, envio a OSE/SUNAT ni CDR. El comprobante sirve para cerrar el flujo comercial academico: venta confirmada, pago aprobado y constancia interna consultable.

Tipos internos:

- `TICKET`
- `BOLETA`
- `FACTURA`

Estados:

- `GENERADO`
- `ANULADO`

Series DEV:

- `TICKET`: `T001`
- `BOLETA`: `B001`
- `FACTURA`: `F001`

El correlativo es incremental por tipo/serie y se controla en la tabla `series_comprobante`. La tabla se consulta con bloqueo de escritura para evitar duplicados cuando dos comprobantes se generan al mismo tiempo.

Calculo DEV:

- Se usa IGV 18%.
- Si la venta ya tiene `subtotal`, `igv` y `total`, se respetan esos valores.
- Para detalle, el total de linea se divide entre `1.18` para obtener subtotal, y `igv = total - subtotal`.
- Se redondea a 2 decimales con `BigDecimal`.

Generacion automatica:

- Venta fisica confirmada/pagada genera `TICKET` automaticamente si no existe comprobante.
- Venta online genera `BOLETA` automaticamente cuando el pago aprobado confirma la venta.
- Si la generacion automatica falla, no se revierte la venta ni el pago; se audita el fallo y se permite generar manualmente despues.

Endpoints principales:

- `POST {{gateway_url}}/api/comprobantes/ventas/{ventaId}`
- `GET {{gateway_url}}/api/comprobantes/{id}`
- `GET {{gateway_url}}/api/comprobantes/ventas/{ventaId}`
- `GET {{gateway_url}}/api/comprobantes`
- `PATCH {{gateway_url}}/api/comprobantes/{id}/anular`
- `GET {{gateway_url}}/api/comprobantes/{id}/representacion`

Seguridad y alcance:

- `ROLE_ADMIN` ve, genera y anula todo.
- `ROLE_ADMIN_TIENDA` ve, genera y anula comprobantes de sus tiendas.
- `ROLE_VENDEDOR` ve, genera y anula comprobantes de sus tiendas en DEV, alineado con su permiso actual de anular ventas.
- `ROLE_CLIENTE` ve comprobantes de sus ventas propias.
- `ROLE_CLIENTE` no anula comprobantes.

Anulacion:

- Si se anula una venta confirmada, el comprobante interno activo pasa a `ANULADO`.
- Se guarda fecha y motivo.
- No se emite nota de credito todavia. En SUNAT real, una anulacion posterior requeriria nota de credito u otro documento regulatorio.

Eventos auditados:

- `COMPROBANTE_GENERADO`
- `COMPROBANTE_ANULADO`
- `COMPROBANTE_GENERACION_FALLIDA`
- `COMPROBANTE_CONSULTA_RECHAZADA`
- `COMPROBANTE_REPRESENTACION_DESCARGADA`

Limitaciones DEV:

- No hay XML UBL.
- No hay firma digital.
- No hay envio a SUNAT/OSE.
- No hay CDR.
- La representacion es texto simple para pruebas y exposicion; PDF queda fuera de este paso.

## Paso H Reportes DEV

LibWill cierra DEV con reportes basicos dentro de los servicios existentes. No se crea `reporte-service` todavia.

Reportes en `venta-service`:

- `GET {{gateway_url}}/api/reportes/ventas/resumen`
- `GET {{gateway_url}}/api/reportes/ventas/por-tienda`
- `GET {{gateway_url}}/api/reportes/ventas/por-canal`
- `GET {{gateway_url}}/api/reportes/pagos/resumen`
- `GET {{gateway_url}}/api/reportes/comprobantes/resumen`

Reportes en `inventario-service`:

- `GET {{gateway_url}}/api/reportes/inventario/stock-bajo`
- `GET {{gateway_url}}/api/reportes/inventario/movimientos/resumen`

Filtros principales:

- `fechaDesde`
- `fechaHasta`
- `tiendaId`
- `canalVenta`
- `productoId` para movimientos de inventario

Seguridad:

- `ROLE_ADMIN` consulta todos los reportes.
- `ROLE_ADMIN_TIENDA` y `ROLE_VENDEDOR` consultan solo sus `tiendaIds`.
- `ROLE_CLIENTE` no consulta reportes administrativos.

La coleccion agrega la carpeta `P. Reportes Paso H`, con un caso negativo para cliente. Las variables nuevas del environment son:

- `reporte_fecha_desde`
- `reporte_fecha_hasta`
- `reporte_total_ventas`
- `reporte_pagos_aprobados`
- `reporte_comprobantes_generados`

## Observabilidad

Postman valida health basico. Prometheus, Grafana y Loki se revisan manualmente cuando Docker este disponible.

URLs DEV:

- Grafana: `http://localhost:13000`
- Prometheus: `http://localhost:19090`
- Loki: `http://localhost:13100`

Limitaciones DEV finales:

- No SUNAT.
- No XML UBL.
- No firma digital.
- No CDR.
- No pasarela real.
- Storage local para vouchers.
- Comprobante interno no tributario.
- No frontend todavia.
