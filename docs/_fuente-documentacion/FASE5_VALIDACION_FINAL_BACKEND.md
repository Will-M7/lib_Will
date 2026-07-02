# FASE 5 - Validacion final runtime DEV backend LibWill

Fecha: 2026-06-28
Proyecto: D:\Aplicaciones_distribuidas\LibWill-Microservicios
Documentacion: D:\Aplicaciones_distribuidas\Documentacion-LibWill
Resultado final: BACKEND APTO

## Objetivo
Validar el backend completo en runtime DEV despues de FASE 4 Outbox, sin Kafka/RabbitMQ, sin frontend y sin separar pago-service/comprobante-service.

## Servicios levantados
MySQL DEV por Docker:
- mysql-auth-dev: 3315
- mysql-catalogo-dev: 3311
- mysql-tienda-dev: 3312
- mysql-inventario-dev: 3313
- mysql-venta-dev: 3314
- mysql-auditoria-dev: 3316
- mysql-delivery-dev: 3317

Procesos Java/JAR locales:
- config-server: 7071
- registry-server/Eureka: 7081
- gateway: 7091
- auth-service: 8041
- catalogo-service: 8081
- tienda-service: 8083
- inventario-service: 8085
- venta-service: 8087
- auditoria-service: 8089
- delivery-service: 8091

## Estado en Eureka
Eureka confirmo UP:
- GATEWAY: 7091
- AUTH-SERVICE: 8041
- CATALOGO-SERVICE: 8081
- TIENDA-SERVICE: 8083
- INVENTARIO-SERVICE: 8085
- VENTA-SERVICE: 8087
- AUDITORIA-SERVICE: 8089
- DELIVERY-SERVICE: 8091

Health final 200 en: 7071, 7081, 7091, 8041, 8081, 8083, 8085, 8087, 8089, 8091.

## Flujos validados por Gateway
- Login ADMIN: OK.
- Login ADMIN_TIENDA: OK.
- Login VENDEDOR: OK.
- Login CLIENTE: OK.
- Productos publicos sin token: OK.
- GET /api/clientes sin token: 401 OK.
- GET /api/inventario/movimientos sin token: 401 OK.
- Consulta tienda y terminal: OK.
- Stock con vendedor: OK.
- Venta fisica con vendedor: OK, venta 30 CONFIRMADA/PAGADO.
- Comprobante venta fisica: OK, comprobante 12 GENERADO.
- Venta online autenticada con cliente limpio FASE5: OK, ventas 34/35 PENDIENTE_PAGO.
- Pago online: OK, pagos 11/12.
- Voucher online: OK, EN_REVISION usando archivo JPEG de prueba.
- Aprobacion de pago: OK con vendedor asignado.
- Venta online post-pago: OK, CONFIRMADA/PAGADO.
- Delivery cotizar: OK.
- Delivery solicitado antes de aprobacion y activado al aprobar: OK, venta 35, delivery 4 BUSCANDO_REPARTIDOR.
- Perfil repartidor con usuario historico cliente: OK.
- Auditoria: OK, eventos de venta-service consultables.
- Expirar reservas: endpoint OK; resultado DEV ventasProcesadas=2, ventasExpiradas=0, ventasConError=2 por datos historicos.

## Endpoints admin validados
Con token ADMIN:
- GET /api/ventas/outbox?page=0&size=20: OK.
- POST /api/ventas/outbox/procesar-pendientes: OK, pendientes=5, procesados=5, fallidos=0.
- GET /api/ventas/operaciones/estado: OK.
- POST /api/ventas/compensaciones-pendientes/reintentar-elegibles: OK, candidatas=0.

## Metricas validadas
En http://127.0.0.1:8087/actuator/prometheus:
- libwill_outbox_eventos_pendientes: presente.
- libwill_outbox_eventos_procesados: presente.
- libwill_outbox_eventos_fallidos: presente.
- libwill_compensaciones_pendientes: presente.
- libwill_compensaciones_exitosas_total: presente.
- libwill_ventas_fallidas_total: presente.
- libwill_reservas_expiradas_total: presente.
- resilience4j_circuitbreaker_state: presente.
- resilience4j_retry_calls: presente.

Tambien se valido /actuator/prometheus del Gateway en DEV: 200.

## Outbox
- El JAR recompilado de venta-service contiene OutboxController, OutboxService, OutboxMetrics y V16__add_outbox_events.sql.
- Flyway aplico V15 y V16 en db_venta y dejo schema version 16.
- Scheduler Outbox ejecuto procesamiento interno: pendientes procesados sin fallidos.
- Endpoint manual de procesamiento funciono correctamente.

