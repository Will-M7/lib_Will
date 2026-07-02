# Mapa técnico del backend LibWill

## 1. Panorama

El backend es un sistema Spring Boot/Java 17 distribuido. La configuración se centraliza con Spring Cloud Config, el descubrimiento usa Eureka y el acceso externo converge en Spring Cloud Gateway.

```text
Frontend Angular
      |
      v
Gateway :7091 -- valida JWT y enruta por Eureka
      |
      +--> auth-service       :8041
      +--> catalogo-service   :8081
      +--> tienda-service     :8083
      +--> inventario-service :8085
      +--> venta-service      :8087
      `--> auditoria-service  :8089

Config Server :7071 --> entrega configuración
Eureka        :7081 --> registro y descubrimiento
```

Tecnologías confirmadas: Spring Boot 3.5.x, Spring Cloud 2025.x, Java 17, JPA/Hibernate, MySQL, Flyway, Eureka, OpenFeign, JWT/OAuth2 Resource Server, Actuator, Prometheus y Springdoc/OpenAPI. Inventario y ventas incorporan Resilience4j; ventas usa ShedLock para la expiración programada de reservas.

## 2. Infraestructura

### Config Server

- Ruta: `infra/config-server`.
- Puerto: `7071`.
- Perfil: `native`.
- Lee `infra/config-repo` mediante `CONFIG_REPO_LOCATION`.
- Expone Actuator `health`, `info` y `prometheus`.
- Modificarlo cuando cambie la estrategia de configuración. No modificarlo para cambiar una regla de negocio.

### Registry Server / Eureka

- Ruta: `infra/registry-server`.
- Puerto: `7081`.
- No se registra a sí mismo ni descarga otro registro.
- Permite que Gateway y clientes Feign localicen servicios por nombre.

### Gateway

- Ruta: `infra/gateway`.
- Puerto: `7091`.
- Componentes relevantes: `SecurityConfig`, `JwtProperties` y `CorsGlobalConfig`.
- Valida JWT, aplica CORS y enruta con `lb://nombre-servicio`.
- Rutas confirmadas:
  - `/api/auth/**` y `/api/clientes/**` -> `auth-service`.
  - `/api/productos/**` y `/api/categorias/**` -> `catalogo-service`.
  - `/api/tiendas/**` -> `tienda-service`.
  - `/api/inventario/**` y `/api/reportes/inventario/**` -> `inventario-service`.
  - `/api/ventas/**`, `/api/pagos/**`, `/api/comprobantes/**`, `/api/reportes/ventas/**`, `/api/reportes/pagos/**` y `/api/reportes/comprobantes/**` -> `venta-service`.
  - `/api/auditoria/**` -> `auditoria-service`.
- Login, registro, health, OPTIONS y documentación están permitidos según reglas específicas. Las rutas de catálogo/cliente/inventario/venta solo son públicas si se activan propiedades `libwill.security.*`; en `gateway-dev.yml` están en `false`.

### Configuraciones heredadas

En `infra/config-repo` también existen archivos como `auth-dev.yml`, `catalogo-dev.yml`, `producto-dev.yml`, `orden-ms-dev.yml` y `pago-ms-dev.yml`. No existe un módulo Java correspondiente a `orden-ms`, `pago-ms` o `producto` dentro de las carpetas analizadas. Se consideran configuraciones heredadas/no activas, no microservicios reales confirmados.

## 3. Microservicios

### 3.1 auth-service

**Responsabilidad:** autenticación, emisión de JWT, usuarios, roles, clientes y alcance por tiendas.

- Puerto: `8041`.
- Base: MySQL `db_auth`, puerto local `3315` en configuración dev.
- Entidades: `Usuario`, `Rol`, `Cliente`, `UsuarioTienda`; enum `TipoDocumento`.
- Repositorios: `UsuarioRepository`, `RolRepository`, `ClienteRepository`, `UsuarioTiendaRepository`.
- Servicios: `AuthService`, `ClienteService`, `UsuarioScopeService`, `AuditoriaClientService`.
- Seguridad: `JwtService`, `UserDetailsServiceImpl`, `UsuarioAutenticado` y `SecurityConfig`.
- Seed: `DataSeeder`.
- Comunicación: Feign hacia `auditoria-service`, propagando autenticación.

