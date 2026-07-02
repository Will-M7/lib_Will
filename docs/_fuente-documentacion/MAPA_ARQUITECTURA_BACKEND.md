# Mapa arquitectura backend

## Arbol de arquitectura
```text
LibWill Backend
├── Infraestructura
│   ├── config-server :7071 -> infra/config-repo
│   ├── registry-server :7081 -> Eureka
│   └── gateway :7091 -> entrada externa /api/**
├── Dominios core
│   ├── auth-service :8041 -> db_auth
│   ├── catalogo-service :8081 -> db_catalogo
│   ├── tienda-service :8083 -> db_tiendas
│   ├── inventario-service :8085 -> db_inventario
│   └── venta-service :8087 -> db_venta
├── Soporte operacional
│   ├── auditoria-service :8089 -> db_auditoria
│   └── delivery-service :8091 -> db_delivery
└── Observabilidad
    ├── Prometheus
    ├── Grafana
    ├── Loki
    └── Promtail
```

## Diagrama Mermaid
```mermaid
flowchart LR
    Client[Cliente / Postman / Frontend] --> GW[Gateway :7091]
    GW --> Auth[auth-service :8041]
    GW --> Cat[catalogo-service :8081]
    GW --> Tda[tienda-service :8083]
    GW --> Inv[inventario-service :8085]
    GW --> Ven[venta-service :8087]
    GW --> Aud[auditoria-service :8089]
    GW --> Del[delivery-service :8091]

    Config[config-server :7071] -. config .-> GW
    Config -. config .-> Auth
    Config -. config .-> Cat
    Config -. config .-> Tda
    Config -. config .-> Inv
    Config -. config .-> Ven
    Config -. config .-> Aud
    Config -. config .-> Del

    Eureka[registry-server :7081] -. discovery .-> GW
    Eureka -. discovery .-> Auth
    Eureka -. discovery .-> Cat
    Eureka -. discovery .-> Tda
    Eureka -. discovery .-> Inv
    Eureka -. discovery .-> Ven
    Eureka -. discovery .-> Aud
    Eureka -. discovery .-> Del

    Ven -->|Feign| Cat
    Ven -->|Feign| Auth
    Ven -->|Feign| Tda
    Ven -->|Feign| Inv
    Ven -->|Feign| Aud
    Ven -->|Feign| Del
    Del -->|Feign| Ven
    Del -->|Feign| Auth
    Del -->|Feign| Tda
```

## Relacion Gateway hacia servicios
| Ruta Gateway | Destino | Path |
| --- | --- | --- |
| auth-service-route | lb://auth-service | /api/auth/** |
| catalogo-service-route | lb://catalogo-service | /api/productos/**,/api/categorias/** |
| clientes-auth-service-route | lb://auth-service | /api/clientes/** |
| inventario-service-route | lb://inventario-service | /api/inventario/** |
| inventario-reportes-route | lb://inventario-service | /api/reportes/inventario/** |
| venta-service-route | lb://venta-service | /api/ventas/**,/api/pagos/**,/api/comprobantes/**,/api/reportes/ventas/**,/api/reportes/pagos/**,/api/reportes/comprobantes/** |
| tienda-service-route | lb://tienda-service | /api/tiendas/** |
| auditoria-service-route | lb://auditoria-service | /api/auditoria/** |
| delivery-service-route | lb://delivery-service | /api/delivery/** |
| libwill-swagger-route | lb://catalogo-service | /catalogo-service/swagger-ui/**,/catalogo-service/v3/api-docs/** |
| tienda-service-swagger-route | lb://tienda-service | /tienda-service/swagger-ui/**,/tienda-service/v3/api-docs/** |
| auditoria-service-swagger-route | lb://auditoria-service | /auditoria-service/swagger-ui/**,/auditoria-service/v3/api-docs/** |
| auth-service-swagger-route | lb://auth-service | /auth-service/swagger-ui/**,/auth-service/v3/api-docs/** |
| inventario-service-swagger-route | lb://inventario-service | /inventario-service/swagger-ui/**,/inventario-service/v3/api-docs/** |
| venta-service-swagger-route | lb://venta-service | /venta-service/swagger-ui/**,/venta-service/v3/api-docs/** |
| delivery-service-swagger-route | lb://delivery-service | /delivery-service/swagger-ui/**,/delivery-service/v3/api-docs/** |

## Relacion servicio a base de datos
| Servicio | BD | URL DEV detectada |
| --- | --- | --- |
| config-server | No aplica | No aplica |
| registry-server | No aplica | No aplica |
| gateway | No aplica | No aplica |
| auth-service | db_auth | jdbc:mysql://localhost:3315/db_auth?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Lima |
| catalogo-service | db_catalogo | jdbc:mysql://localhost:3311/db_catalogo?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Lima |
| tienda-service | db_tiendas | jdbc:mysql://localhost:3312/db_tiendas?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Lima |
| inventario-service | db_inventario | jdbc:mysql://localhost:3313/db_inventario?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Lima |
| venta-service | db_venta | jdbc:mysql://localhost:3314/db_venta?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Lima |
| auditoria-service | db_auditoria | jdbc:mysql://localhost:3316/db_auditoria?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Lima |
| delivery-service | db_delivery | jdbc:mysql://localhost:3317/db_delivery?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Lima |

## Relacion servicio a servicio por Feign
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

## Por que es arquitectura distribuida
- Cada servicio tiene responsabilidades de dominio separadas.
- Cada servicio principal tiene su propia base de datos.
- La comunicacion entre dominios es por HTTP/Feign y descubrimiento Eureka.
- Configuracion, discovery, entrada externa y observabilidad son componentes separados.

## Ventajas
- Escalado independiente por dominio.
- Separacion de fallos.
- Mejor asignacion de responsabilidades.
- Preparacion para eventos y procesamiento asincrono.

## Riesgos
- Consistencia eventual y fallos parciales.
- Acoplamiento sincrono por Feign.
- Necesidad de idempotencia y compensaciones.
- Mayor complejidad operativa.

## Crecimiento empresarial
Para mas tiendas, usuarios y ventas:
- Escalar `gateway`, `venta-service`, `inventario-service` y `auth-service`.
- Separar lectura/reportes con replicas o proyecciones.
- Migrar flujos criticos a eventos con Outbox + broker.
- Agregar cache para catalogo y tiendas.
- Fortalecer observabilidad con trazas distribuidas.

## Hallazgos clave
- La arquitectura ya esta preparada para crecer, pero aun depende de llamadas Feign sincronas.
- `venta-service` necesita monitoreo especial porque es el orquestador critico.
- Outbox es el primer paso correcto hacia asincronia futura.
