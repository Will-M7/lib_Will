# Estructura de carpetas de LibWill

Fecha del levantamiento: 23 de junio de 2026.

Este árbol se construyó únicamente desde `LibWill-Microservicios` y `LibWill-Front`. Se excluyeron carpetas generadas o de herramientas: `node_modules`, `dist`, `.angular`, `target`, `.git`, `.idea`, `.vscode`, `logs`, `_runtime-logs`, `build`, `tmp`, cachés y datos de ejecución. Su exclusión evita ruido; no significa que no puedan existir localmente.

## Backend: `LibWill-Microservicios`

```text
LibWill-Microservicios/
|-- docs/                              # notas y avances técnicos existentes
|-- infra/
|   |-- config-server/
|   |   |-- pom.xml
|   |   `-- src/main/{java,resources}/ # servidor Spring Cloud Config; puerto 7071
|   |-- registry-server/
|   |   |-- pom.xml
|   |   `-- src/main/{java,resources}/ # Eureka; puerto 7081
|   |-- gateway/
|   |   |-- pom.xml
|   |   `-- src/main/
|   |       |-- java/.../config/       # JWT, CORS y seguridad WebFlux
|   |       `-- resources/application.yml
|   |-- config-repo/                   # configuración centralizada dev/prod
|   |   |-- application.yml
|   |   |-- auth-service-{dev,prod}.yml
|   |   |-- catalogo-service-{dev,prod}.yml
|   |   |-- tienda-service-{dev,prod}.yml
|   |   |-- inventario-service-{dev,prod}.yml
|   |   |-- venta-service-{dev,prod}.yml
|   |   |-- auditoria-service-{dev,prod}.yml
|   |   |-- gateway-{dev,prod}.yml
|   |   `-- registry-server-{dev,prod}.yml
|   |-- db/migrations/                 # SQL auxiliar de infraestructura
|   `-- docker-compose.yml             # config-server, Eureka y Gateway
|-- services/
|   |-- auth-service/
|   |   |-- pom.xml
|   |   |-- src/main/java/com/libwill/auth/
|   |   |   |-- client/                # cliente Feign de auditoría
|   |   |   |-- config/                # seguridad, OpenAPI, seed y Feign
|   |   |   |-- controller/            # AuthController, ClienteController
|   |   |   |-- dto/
|   |   |   |-- entity/                # Usuario, Rol, Cliente, UsuarioTienda
|   |   |   |-- repository/
|   |   |   |-- security/              # JWT y UserDetails
|   |   |   `-- service/
|   |   `-- src/main/resources/
|   |       |-- application.yml
|   |       `-- db/migration/V1..V3
|   |-- catalogo-service/
|   |   |-- pom.xml
|   |   |-- src/main/java/com/libwill/catalogo/
|   |   |   |-- client/                # auditoría
|   |   |   |-- config/
|   |   |   |-- controller/            # productos y categorías
|   |   |   |-- dto/
|   |   |   |-- entity/                # Producto, Categoria, TipoProducto
|   |   |   |-- repository/
|   |   |   `-- service/
|   |   `-- src/main/resources/db/migration/V1..V2
|   |-- tienda-service/
|   |   |-- pom.xml
|   |   |-- src/main/java/com/libwill/tienda/
|   |   |   |-- client/                # auditoría
|   |   |   |-- config/
|   |   |   |-- controller/            # tiendas, terminales y zonas
|   |   |   |-- dto/
|   |   |   |-- entity/                # Tienda, TerminalPos, ZonaCobertura
|   |   |   |-- repository/
|   |   |   `-- service/
|   |   `-- src/main/resources/db/migration/V1
|   |-- inventario-service/
|   |   |-- pom.xml
|   |   |-- src/main/java/com/libwill/inventario/
|   |   |   |-- client/                # catálogo, tienda y auditoría
|   |   |   |-- config/
|   |   |   |-- controller/            # inventario y reportes
|   |   |   |-- dto/
|   |   |   |-- entity/                # StockProducto, MovimientoInventario
|   |   |   |-- repository/
|   |   |   |-- security/
|   |   |   `-- service/
|   |   `-- src/main/resources/db/migration/V1..V6
|   |-- venta-service/
|   |   |-- pom.xml
|   |   |-- src/main/java/com/libwill/ventas/
|   |   |   |-- client/                # catálogo, clientes, inventario, tienda, auditoría
|   |   |   |-- config/                # seguridad, Feign, storage y ShedLock
|   |   |   |-- controller/            # ventas, pagos, comprobantes y reportes
|   |   |   |-- dto/
|   |   |   |-- entity/                # Venta, PagoVenta, ComprobanteVenta, etc.
|   |   |   |-- repository/
|   |   |   |-- security/
|   |   |   `-- service/
|   |   `-- src/main/resources/db/migration/V1..V13
|   `-- auditoria-service/
|       |-- pom.xml
|       |-- src/main/java/com/libwill/auditoria/
|       |   |-- config/
|       |   |-- controller/
|       |   |-- dto/
|       |   |-- entity/
|       |   |-- repository/
|       |   `-- service/
|       `-- src/main/resources/db/migration/V1
`-- observability/
    |-- docker-compose.yml              # Prometheus, Loki, Promtail y Grafana
    |-- prometheus/
    |-- loki/
    |-- promtail/
    `-- grafana/provisioning/
```

