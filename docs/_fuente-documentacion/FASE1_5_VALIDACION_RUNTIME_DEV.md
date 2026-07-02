# FASE 1.5 - Validacion runtime DEV backend LibWill

Fecha: 2026-06-28
Proyecto: D:\Aplicaciones_distribuidas\LibWill-Microservicios
Documentacion: D:\Aplicaciones_distribuidas\Documentacion-LibWill
Resultado final: APTO para pasar a FASE 2

## Objetivo
Validar en DEV que los cambios de seguridad/configuracion de FASE 1 no rompieron los flujos reales del backend ejecutandose completo. No se implemento Kafka/RabbitMQ, no se separo pago-service ni comprobante-service y no se modifico frontend.

## Servicios levantados
Se levantaron MySQL DEV por Docker y procesos Java/JAR locales para:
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

## Estado final en Eureka durante validacion
Eureka mostro UP para:
- GATEWAY: 7091
- AUTH-SERVICE: 8041
- CATALOGO-SERVICE: 8081
- TIENDA-SERVICE: 8083
- INVENTARIO-SERVICE: 8085
- VENTA-SERVICE: 8087
- AUDITORIA-SERVICE: 8089
- DELIVERY-SERVICE: 8091

Health validado:
- gateway /actuator/health: 200
- venta-service /actuator/health: 200
- delivery-service /actuator/health: 200

