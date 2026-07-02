# Estudio backend LibWill completo

## Resumen ejecutivo
LibWill es un backend distribuido para libreria/papeleria multitienda. El sistema actual usa microservicios Spring Boot con Spring Cloud Config, Eureka, Gateway, JWT, MySQL por servicio, Feign, Actuator, Prometheus/Grafana/Loki, Flyway y Docker. La arquitectura ya cubre ventas fisicas, ventas online, inventario por tienda, reservas, pagos, comprobantes, delivery, auditoria, roles y observabilidad.

El backend actual esta mas cerca de una arquitectura empresarial que de un monolito: cada dominio tiene base de datos propia y responsabilidades separadas. El punto de mayor orquestacion esta en `venta-service`, que coordina catalogo, clientes, tienda, inventario, pagos, comprobantes, delivery, auditoria, compensaciones y outbox interno.

## Que es LibWill
LibWill es una solucion distribuida para operar una libreria/papeleria con multiples tiendas, puntos de venta, productos visibles en web, stock por tienda, ventas presenciales, ventas online, pagos con voucher, comprobantes, delivery y auditoria.

## Problema que resuelve
- Centraliza venta fisica y online sin mezclar responsabilidades en un solo servicio.
- Mantiene stock por tienda y reserva inventario para ventas online.
- Permite seguridad por roles y alcance por tienda/cliente.
- Registra trazabilidad por auditoria y metricas operativas.
- Prepara el sistema para escalar a eventos mediante Outbox interno.

## Arquitectura general
| Servicio | Puerto DEV | Responsabilidad | BD | Flyway | ddl-auto |
| --- | --- | --- | --- | --- | --- |
| config-server | 7071 | Configuracion centralizada | No aplica | No detectado | No encontrado |
| registry-server | 7081 | Descubrimiento Eureka | No aplica | No detectado | No encontrado |
| gateway | 7091 | Entrada externa y ruteo | No aplica | No detectado | No encontrado |
| auth-service | 8041 | Identidad, usuarios, clientes y roles | db_auth | Si | validate |
| catalogo-service | 8081 | Catalogo de productos y categorias | db_catalogo | Si | validate |
| tienda-service | 8083 | Tiendas, terminales POS y zonas | db_tiendas | Si | validate |
| inventario-service | 8085 | Stock por tienda y movimientos | db_inventario | Si | validate |
| venta-service | 8087 | Ventas, pagos, comprobantes, compensaciones y outbox | db_venta | Si | validate |
| auditoria-service | 8089 | Auditoria y trazabilidad | db_auditoria | Si | validate |
| delivery-service | 8091 | Delivery y repartidores | db_delivery | Si | validate |

## Tecnologias usadas
- Java 17 y Spring Boot 3.5.x.
- Spring Cloud Config Server, Eureka Server y Spring Cloud Gateway.
- Spring Security OAuth2 Resource Server con JWT HMAC.
- OpenFeign con propagacion de Authorization, correlationId e internal API key.
- MySQL 8 por servicio en Docker.
- Flyway para migraciones.
- JPA/Hibernate con `ddl-auto=validate` en servicios principales.
- Actuator, Prometheus, Grafana, Loki y Promtail.
- Resilience4j para circuit breakers/retries en `venta-service`.
- ShedLock para schedulers de reservas, compensaciones y outbox.

## Como se levanta el sistema
1. Levantar MySQL DEV por servicio con `docker compose -f services/<servicio>/docker-compose-dev.yml up -d`.
2. Levantar `config-server` sin forzar perfil `dev`, para conservar perfil `native`.
3. Levantar `registry-server`.
4. Levantar `gateway`.
5. Levantar servicios de dominio con `--spring.profiles.active=dev`.
6. Verificar Eureka en `http://localhost:7081`.
7. Verificar Gateway en `http://localhost:7091/actuator/health`.

## Responsabilidad de cada microservicio
- `config-server`: entrega configuracion centralizada desde `infra/config-repo`.
- `registry-server`: registra y descubre instancias.
- `gateway`: entrada externa; enruta `/api/**`, Swagger y Actuator segun reglas.
- `auth-service`: usuarios, roles, JWT, clientes, asistencia de vendedores, endpoints internos para vendedores/roles.
- `catalogo-service`: productos, categorias, visibilidad web y datos de producto.
- `tienda-service`: tiendas, terminales POS, zonas de cobertura y estado online.
- `inventario-service`: stock por tienda, reservas, movimientos, idempotencia por operacion.
- `venta-service`: orquestador central de venta fisica/online, pagos, comprobantes, compensaciones, outbox.
- `auditoria-service`: almacena eventos de auditoria consultables.
- `delivery-service`: solicitudes de delivery, repartidores, seguimiento y activacion/cancelacion interna.