Endpoints principales confirmados:

- `POST /api/auth/login`
- `POST /api/auth/register`
- `GET /api/auth/me`
- `POST /api/auth/admin/usuarios` (ADMIN)
- `GET /api/auth/health`
- `GET /api/clientes`
- `GET /api/clientes/{id}`
- `GET /api/clientes/documento/{tipoDocumento}/{numeroDocumento}`
- `POST /api/clientes`
- `PUT /api/clientes/{id}`
- `PATCH /api/clientes/{id}/desactivar`
- `POST /api/clientes/validar-documento`

Tablas Flyway: `roles`, `usuarios`, `usuarios_roles`, `clientes`, `usuarios_tiendas`. La migración V3 agrega alcance de usuario/cliente y asociación con tiendas.

### 3.2 catalogo-service

**Responsabilidad:** catálogo general de categorías y productos, incluidos datos comerciales y SUNAT.

- Puerto: `8081`.
- Base: MySQL `db_catalogo`, puerto `3311`.
- Entidades: `Categoria`, `Producto`; enum `TipoProducto`.
- Repositorios: `CategoriaRepository`, `ProductoRepository`.
- Servicios: `CategoriaService`, `ProductoService`, `AuditoriaClientService`.
- Seed: `DemoDataSeeder`.
- Comunicación: Feign hacia auditoría.

Endpoints:

- `GET/POST /api/categorias`
- `GET/PUT/DELETE /api/categorias/{id}`
- `GET/POST /api/productos`
- `GET/PUT/DELETE /api/productos/{id}`; el DELETE desactiva el producto.
- `GET /api/productos/sku/{sku}`

Tablas: `categorias`; la tabla histórica `libros` se migra a `productos`. `productos` contiene campos como SKU, código de barras, nombre, descripción, tipo, categoría, precio minorista/costo, unidad de medida y afectación IGV, además de estado/visibilidad según entidad y migración.

### 3.3 tienda-service

**Responsabilidad:** tiendas físicas, estado operativo, terminales POS y zonas de cobertura.

- Puerto: `8083`.
- Base: MySQL `db_tiendas`, puerto `3312`.
- Entidades: `Tienda`, `TerminalPos`, `ZonaCobertura`; enum `EstadoTienda`.
- Repositorios: uno por entidad.
- Servicios: `TiendaService`, `TerminalPosService`, `ZonaCoberturaService`, `AuditoriaClientService`.
- Comunicación: Feign hacia auditoría.

Endpoints:

- `GET/POST /api/tiendas`
- `GET/PUT /api/tiendas/{id}`
- `GET /api/tiendas/codigo/{codigo}`
- `PATCH /api/tiendas/{id}/estado`
- `PATCH /api/tiendas/{id}/online`
- `PATCH /api/tiendas/{id}/offline`
- `GET/POST /api/tiendas/{tiendaId}/terminales`
- `GET /api/tiendas/{tiendaId}/terminales/{terminalId}`
- `PATCH /api/tiendas/{tiendaId}/terminales/{terminalId}/sync`
- `GET/POST /api/tiendas/{tiendaId}/zonas`
- `DELETE /api/tiendas/{tiendaId}/zonas/{zonaId}`

Tablas: `tiendas`, `terminales_pos`, `zonas_cobertura`.

### 3.4 inventario-service

**Responsabilidad:** stock por tienda/producto, cantidades reservadas, movimientos, reposiciones y reportes de stock.

- Puerto: `8085`.
- Base: MySQL `db_inventario`, puerto `3313`.
- Entidades: `StockProducto`, `MovimientoInventario`; enum `TipoMovimiento`.
- Repositorios: `StockProductoRepository`, `MovimientoInventarioRepository`.
- Servicios: `InventarioService`, `ReporteInventarioService`, validadores de catálogo/tienda y auditoría.
- Comunicación Feign: `catalogo-service`, `tienda-service`, `auditoria-service`.
- Resilience4j: circuit breakers `catalogoProductos` y `tiendaService`.

