# Diagnostico de arquitectura actual de LibWill

> Diagnostico historico anterior a la Fase 3. Las referencias operativas a
> `cliente-service` ya no representan el estado vigente.

Fecha de revision: 2026-06-14

## Resumen ejecutivo

El proyecto ya esta dividido fisicamente como una arquitectura de microservicios Spring Boot con:

- Spring Cloud Config para configuracion centralizada.
- Eureka para descubrimiento.
- Spring Cloud Gateway como entrada.
- Bases MySQL independientes por servicio de negocio.
- Feign para comunicacion sincrona.
- Resilience4j en Inventario y Ventas.
- Actuator, Prometheus, Grafana, Loki y Promtail.

No es un monolito clasico. Sin embargo, todavia no esta listo para operar como sistema
multitienda ni para garantizar consistencia entre venta e inventario. Los problemas mas
graves son:

1. No existe Tiendas/Sucursales Service ni `tiendaId` en venta, stock o movimientos.
2. El descuento de stock y el guardado de la venta no son atomicos entre microservicios.
3. Inventario no usa bloqueo optimista/pesimista ni una actualizacion atomica; puede haber
   sobreventa por concurrencia.
4. Anular una venta no devuelve stock.
5. El registro publico de Auth acepta roles solicitados por el cliente, incluso
   potencialmente `ROLE_ADMIN`.
6. Los servicios de negocio se publican directamente y no validan JWT; se puede evitar el
   Gateway accediendo a sus puertos.
7. El catalogo sigue modelado como libros, no como catalogo general de libreria/papeleria.
8. La configuracion de produccion de Prometheus apunta a varios puertos de desarrollo.
9. Promtail tiene rutas para todos los servicios, pero solo Gateway tiene configuracion
   explicita para escribir logs a archivo.
10. Solo hay pruebas `contextLoads`; no hay pruebas del flujo critico de venta, inventario,
    seguridad ni concurrencia.

## 1. Microservicios encontrados

### Config Server

- Ubicacion: `infra/config-server`
- Puerto: `7071`
- Responsabilidad: servir configuracion centralizada desde `infra/config-repo`.
- Base de datos: no usa.
- Entidades/modelos: ninguno.
- Endpoints: endpoints propios de Spring Cloud Config y Actuator.
- Consume: repositorio nativo de configuracion.
- Comunicacion: HTTP de Spring Cloud Config.
- Seguridad/JWT: no.
- Actuator: si.
- Prometheus/Grafana: Actuator existe, pero su `pom.xml` no incluye
  `micrometer-registry-prometheus`; no esta incluido en los scrapes actuales.
- Circuit Breaker: no.

### Registry Server

- Ubicacion: `infra/registry-server`
- Puerto: `7081`
- Responsabilidad: Eureka Service Registry.
- Base de datos: no usa.
- Entidades/modelos: ninguno.
- Endpoints: panel y API de Eureka; Actuator.
- Consume: Config Server.
- Comunicacion: Spring Cloud Config.
- Seguridad/JWT: no.
- Actuator: si.
- Prometheus/Grafana: no tiene registro Prometheus ni scrape configurado.
- Circuit Breaker: no.

### Gateway Service

- Ubicacion: `infra/gateway`
- Puerto DEV/PROD: `7091`.
- Responsabilidad: enrutamiento por Eureka, CORS, validacion JWT y `traceId`.
- Base de datos: no usa.
- Entidades/modelos: propiedades JWT y configuracion de rutas.
- Rutas:
  - `/api/auth/**` -> `auth-service`
  - `/api/productos/**`, `/api/libros/**`, `/api/categorias/**` ->
    `catalogo-libros-service`
  - `/api/clientes/**` -> `cliente-service`
  - `/api/inventario/**` -> `inventario-service`
  - `/api/ventas/**` -> `venta-service`
- Consume: todos los servicios registrados en Eureka.
- Comunicacion: Spring Cloud Gateway WebFlux con `lb://`.
- Seguridad/JWT: si; valida JWT HMAC y el issuer `auth-service`.
- Actuator: si.
- Prometheus/Grafana: si.
- Circuit Breaker: no tiene filtros de Circuit Breaker configurados.
- Problemas:
  - La ruta Swagger solo esta declarada para Catalogo y no reescribe el prefijo, por lo que
    puede terminar en 404.
  - La seguridad solo protege el trafico que pasa por Gateway. Los backends no validan JWT.
  - No hay reglas por rol; cualquier JWT valido puede invocar cualquier dominio.

