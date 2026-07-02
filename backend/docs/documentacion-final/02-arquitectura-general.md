# Arquitectura general

LibWill usa una arquitectura de microservicios con Spring Boot, Spring Cloud, Eureka, Gateway, Config Server, Feign, Flyway, Actuator y observabilidad.

## Componentes principales

- `config-server`: entrega configuracion centralizada desde `infra/config-repo`.
- `registry-server`: servidor Eureka para registro y descubrimiento.
- `gateway`: entrada unica al sistema, enruta peticiones y valida JWT.
- Microservicios de negocio: Auth, Catalogo, Tienda, Inventario, Venta y Auditoria.
- Bases de datos por servicio: cada dominio administra su propio esquema.
- Feign: comunicacion HTTP sincrona entre servicios.
- Flyway: migraciones versionadas por servicio.
- Actuator: health, metricas y endpoints tecnicos.
- Prometheus/Grafana/Loki/Promtail: monitoreo y logs.
- Circuit Breaker: errores controlados ante fallos de servicios dependientes.

## Diagrama general

```mermaid
flowchart LR
    U["Cliente / Postman / Frontend"] --> G["Gateway :7091"]
    G --> A["auth-service :8041"]
    G --> C["catalogo-service :8081"]
    G --> T["tienda-service :8083"]
    G --> I["inventario-service :8085"]
    G --> V["venta-service :8087"]
    G --> AU["auditoria-service :8089"]

    CFG["config-server :7071"] --> A
    CFG --> C
    CFG --> T
    CFG --> I
    CFG --> V
    CFG --> AU
    CFG --> G

    E["registry-server / Eureka :7081"] --- G
    E --- A
    E --- C
    E --- T
    E --- I
    E --- V
    E --- AU

    V -- Feign --> A
    V -- Feign --> C
    V -- Feign --> T
    V -- Feign --> I
    I -- Feign --> C
    I -- Feign --> T
    A -- best-effort --> AU
    C -- best-effort --> AU
    T -- best-effort --> AU
    I -- best-effort --> AU
    V -- best-effort --> AU

    A --> DBA["db_auth"]
    C --> DBC["db_catalogo"]
    T --> DBT["db_tiendas"]
    I --> DBI["db_inventario"]
    V --> DBV["db_venta"]
    AU --> DBAU["db_auditoria"]

    P["Prometheus :19090"] --> G
    P --> A
    P --> C
    P --> T
    P --> I
    P --> V
    P --> AU
    GF["Grafana :13000"] --> P
    PR["Promtail"] --> L["Loki :13100"]
```

## Bases de datos por servicio

No existen foreign keys reales entre bases de datos de microservicios distintos. Cuando un servicio necesita referenciar datos externos, guarda un ID logico y valida por contrato HTTP o por eventos futuros.

Ejemplos:

- `venta-service` guarda `clienteId`, pero el cliente vive en `auth-service`.
- `venta-service` guarda `productoId`, pero el producto vive en `catalogo-service`.
- `inventario-service` guarda `tiendaId`, pero la tienda vive en `tienda-service`.

## Seguridad

El Gateway es la entrada principal. Auth emite JWT y los servicios validan identidad segun su configuracion. El registro publico no acepta roles enviados por el cliente; los usuarios publicos se crean como `ROLE_CLIENTE`.

## Migraciones

Flyway esta integrado en Auth, Catalogo, Tienda, Inventario, Venta y Auditoria. En DEV/PROD Hibernate usa `ddl-auto=validate`, por lo que el esquema debe existir por migraciones versionadas.

## Reportes DEV

Los reportes basicos se mantienen dentro de los dominios actuales: ventas, pagos y comprobantes en `venta-service`; stock bajo y movimientos en `inventario-service`. No existe `reporte-service` en este cierre DEV.