### Carpetas backend que requieren contexto antes de modificarse

- `infra/config-repo`: determina puertos, bases de datos, Eureka, JWT y rutas del Gateway.
- `*/db/migration`: historial Flyway; no se deben editar migraciones ya aplicadas.
- `*/security` y `gateway/.../config`: controlan autenticación y autorización.
- `*/client`: contratos Feign entre microservicios.
- `observability` e `infra/docker-compose.yml`: infraestructura; este levantamiento solo los leyó.

## Frontend: `LibWill-Front`

```text
LibWill-Front/
|-- angular.json                       # build, serve, assets, SCSS y presupuestos
|-- package.json                       # scripts y dependencias
|-- postcss.config.json                # integración Tailwind/PostCSS
|-- tsconfig*.json
|-- public/
|   `-- favicon.ico
`-- src/
    |-- main.ts
    |-- styles.scss                    # variables y reglas globales
    |-- environments/
    |   |-- environment.ts
    |   `-- environment.production.ts # ambos apuntan al Gateway :7091
    `-- app/
        |-- app.config.ts              # Router, HttpClient/JWT y PrimeNG
        |-- app.routes.ts              # mapa completo de rutas y roles
        |-- app.ts / app.html / app.scss
        |-- core/
        |   |-- auth/auth.service.ts
        |   |-- guards/
        |   |   |-- auth.guard.ts
        |   |   `-- role.guard.ts
        |   |-- interceptors/jwt.interceptor.ts
        |   |-- models/                # 13 modelos de dominio frontend
        |   `-- services/              # 13 servicios HTTP/estado
        |-- layouts/
        |   |-- public-layout/
        |   |-- client-layout/
        |   |-- admin-layout/
        |   `-- pos-layout/
        |-- shared/
        |   `-- components/
        |       |-- product-card/
        |       `-- placeholder-page/
        `-- features/
            |-- public/
            |   |-- landing/
            |   |-- login/
            |   |-- catalogo/
            |   |-- producto-detalle/
            |   `-- carrito/
            |-- cliente/
            |   |-- checkout/
            |   |-- voucher/
            |   |-- mis-compras/
            |   `-- comprobantes/
            |-- admin/
            |   |-- dashboard/
            |   |-- productos/
            |   |-- categorias/
            |   |-- tiendas/
            |   |-- terminales/
            |   |-- inventario/
            |   |-- ventas/
            |   |-- pagos/
            |   |-- comprobantes/
            |   |-- reportes/
            |   `-- auditoria/
            `-- pos/
                `-- nueva-venta/
```

Cada pantalla o layout suele usar la tríada `*.ts` (lógica), `*.html` (estructura) y `*.scss` (diseño). Para un cambio puramente visual conviene empezar por HTML/SCSS y evitar `core/services`, `core/auth`, guards e interceptor.