### Auth Service

- Ubicacion: `services/auth-service`
- Puerto DEV: `8041`; PROD: `8042`.
- Responsabilidad: autenticacion, registro, usuarios, roles y emision de JWT.
- Base de datos: propia, `db_auth`.
- Entidades: `Usuario`, `Rol`; tabla intermedia `usuarios_roles`.
- Endpoints:
  - `POST /api/auth/login`
  - `POST /api/auth/register`
  - `GET /api/auth/me`
  - `GET /api/auth/health`
- Consume otros servicios: no.
- Comunicacion: no aplica.
- Seguridad/JWT:
  - Genera JWT con username, email y roles.
  - No tiene filtro/resource-server para autenticar un JWT recibido.
  - Todo `/api/auth/**` esta marcado como publico dentro del servicio.
  - `GET /me` depende de `Principal`, pero Auth no procesa el bearer token reenviado por
    Gateway; puede recibir un principal nulo.
  - `POST /register` acepta `roles` desde el request y busca esos roles en base de datos.
    Un registro anonimo puede solicitar `ROLE_ADMIN`.
- Actuator: si.
- Prometheus/Grafana: si.
- Circuit Breaker: no.
- Estado: existe, pero es inseguro e incompleto para administracion real de usuarios.

### Catalogo Libros Service

- Ubicacion: `services/catalogo-libros-service`
- Puerto DEV: `8081`; PROD: `8082`.
- Responsabilidad actual: CRUD de libros/productos y categorias.
- Base de datos: propia, `db_catalogo_libros`.
- Entidades: `Libro`, `Categoria`.
- Endpoints:
  - CRUD `/api/productos`
  - CRUD `/api/libros` (duplicado/alias oculto en Swagger)
  - CRUD `/api/categorias`
- Consume otros servicios: no.
- Comunicacion: no aplica.
- Seguridad/JWT: no.
- Actuator: si.
- Prometheus/Grafana: si.
- Circuit Breaker: no.
- Estado: existe, pero esta modelado para libros. `titulo`, `autor` y el nombre de clase
  `Libro` no representan utiles, artefactos, papeleria u oficina. `ProductoController` solo
  reutiliza `LibroService`; no existe un modelo generico nuevo.

### Cliente Service

- Ubicacion: `services/cliente-service`
- Puerto DEV: `8083`; PROD: `8084`.
- Responsabilidad: CRUD y validacion basica de clientes/documentos.
- Base de datos: propia, `db_cliente`.
- Entidades: `Cliente`, `TipoDocumento`.
- Endpoints:
  - CRUD `/api/clientes`
  - `GET /api/clientes/documento/{tipoDocumento}/{numeroDocumento}`
  - `POST /api/clientes/validar-documento`
- Consume otros servicios: no.
- Comunicacion: no aplica.
- Seguridad/JWT: no.
- Actuator: si.
- Prometheus/Grafana: si.
- Circuit Breaker: no.
- Estado: funcional como servicio separado, aunque para el alcance indicado podria
  integrarse en Auth/Usuarios y eliminar una pieza operativa.

### Inventario Service

- Ubicacion: `services/inventario-service`
- Puerto DEV: `8085`; PROD: `8086`.
- Responsabilidad: stock, reservas y movimientos de inventario.
- Base de datos: propia, `db_inventario`.
- Entidades: `StockLibro`, `MovimientoInventario`, `TipoMovimiento`.
- Endpoints:
  - `GET /api/inventario/{libroId}/stock`
  - `POST /api/inventario/{libroId}/ingresos`
  - `POST /api/inventario/descontar`
  - `POST /api/inventario/reservar`
  - `POST /api/inventario/liberar-reserva`
  - `GET /api/inventario/movimientos`
  - `GET /api/inventario/movimientos/{libroId}`
- Consume: Catalogo Libros Service.
- Comunicacion: OpenFeign por Eureka.
- Seguridad/JWT: no.
- Actuator: si.
- Prometheus/Grafana: si.
- Circuit Breaker: si, instancia `catalogoLibros`, sobre
  `CatalogoLibroValidator.validarLibro`.