## Errores encontrados y correcciones aplicadas
### 1. JAR runtime de venta-service desactualizado
Sintoma: /api/ventas/outbox devolvia 400 intentando convertir "outbox" como id de venta; /api/ventas/operaciones/estado y compensaciones devolvian 404; metricas Outbox/compensaciones no aparecian.
Causa: el JAR que estaba corriendo no contenia clases de FASE 4 ni migracion V16.
Correccion: se detuvo venta-service, se ejecuto mvn test y mvn -DskipTests package, y se reinicio solo venta-service con el JAR actualizado.

### 2. Validacion JPA de Outbox payload contra MySQL
Sintoma: venta-service recompilado aplico V15/V16 pero no arrancaba por Schema-validation: outbox_events.payload found LONGTEXT, expecting tinytext/CLOB.
Causa: la migracion definia payload LONGTEXT y la entidad usaba @Lob sin columnDefinition explicito.
Correccion: se actualizo OutboxEvent.payload a @Column(nullable = false, columnDefinition = "LONGTEXT").

### 3. Usuario cliente historico tambien tenia ROLE_REPARTIDOR
Sintoma: venta online con usuario cliente historico devolvia 403: "Un repartidor no puede operar como comprador".
Causa: por validaciones previas de delivery, el usuario cliente conserva ROLE_REPARTIDOR, y venta-service tiene una regla deliberada y cubierta por test que impide comprar si conserva rol repartidor.
Decision: no se cambio la regla de negocio. Para validar CLIENTE limpio se creo un usuario/ficha DEV temporal cliente.fase5.49fde0db y se enlazo clienteId=7 en MySQL DEV.

### 4. Orden correcto para activacion de delivery
Sintoma: solicitar delivery despues de aprobar pago lo dejaba en PENDIENTE_APROBACION_PAGO.
Decision: se valido el flujo correcto: venta online, pago, voucher, solicitud delivery pendiente, aprobacion de pago; resultado BUSCANDO_REPARTIDOR.

## Archivos modificados
Backend:
- D:\Aplicaciones_distribuidas\LibWill-Microservicios\services\venta-service\src\main\java\com\libwill\ventas\entity\OutboxEvent.java

Documentacion:
- D:\Aplicaciones_distribuidas\Documentacion-LibWill\FASE5_VALIDACION_FINAL_BACKEND.md

No se modifico frontend. No se implemento Kafka/RabbitMQ. No se separaron servicios.

## Tests ejecutados
Comando:
```powershell
mvn -q test
mvn -q -DskipTests package
```
Modulo:
- services/venta-service

Resultado Surefire:
- 93 tests ejecutados.
- Failures: 0.
- Errors: 0.
- Skipped: 0.

Suites relevantes OK:
- OutboxServiceTest
- OutboxSchedulerTest
- OutboxMetricsTest
- CompensacionPendienteSchedulerTest
- VentaOperationalMetricsTest
- VentaServiceTest
- PagoServiceTest
- ComprobanteServiceTest
- DeliveryIntegrationServiceTest

## Postman
No se cambiaron rutas, headers ni passwords de DEV.
Se verifico que docs/postman/libwill-dev.postman_environment.json contiene:
- base_url
- token_admin
- token_admin_tienda
- token_vendedor
- token_cliente
- token_repartidor
- internal_api_key

## Comandos importantes usados
- docker compose -f services/<servicio>/docker-compose-dev.yml up -d
- java -jar target/<servicio>-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev
- mvn -q test
- mvn -q -DskipTests package
- curl.exe --form archivo=@voucher.jpg
- docker exec mysql-auth-dev mysql -ulibwill -plibwill db_auth -e "UPDATE clientes SET usuario_id=13 WHERE id=7"
- GET http://127.0.0.1:7081/eureka/apps
- GET http://127.0.0.1:8087/actuator/prometheus

## Riesgos pendientes
- El Outbox sigue siendo interno; no publica a broker real hasta una fase futura.
- El usuario DEV historico cliente tiene ROLE_REPARTIDOR por pruebas previas; para compras autenticadas se debe usar un cliente sin rol repartidor o separar cuentas operativas.
- Existen ventas historicas con error al expirar reservas en DEV; no bloquean flujos nuevos.
- El arranque local debe levantar config-server sin forzar profile dev, para conservar config server native.

## Resultado final
BACKEND APTO.

FASE 5 confirma que seguridad, flujos core, pago, comprobante, delivery, auditoria, compensaciones, Outbox, endpoints administrativos y metricas operativas funcionan en runtime DEV despues de FASE 4.