Endpoints:

- `GET /api/inventario/tiendas/{tiendaId}/productos/{productoId}/stock`
- `POST /api/inventario/tiendas/{tiendaId}/productos/{productoId}/ingresos`
- `POST /api/inventario/descontar`
- `POST /api/inventario/reservar`
- `POST /api/inventario/liberar-reserva`
- `POST /api/inventario/confirmar-reserva`
- `POST /api/inventario/reponer`
- `GET /api/inventario/movimientos`
- `GET /api/inventario/tiendas/{tiendaId}/productos/{productoId}/movimientos`
- `GET /api/reportes/inventario/stock-bajo`
- `GET /api/reportes/inventario/movimientos/resumen`

Tablas: la histórica `stock_libros` migra a `stock_productos`; también `movimientos_inventario`. Migraciones posteriores agregan tienda, operación, línea y tipo REPOSICION.

### 3.5 venta-service

**Responsabilidad:** ventas físicas/online, reservas, pagos con voucher, comprobantes internos y reportes comerciales.

- Puerto: `8087`.
- Base: MySQL `db_venta`, puerto `3314`.
- Entidades principales: `Venta`, `VentaItem`, `PagoVenta`, `ComprobanteVenta`, `ComprobanteVentaDetalle`, `SerieComprobante`.
- Enums: `CanalVenta`, `EstadoVenta`, `EstadoPago`, `MetodoPago`, `TipoComprobante`, `EstadoComprobante`.
- Repositorios: ventas, pagos, comprobantes y series.
- Servicios: `VentaService`, `PagoService`, `ComprobanteService`, `ReporteVentaService`, `ExternalServiceFacade`, scheduler de expiración y auditoría.
- Comunicación Feign: catálogo, clientes/auth, inventario, tienda y auditoría.
- Archivos de pago: `storage/pagos/comprobantes`, máximo configurado 5 MB.
- Reservas: scheduler cada 300000 ms y coordinación ShedLock.

Ventas:

- `POST/GET /api/ventas`
- `GET /api/ventas/{id}`
- `GET /api/ventas/{id}/detalle`
- `PATCH /api/ventas/{id}/anular`
- `PATCH /api/ventas/{id}/confirmar-pago`
- `PATCH /api/ventas/{id}/expirar-reserva`
- `POST /api/ventas/expirar-reservas-vencidas`

Pagos:

- `POST /api/pagos/ventas/{ventaId}`: registra JSON.
- `POST /api/pagos/{pagoId}/comprobante`: carga multipart, parte `archivo`.
- `GET /api/pagos/{pagoId}`
- `GET /api/pagos/ventas/{ventaId}`
- `GET /api/pagos` con filtros `estadoPago`, `metodoPago`, `tiendaId`, `clienteId`, `ventaId` y fechas.
- `PATCH /api/pagos/{pagoId}/aprobar`
- `PATCH /api/pagos/{pagoId}/rechazar`
- `GET /api/pagos/{pagoId}/comprobante`

Comprobantes:

- `POST /api/comprobantes/ventas/{ventaId}`
- `GET /api/comprobantes/{id}`
- `GET /api/comprobantes/ventas/{ventaId}`
- `GET /api/comprobantes` con filtros y paginación.
- `PATCH /api/comprobantes/{id}/anular`
- `GET /api/comprobantes/{id}/representacion`

Reportes confirmados:

- `GET /api/reportes/ventas/resumen`
- `GET /api/reportes/ventas/por-tienda`
- `GET /api/reportes/ventas/por-canal`
- `GET /api/reportes/pagos/resumen`
- `GET /api/reportes/comprobantes/resumen`

Tablas: `ventas`, `venta_items`, `pagos_venta`, `series_comprobante`, `comprobantes_venta`, `comprobantes_venta_detalle`, `shedlock`. Las migraciones V1-V13 agregan cliente opcional, producto, tienda/terminal, operación, anulación, línea, canal/método, pagos y comprobantes.

### 3.6 auditoria-service