## Cambios realizados durante FASE 1.5
1. Se corrigio Swagger por Gateway en DEV/PROD agregando rutas faltantes y StripPrefix para api-docs por servicio.
2. Se agrego mysql DEV de delivery con compose propio.
3. Se corrigio propagacion interna de X-Internal-Api-Key entre servicios.
4. Se corrigio auth-service para reconocer ROLE_INTERNAL en lectura/validacion de clientes sin abrir /api/clientes/** al publico.
5. Se ajusto venta-service para usar Feign OkHttp y soportar PATCH interno hacia delivery-service.
6. Se ajusto delivery-service para usar Feign OkHttp y soportar PATCH interno hacia auth-service/venta-service.
7. Se verifico que venta online asigna vendedor mediante /api/auth/internal/tiendas/{tiendaId}/vendedores con X-Internal-Api-Key.
8. Se actualizo environment Postman DEV para asegurar variables requeridas.

## Archivos modificados
Backend/configuracion:
- infra/config-repo/gateway-dev.yml
- infra/config-repo/gateway-prod.yml
- infra/config-repo/auditoria-service-dev.yml
- infra/config-repo/auditoria-service-prod.yml
- infra/config-repo/venta-service-dev.yml
- infra/config-repo/venta-service-prod.yml
- infra/config-repo/delivery-service-dev.yml
- infra/config-repo/delivery-service-prod.yml
- services/auth-service/src/main/java/com/libwill/auth/config/SecurityConfig.java
- services/auth-service/src/main/java/com/libwill/auth/security/UsuarioAutenticado.java
- services/auth-service/src/main/java/com/libwill/auth/service/ClienteService.java
- services/inventario-service/src/main/java/com/libwill/inventario/config/FeignInternalApiKeyConfig.java
- services/venta-service/pom.xml
- services/venta-service/src/main/java/com/libwill/ventas/config/FeignAuthPropagationConfig.java
- services/venta-service/src/main/java/com/libwill/ventas/config/FeignAuthRelayConfig.java
- services/venta-service/src/main/java/com/libwill/ventas/client/AuditoriaClient.java
- services/venta-service/src/main/java/com/libwill/ventas/client/CatalogoProductosClient.java
- services/venta-service/src/main/java/com/libwill/ventas/client/InventarioClient.java
- services/venta-service/src/main/java/com/libwill/ventas/client/TiendaClient.java
- services/delivery-service/pom.xml
- services/delivery-service/docker-compose-dev.yml
- services/delivery-service/src/main/java/com/libwill/delivery/config/FeignRelayConfig.java
- services/auditoria-service/src/main/java/com/libwill/auditoria/config/InternalApiKeyFilter.java
- services/auditoria-service/src/main/java/com/libwill/auditoria/config/SecurityConfig.java

Postman:
- docs/postman/libwill-dev.postman_environment.json

Documentacion:
- D:\Aplicaciones_distribuidas\Documentacion-LibWill\FASE1_5_VALIDACION_RUNTIME_DEV.md

## Endpoints publicos confirmados en DEV
- POST /api/auth/login: 200
- POST /api/auth/register: permitido segun regla DEV existente
- GET /api/productos/publicos: 200 sin token
- POST /api/ventas/online/rapida: 201 sin token
- POST /api/pagos/online/rapida/{codigoSeguimiento}: 201 sin token
- GET /actuator/health: 200 basico
- GET /actuator/prometheus: 200 en DEV por flag libwill.security.actuator-prometheus-public=true
- Swagger /{service}/v3/api-docs por Gateway: 200 en DEV por flag swagger-public=true

## Endpoints protegidos confirmados
- GET /api/clientes sin token: 401
- GET /api/inventario/movimientos sin token: 401
- /api/auth/internal/** sin X-Internal-Api-Key: 401
- /api/ventas/internal/** sin X-Internal-Api-Key: 401
- /api/delivery/internal/** sin X-Internal-Api-Key: 401
- Endpoints internos directos por servicio con X-Internal-Api-Key=libwill-internal-dev: 200/204 segun ruta.

Nota: los endpoints internos se validaron directos por servicio. Por Gateway, la API key interna no sustituye al JWT; esto se mantiene deliberadamente para no exponer rutas internas por borde publico.

## Pruebas con roles
- ADMIN: login correcto; consulta auditoria y endpoints administrativos permitidos.
- ADMIN_TIENDA: login correcto.
- VENDEDOR: login correcto; consulta stock; registra venta fisica; puede revisar pagos solo si es el vendedor asignado.
- CLIENTE: login correcto; consulta solo recursos propios; crea venta online; registra/sube pago propio; solicita delivery.
- REPARTIDOR: solicitud aprobada; relogin de cliente incluye ROLE_REPARTIDOR; perfil repartidor OK; disponibilidad OK.
- INTERNAL: acceso permitido solo con X-Internal-Api-Key directa entre servicios.

## Flujos completos probados
1. Login admin, admin.tienda, vendedor, cliente: OK.
2. Productos publicos sin token: OK.
3. Clientes sin token: 401 OK.
4. Inventario movimientos sin token: 401 OK.
5. Stock con vendedor: OK.
6. Venta fisica con vendedor: OK, venta 27, pago PAGADO.
7. Comprobante de venta fisica: OK, comprobante 10 GENERADO.
8. Auditoria: OK, eventos de venta-service consultables.
9. Venta online con cliente: OK, venta 28 PENDIENTE/PENDIENTE_PAGO.
10. Pago online: OK, pago 8 PENDIENTE y voucher a EN_REVISION.
11. Aprobacion de pago: OK usando vendedor asignado vendedor2 (usuario 10).
12. Venta online despues de pago: OK, venta 28 CONFIRMADA/PAGADO.
13. Delivery solicitado antes de aprobacion: OK, PENDIENTE_APROBACION_PAGO.
14. Activacion automatica de delivery despues de pago: OK, BUSCANDO_REPARTIDOR.
15. Solicitud/aprobacion de repartidor: OK, solicitud 1 APROBADA.
16. Perfil repartidor y disponibilidad: OK.
17. Expirar reservas: endpoint responde 200; ejecucion controlada con ventas con error historico, sin bloqueo runtime.
18. Venta online rapida publica: OK, venta 29.
19. Pago online rapido publico: OK, pago 9.
20. Swagger por Gateway en DEV: OK.
21. Prometheus por Gateway en DEV: OK.
22. Endpoints internos sin/con X-Internal-Api-Key: OK.

## Errores encontrados y correcciones
### Error 1: venta online fallaba al consultar cliente en auth-service
Sintoma: venta-service recibia 403 al consultar /api/clientes/{id} en auth-service.
Causa: auth-service no consideraba ROLE_INTERNAL en el alcance de ClienteService/UsuarioAutenticado para lecturas internas.
Correccion: se permitio ROLE_INTERNAL solo en rutas de lectura/validacion necesarias de clientes y se agrego soporte internal en UsuarioAutenticado/ClienteService.

### Error 2: auditoria rechazaba eventos internos
Sintoma: eventos de auditoria desde servicios podian fallar por seguridad.
Causa: auditoria-service no tenia filtro consistente de X-Internal-Api-Key.
Correccion: se agrego InternalApiKeyFilter y se permitio POST /api/auditoria/eventos a ROLE_INTERNAL.

### Error 3: delivery no se activaba automaticamente al aprobar pago
Sintoma: venta-service mostraba warning por PATCH hacia delivery-service: Invalid HTTP method: PATCH.
Causa: Feign por defecto no soportaba PATCH en ese cliente runtime.
Correccion: se agrego feign-okhttp a venta-service y delivery-service y se habilito spring.cloud.openfeign.okhttp.enabled=true en DEV/PROD.

### Error 4: aprobacion de pago parecia fallar con vendedor principal
Sintoma: pago de venta online nueva devolvia 403 con usuario vendedor.
Causa: la venta online fue asignada por round-robin al usuario vendedor2 (id 10); la regla de negocio exige vendedor asignado.
Correccion: no se cambio logica; se valido con vendedor2/vendedor123. Resultado OK.

## Comandos importantes usados
- docker compose -f services/<servicio>/docker-compose-dev.yml up -d
- mvn -q test
- mvn -q -DskipTests package
- java -jar target/<servicio>-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev
- curl.exe --ipv4 http://127.0.0.1:7091/actuator/health
- curl.exe --ipv4 http://127.0.0.1:7081/eureka/apps
- curl.exe --ipv4 -H "X-Internal-Api-Key: libwill-internal-dev" http://127.0.0.1:<puerto>/api/.../internal/...

## Tests ejecutados
- services/auth-service: mvn -q test
- services/venta-service: mvn -q test
- services/venta-service: mvn -q -DskipTests package
- services/delivery-service: mvn -q test
- services/delivery-service: mvn -q -DskipTests package

Resultado Maven: OK. La primera ejecucion Maven sin elevacion fallo por red del sandbox al resolver Maven Central; se reejecuto con permiso y finalizo correctamente.

## Postman
Se verifico que docs/postman/libwill-dev.postman_environment.json contiene:
- base_url
- token_admin
- token_admin_tienda
- token_vendedor
- token_cliente
- token_repartidor
- internal_api_key

Ademas se corrigieron credenciales DEV de admin.tienda/cliente y se mantuvo internal_api_key=libwill-internal-dev.

## Riesgos pendientes para Fase 2
- Formalizar pruebas automatizadas E2E para delivery y pagos online con vendedor asignado.
- Revisar UX/operacion de asignacion round-robin para que Postman documente vendedor2 cuando corresponda.
- Revisar ventas historicas en DEV que quedaron con error antes de las correcciones; no bloquean runtime actual.
- En produccion, mantener Swagger y Prometheus deshabilitados/protegidos por variables, ya configurado pero pendiente de validacion en ambiente prod real.
- Evaluar Caffeine cache para Spring Cloud LoadBalancer en produccion.

## Resultado final
APTO para pasar a FASE 2.

La validacion runtime DEV confirmo que la FASE 1 de seguridad/configuracion no rompe login, productos publicos, clientes protegidos, inventario protegido, venta fisica, comprobantes, auditoria, venta online, pagos, delivery, repartidor, endpoints internos, Swagger DEV y Prometheus DEV.