- Fallback: devuelve error de negocio si Catalogo no esta disponible; no inventa datos.
- Estado: existe, pero no soporta tienda, idempotencia ni concurrencia segura.

### Venta Service

- Ubicacion: `services/venta-service`
- Puerto DEV: `8087`; PROD: `8088`.
- Responsabilidad: registrar, consultar, detallar y anular ventas.
- Base de datos: propia, `db_venta`.
- Entidades: `Venta`, `VentaItem`, `MetodoPago`, `EstadoVenta`.
- Endpoints:
  - `POST /api/ventas`
  - `GET /api/ventas`
  - `GET /api/ventas/{id}`
  - `GET /api/ventas/{id}/detalle`
  - `PATCH /api/ventas/{id}/anular`
- Consume:
  - Catalogo Libros Service.
  - Cliente Service.
  - Inventario Service.
- Comunicacion: OpenFeign por Eureka.
- Seguridad/JWT: no.
- Actuator: si.
- Prometheus/Grafana: si.
- Circuit Breaker:
  - `catalogoLibros` protege consulta de producto.
  - `clientes` protege consulta de cliente.
  - `inventario` protege consulta y descuento de stock.
- Fallback: transforma caidas remotas en errores de negocio; no permite registrar la venta
  cuando la llamada falla.
- Estado: existe, pero la consistencia distribuida es incompleta.

## 2. Servicios solicitados

| Servicio | Existe | Estado | Que falta | Archivos principales a modificar |
|---|---|---|---|---|
| Auth | Si | Incompleto/inseguro | Impedir autoasignacion de roles, autenticar `/me`, permisos por rol, decidir integracion de clientes | `RegisterRequest.java`, `AuthService.java`, `SecurityConfig.java`, controlador y configuracion JWT |
| Gateway | Si | Incompleto | Rutas Swagger correctas, autorizacion por rol, evitar acceso directo a backends | `gateway-dev.yml`, `gateway-prod.yml`, `SecurityConfig.java`, Docker/infra |
| Catalogo/Productos | Si | Mal generalizado | Sustituir modelo `Libro` por `Producto` generico; ISBN/autor/editorial opcionales o subtipo libro; marca/SKU/unidad | entidad, DTO, repositorio, servicio y controladores de `catalogo-libros-service` |
| Inventario | Si | Incompleto | `tiendaId`, bloqueo/versionado, idempotencia, confirmacion/compensacion, reposicion por anulacion | `StockLibro.java`, `MovimientoInventario.java`, DTO, repository, service, controller |
| Ventas | Si | Incompleto | `tiendaId`, consistencia con inventario, idempotencia, compensacion, devolucion al anular, estado de proceso | `Venta.java`, requests, `VentaService.java`, `ExternalServiceFacade.java`, Feign clients |
| Tiendas/Sucursales | No | Ausente | Crear servicio, DB, entidad, CRUD y validacion desde ventas/inventario | nuevo `services/tienda-service` y rutas/configuracion |

## 3. Estructura de monolito o separacion incorrecta

No se encontraron entidades de ventas, usuarios, catalogo e inventario mezcladas en un
unico servicio ni una unica base de datos. La separacion fisica por dominio es real.

Lo que si queda de la evolucion anterior:

- Catalogo mantiene el dominio `Libro` aunque ahora se presenta como `Producto`.
- Existen dos controladores CRUD sobre el mismo modelo: `/api/libros` y `/api/productos`.
- Inventario conserva `StockLibro` y `libroId`, y Ventas conserva `VentaItem.libroId`.
- Hay configuraciones sin codigo correspondiente: `producto-*`, `orden-ms-*`, `pago-ms-*`,
  `auth-*` y `catalogo-*`, ademas de las configuraciones vigentes `*-service-*`.
- Cliente Service agrega un microservicio que el alcance actual no considera obligatorio.

Esto es deuda de limites y nombres de dominio, no un monolito. La correccion es consolidar
el vocabulario en `Producto`, retirar configuraciones huerfanas y decidir explicitamente si
Clientes vive en Auth o permanece separado.

## 4. Flujo de venta e inventario