## Comunicacion entre servicios
| Origen | Destino | Cliente | Endpoint/Mapping detectado | Archivo |
| --- | --- | --- | --- | --- |
| auth-service | auditoria-service | AuditoriaClient |  | services\auth-service\src\main\java\com\libwill\auth\client\AuditoriaClient.java |
| catalogo-service | auditoria-service | AuditoriaClient |  | services\catalogo-service\src\main\java\com\libwill\catalogo\client\AuditoriaClient.java |
| tienda-service | auditoria-service | AuditoriaClient |  | services\tienda-service\src\main\java\com\libwill\tienda\client\AuditoriaClient.java |
| inventario-service | auditoria-service | AuditoriaClient |  | services\inventario-service\src\main\java\com\libwill\inventario\client\AuditoriaClient.java |
| inventario-service | catalogo-service | CatalogoProductosClient | /{id} | services\inventario-service\src\main\java\com\libwill\inventario\client\CatalogoProductosClient.java |
| inventario-service | tienda-service | TiendaClient | /api/tiendas/{id} | services\inventario-service\src\main\java\com\libwill\inventario\client\TiendaClient.java |
| venta-service | auditoria-service | AuditoriaClient |  | services\venta-service\src\main\java\com\libwill\ventas\client\AuditoriaClient.java |
| venta-service | auth-service | AuthVendedoresClient | /{tiendaId}/vendedores | services\venta-service\src\main\java\com\libwill\ventas\client\AuthVendedoresClient.java |
| venta-service | catalogo-service | CatalogoProductosClient | /{id} | services\venta-service\src\main\java\com\libwill\ventas\client\CatalogoProductosClient.java |
| venta-service | auth-service | ClienteClient | /{id} | services\venta-service\src\main\java\com\libwill\ventas\client\ClienteClient.java |
| venta-service | delivery-service | DeliveryClient | /api/delivery/internal/ventas/{ventaId}/activar, /api/delivery/internal/ventas/{ventaId}/cancelar | services\venta-service\src\main\java\com\libwill\ventas\client\DeliveryClient.java |
| venta-service | inventario-service | InventarioClient | /tiendas/{tiendaId}/productos/{productoId}/stock, /descontar, /reservar, /liberar-reserva, /confirmar-reserva, /reponer | services\venta-service\src\main\java\com\libwill\ventas\client\InventarioClient.java |
| venta-service | tienda-service | TiendaClient | /api/tiendas/{id}, /api/tiendas/{tiendaId}/terminales/{terminalId} | services\venta-service\src\main\java\com\libwill\ventas\client\TiendaClient.java |
| delivery-service | auditoria-service | AuditoriaClient | /api/auditoria/eventos | services\delivery-service\src\main\java\com\libwill\delivery\client\AuditoriaClient.java |
| delivery-service | auth-service | AuthClient | /api/auth/internal/usuarios/{usuarioId}/roles/repartidor | services\delivery-service\src\main\java\com\libwill\delivery\client\AuthClient.java |
| delivery-service | tienda-service | TiendaClient | /api/tiendas/{tiendaId} | services\delivery-service\src\main\java\com\libwill\delivery\client\TiendaClient.java |
| delivery-service | venta-service | VentaContextClient | /api/ventas/internal/{ventaId}/delivery-context, /api/ventas/internal/{ventaId}/entregada | services\delivery-service\src\main\java\com\libwill\delivery\client\VentaContextClient.java |

## Orquestadores y servicios de soporte
- Orquestador principal: `venta-service`.
- Orquestador de delivery: `delivery-service`, dependiente del contexto de venta.
- Seguridad central: `auth-service` genera JWT; Gateway y servicios validan JWT.
- Entrada externa: `gateway`.
- Auditoria: `auditoria-service`, llamado por multiples servicios.
- Datos maestros: `catalogo-service`, `tienda-service`.
- Stock critico: `inventario-service`.

## Pago-service y comprobante-service
No se encontraron microservicios separados `pago-service` ni `comprobante-service`. Pagos y comprobantes estan implementados dentro de `venta-service`, principalmente en `PagoService`, `PagoController`, `ComprobanteService` y `ComprobanteController`.

## Hallazgos clave
- Arquitectura distribuida real con base de datos por servicio.
- `venta-service` concentra la mayor complejidad y orquestacion.
- Outbox interno ya existe en `venta-service`, pero aun no hay broker externo.
- Seguridad esta duplicada de forma defensiva: Gateway y servicios validan.
- Los archivos legacy `pago-ms`, `orden-ms`, `producto`, `auth`, `catalogo` siguen en config-repo y deben permanecer marcados como legado/no usados.