**Responsabilidad:** recibir y consultar eventos transversales del sistema.

- Puerto: `8089`.
- Base: MySQL `db_auditoria`, puerto `3316`.
- Entidad: `EventoAuditoria`; enum `ResultadoAuditoria`.
- Repositorio/servicio: `EventoAuditoriaRepository`, `EventoAuditoriaService`.
- Endpoints:
  - `POST /api/auditoria/eventos` para roles internos/autenticados.
  - `GET /api/auditoria/eventos` paginado y filtrable; seguridad de servicio: solo ADMIN.
  - `GET /api/auditoria/eventos/{id}`.
- Tabla: `eventos_auditoria`, con índices por fecha, usuario, tienda, cliente, entidad, acción, servicio y operación.

## 4. Comunicación entre servicios

```text
auth ---------> auditoría
catálogo -----> auditoría
tienda -------> auditoría
inventario ---> catálogo + tienda + auditoría
ventas -------> catálogo + auth/clientes + inventario + tienda + auditoría
```

Los clientes Feign usan nombres Eureka. Configuraciones `FeignAuthPropagationConfig`/`FeignAuthRelayConfig` propagan el Bearer token para preservar identidad y permisos. Resilience4j evita que fallos transitorios de dependencias externas derriben de inmediato ventas/inventario.

## 5. Seguridad JWT

- `auth-service` genera el token.
- Gateway y servicios protegidos verifican firma/issuer mediante propiedades `jwt`.
- Roles usados: `ROLE_ADMIN`, `ROLE_ADMIN_TIENDA`, `ROLE_VENDEDOR`, `ROLE_CLIENTE`.
- La autorización existe tanto en Gateway como en servicios; cambiar una sola capa puede producir 401/403 difíciles de diagnosticar.
- Precaución crítica: los secretos aparecen en configuración dev. No deben reutilizarse en producción ni documentarse fuera de un entorno controlado.

## 6. Observabilidad

- Todos los servicios principales exponen Actuator y métricas Prometheus.
- `observability/docker-compose.yml` define Prometheus `29090`, Loki `23100`, Grafana `23000` y Promtail.
- Promtail recolecta logs; Grafana provisiona datasources. No se confirmó tracing distribuido en los POM o compose analizados.

## 7. Qué modificar y con qué cuidado

### Cambios relativamente seguros

- DTOs de respuesta si se actualizan simultáneamente mapeos y consumidores.
- Servicios de dominio para nuevas reglas acompañadas de pruebas.
- Nuevos endpoints sin alterar los existentes.
- Nuevas migraciones Flyway con versión superior.

### Cambios delicados

- `infra/config-repo`: un cambio afecta arranque, puertos, DB y descubrimiento.
- contratos Feign, nombres de servicio Eureka y rutas Gateway.
- payload de `CrearVentaRequest`, pagos y comprobantes: el frontend depende de ellos.
- reglas JWT/roles en Gateway y servicios.
- scheduler/ShedLock y operaciones idempotentes de inventario/venta.

### No tocar sin plan de migración

- migraciones Flyway ya aplicadas;
- nombres de tablas/columnas usados por JPA;
- issuer/secret JWT de un solo componente de forma aislada;
- DELETE/desactivación de catálogo sin revisar semántica;
- reservas, confirmación y reposición de stock sin pruebas de flujo completo;
- archivos Docker/DB en una modificación puramente visual del frontend.

## 8. Observaciones verificables importantes

- No existe un `pom.xml` agregador en la raíz; cada módulo Maven es independiente.
- El Gateway es la URL que debe usar el frontend: `http://localhost:7091` en dev.
- El backend expone auditoría bajo `/api/auditoria/eventos`, no en la raíz `/api/auditoria`.
- Los reportes reales están agrupados como `/api/reportes/ventas/...`, `/pagos/resumen`, `/comprobantes/resumen` e `/inventario/...`; no se confirmaron endpoints genéricos `/api/reportes/resumen` o `/ventas-por-dia`.
- Las terminales reales están anidadas en `/api/tiendas/{tiendaId}/terminales`; no se confirmó un controlador `/api/terminales` independiente.