### Lo que funciona

- Valida que el cliente exista y este activo.
- Valida que el producto/libro exista y este activo.
- Consulta stock antes de construir la venta.
- Inventario vuelve a validar disponibilidad al descontar.
- Descuenta por `libroId`, que corresponde al item.
- Maneja `cantidadDisponible`, `cantidadReservada` y calcula
  `disponibilidadEfectiva = disponible - reservado`.
- Rechaza stock insuficiente.
- Registra `VentaItem` con snapshot de titulo y precio.
- Registra movimientos de inventario.
- Si Inventario falla antes de aplicar ningun descuento, la venta no se guarda.

### Fallos criticos

1. `@Transactional` en `VentaService.crear` solo controla `db_venta`; no controla la
   transaccion ya confirmada en `db_inventario`.
2. Se descuentan todos los items antes de guardar la venta. Si el segundo item falla,
   el primero ya quedo descontado.
3. Si MySQL de Ventas falla despues de descontar stock, no se guarda la venta y el stock
   queda reducido.
4. Si Inventario confirma el descuento pero la respuesta HTTP se pierde, Ventas no sabe si
   debe reintentar. No existe clave de idempotencia.
5. Todos los movimientos usan la referencia literal `VENTA-PENDIENTE`, no el ID real ni un
   identificador unico de operacion.
6. Dos solicitudes concurrentes pueden leer el mismo stock y ambas aprobar. No hay
   `@Version`, bloqueo pesimista ni `UPDATE ... WHERE disponibilidad >= cantidad`.
7. Items duplicados con el mismo `libroId` se validan por separado contra el mismo stock
   inicial; el fallo puede aparecer despues de haber descontado una linea anterior.
8. `anular` solo cambia `EstadoVenta.ANULADA`; no repone stock ni registra movimiento.
9. No existe `tiendaId`, por lo que no se descuenta de una sucursal.
10. La venta se crea directamente como `REGISTRADA`; no hay estados
    `PENDIENTE_STOCK`, `CONFIRMADA`, `FALLIDA` o `COMPENSACION_PENDIENTE`.

### Correccion recomendada

Para el alcance actual, usar una saga orquestada simple:

1. Ventas genera `operacionId` UUID idempotente y guarda la venta como
   `PENDIENTE_STOCK`.
2. Inventario expone una operacion atomica por venta y tienda, preferiblemente para el lote
   completo de items, con `operacionId` unico.
3. Inventario bloquea/versiona cada fila y confirma todos los descuentos en su transaccion.
4. Ventas cambia a `CONFIRMADA`.
5. Si el paso final falla, un proceso de reconciliacion reintenta por `operacionId`.
6. Al anular, Ventas solicita una compensacion idempotente que repone el lote y luego marca
   `ANULADA`.

Evitar una transaccion distribuida XA. Para una primera version tambien es valido reservar
el lote, guardar la venta y confirmar la reserva, siempre con idempotencia y reconciliacion.

## 5. Stock por tienda

No existe ninguna referencia real a `tiendaId`, `sucursalId`, ubicacion o stock por tienda
en entidades, DTO, repositorios ni endpoints.

Modelo minimo recomendado en Inventario:

```text
StockProducto
- id
- productoId
- tiendaId
- stockFisico
- stockReservado
- stockMinimo
- activo
- version
- UNIQUE(productoId, tiendaId)

MovimientoInventario
- id
- productoId
- tiendaId
- tipo
- cantidad
- stockAnterior
- stockNuevo
- referenciaTipo
- referenciaId
- operacionId UNIQUE
- fecha

ReservaInventario
- id
- productoId
- tiendaId
- cantidad
- ventaId/pedidoId
- estado
- expiraEn
- operacionId UNIQUE
```

`stockDisponible` debe ser calculado como `stockFisico - stockReservado`, no mantenerse
como una tercera cifra independiente sin necesidad.

Ventas debe almacenar al menos `tiendaId`, `terminalId` y `operacionId`. Tiendas Service
debe ser dueno de `Tienda/Sucursal`, direccion, ubicacion, estado, zona horaria y cobertura.
Inventario solo conserva `tiendaId` como referencia externa, sin FK entre bases.

## 6. Arquitectura final recomendada

Mantener por ahora:

1. Auth/Usuarios: usuarios, roles, permisos y, si se quiere reducir operacion, clientes
   basicos.
2. Gateway: entrada publica unica, JWT, autorizacion por rol, rate limiting y trazabilidad.
3. Catalogo: productos genericos, categorias, marcas y atributos; datos editoriales solo
   para productos tipo libro.
4. Inventario: stock por producto y tienda, movimientos, reservas, idempotencia y
   reconciliacion.
5. Ventas: ventas presenciales, items, totales, comprobante simple, anulacion y saga con
   inventario.
6. Tiendas: sucursales, direccion, ubicacion, estado y configuracion operativa.

Dejar para despues:

- Pedidos Online: crear cuando exista el canal web y su ciclo de estados, carrito, pago y
  reserva prolongada.
- Envios: crear cuando se implemente despacho/cobertura/transportista.
- Reportes: inicialmente usar consultas/proyecciones controladas; separar cuando la carga
  analitica justifique su propia base de lectura.

Para venta fisica sin Internet se necesita una aplicacion POS local con base local y outbox:

- IDs UUID generados en terminal.
- `tiendaId` y `terminalId` obligatorios.
- catalogo/precios/stock sincronizados localmente.
- cola local de ventas pendientes.
- endpoint de sincronizacion idempotente.
- politica explicita para conflictos y sobreventa.

Nada de ese flujo offline existe actualmente.

## 7. Docker, Prometheus, Grafana y Loki

### Existe

- Dockerfiles para infraestructura y servicios.
- Compose separado para infraestructura, cada servicio y observabilidad.
- Prometheus.
- Grafana con datasources Prometheus y Loki.
- Loki.
- Promtail.
- Actuator en todos los modulos Spring.
- Registro Prometheus en Gateway y los cinco servicios de negocio.
- Logs de Gateway con `traceId`.

### Problemas

- Los Compose PROD de servicios no crean sus contenedores MySQL, aunque usan hosts como
  `mysql-venta`; dependen de bases externas no definidas en esos archivos.
- Prometheus PROD usa puertos DEV (`8041`, `8081`, `8083`, `8085`, `8087`) aunque los
  servicios PROD exponen (`8042`, `8082`, `8084`, `8086`, `8088`).
- Prometheus PROD usa `host.docker.internal` aunque comparte `ms-net`; deberia usar nombres
  de servicio Docker y puertos internos.
- Solo Gateway tiene `logback-spring.xml` para escribir a `logs/*.log`.
- Los Compose PROD de servicios no montan sus carpetas `logs`; Promtail no recibe logs
  centralizados confiables de esos servicios.
- No hay dashboards Grafana provisionados, solo datasources.
- No hay reglas de alertas de Prometheus.
- Config Server y Eureka no estan incluidos en Prometheus.

### URLs DEV

- Config Server: `http://localhost:7071`
- Eureka: `http://localhost:7081`
- Gateway: `http://localhost:7091`
- Swagger directo:
  - `http://localhost:8041/swagger-ui/index.html`
  - `http://localhost:8081/swagger-ui/index.html`
  - `http://localhost:8083/swagger-ui/index.html`
  - `http://localhost:8085/swagger-ui/index.html`
  - `http://localhost:8087/swagger-ui/index.html`
- Health: `http://localhost:<puerto>/actuator/health`
- Metrics: `http://localhost:<puerto>/actuator/metrics`
- Prometheus endpoint: `http://localhost:<puerto>/actuator/prometheus`
- Circuit breakers:
  - `http://localhost:8085/actuator/circuitbreakers`
  - `http://localhost:8085/actuator/circuitbreakerevents`
  - `http://localhost:8087/actuator/circuitbreakers`
  - `http://localhost:8087/actuator/circuitbreakerevents`
- Prometheus DEV: `http://localhost:19090`
- Grafana DEV: `http://localhost:13000` (`admin` / `admin`)
- Loki DEV: `http://localhost:13100/ready`

### URLs PROD local por los Compose actuales

- Gateway: `http://localhost:7091`
- Prometheus: `http://localhost:29090`
- Grafana: `http://localhost:23000`
- Loki: `http://localhost:23100/ready`
- Servicios: Auth `8042`, Catalogo `8082`, Cliente `8084`, Inventario `8086`,
  Ventas `8088`.

## 8. Circuit Breaker

### Inventario

- Instancia: `catalogoLibros`.
- Metodo: `CatalogoLibroValidator.validarLibro`.
- Si Catalogo cae: fallback lanza `BusinessException`; no se modifica inventario.
- Visualizacion: Actuator de Inventario y metricas
  `resilience4j_circuitbreaker_*` en Prometheus.

### Ventas

- Instancias: `catalogoLibros`, `clientes`, `inventario`.
- Metodos: obtener libro, obtener cliente, obtener stock y descontar stock.
- Si un servicio cae: fallback aborta el flujo con error de negocio.
- Limitacion: el fallback evita continuar desde la llamada fallida, pero no compensa
  descuentos remotos que ya ocurrieron antes del fallo.

### Prueba con Postman

1. Obtener JWT con `POST http://localhost:7091/api/auth/login`.
2. Detener `inventario-service`.
3. Ejecutar al menos dos veces `POST http://localhost:7091/api/ventas` con bearer token y
   una venta valida. La configuracion tiene `minimum-number-of-calls: 2`.
4. Consultar:
   - `http://localhost:8087/actuator/circuitbreakers`
   - `http://localhost:8087/actuator/circuitbreakerevents`
   - `http://localhost:8087/actuator/health`
5. En Prometheus consultar:
   - `resilience4j_circuitbreaker_state`
   - `resilience4j_circuitbreaker_calls_seconds_count`
6. En Grafana crear un panel con esas consultas.

Para que el estado aparezca claramente dentro de `health`, agregar
`register-health-indicator: true` a cada instancia Resilience4j. Actualmente los endpoints
dedicados estan expuestos, pero esa opcion no esta declarada.

## 9. Diagnostico final

| Microservicio | Existe | Estado | Problema principal | Que hacer |
|---|---|---|---|---|
| Auth | Si | Incompleto/inseguro | Registro permite solicitar roles; `/me` no procesa JWT | Fijar rol por defecto, separar alta administrativa y configurar autenticacion entrante |
| Gateway | Si | Incompleto | Backends permiten bypass y Swagger agregado incompleto | Red interna, no publicar backends, autorizacion por rol y rutas Swagger correctas |
| Catalogo | Si | Incompleto/mal modelado | Modelo limitado a libros | Migrar a Producto generico con atributos opcionales/subtipos |
| Cliente | Si | Funcional basico | Servicio adicional para alcance pequeno | Mantener conscientemente o integrar en Auth |
| Inventario | Si | Incompleto critico | Sin tienda, concurrencia ni idempotencia | Redisenar stock por tienda y operaciones atomicas |
| Ventas | Si | Incompleto critico | Sin consistencia distribuida ni compensacion | Saga simple, estados, operacion UUID y anulacion con reposicion |
| Tiendas | No | Ausente | No hay sucursales ni ubicaciones | Crear antes de evolucionar inventario |
| Config Server | Si | Funcional basico | Configuraciones duplicadas/huerfanas | Limpiar y normalizar nombres |
| Eureka | Si | Funcional basico | Sin seguridad/metricas centralizadas | Restringir red y agregar monitoreo si se requiere |

### Prioridades

**Prioridad 1:** cerrar seguridad: impedir autoasignacion de roles, corregir `/me`, no
publicar puertos de backend o validar JWT tambien en cada servicio.

**Prioridad 2:** crear Tiendas Service y migrar Inventario/Ventas a `productoId + tiendaId`.

**Prioridad 3:** corregir consistencia venta-inventario con operacion idempotente por lote,
control de concurrencia, estados y compensacion al anular/fallar.

**Prioridad 4:** generalizar Catalogo de `Libro` a `Producto` y retirar aliases/configuracion
heredada.

**Prioridad 5:** cerrar operacion: Compose integral con bases, puertos Prometheus PROD
correctos, logs a archivo para todos, dashboards, alertas y pruebas de integracion,
concurrencia y fallos parciales.

## Verificacion realizada

Los ocho modulos Java encontrados compilan correctamente con:

```text
mvn -q -DskipTests package
```

Las pruebas existentes no verifican reglas de negocio; son solamente pruebas de carga de
contexto.
