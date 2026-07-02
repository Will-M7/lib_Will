# Documentación técnica completa de LibWill

Fecha del levantamiento: 23 de junio de 2026  
Fuentes exclusivas: `D:\Aplicaciones_distribuidas\LibWill-Microservicios` y `D:\Aplicaciones_distribuidas\LibWill-Front`.

## 1. Propósito y alcance

LibWill es un sistema distribuido para una librería/papelería multitienda. Combina ecommerce público, cuenta cliente, compra online con reserva/pago por voucher, administración, comprobantes internos, inventario por tienda, auditoría, reportes y POS de venta física.

Este documento describe lo verificable en código. Cuando una capacidad del frontend no coincide con un controlador backend se señala explícitamente. No se consultaron otros proyectos ni bases de datos en ejecución.

Documentos complementarios:

- `ESTRUCTURA_CARPETAS_LIBWILL.md`: árbol útil.
- `MAPA_FRONTEND_LIBWILL.md`: detalle Angular.
- `MAPA_BACKEND_LIBWILL.md`: detalle Spring/microservicios.
- `GUIA_CAMBIOS_MANUALES_FRONTEND.md`: guía práctica de rediseño seguro.

## 2. Arquitectura general

```text
Navegador
   |
   v
Angular 21 :4200
   |
   | HTTP + Authorization: Bearer JWT
   v
Gateway Spring Cloud :7091
   |
   +-- auth-service       :8041 -> db_auth       :3315
   +-- catalogo-service   :8081 -> db_catalogo   :3311
   +-- tienda-service     :8083 -> db_tiendas    :3312
   +-- inventario-service :8085 -> db_inventario :3313
   +-- venta-service      :8087 -> db_venta      :3314
   `-- auditoria-service  :8089 -> db_auditoria  :3316

Config Server :7071
Eureka        :7081
Observabilidad: Prometheus + Loki + Promtail + Grafana
```

El frontend nunca debería llamar a los puertos internos: su `environment.apiUrl` apunta a `http://localhost:7091`. Gateway descubre servicios mediante Eureka y las aplicaciones cargan configuración desde Config Server.

## 3. Backend

### 3.1 Plataforma

- Java 17 y Spring Boot 3.5.x.
- Spring Cloud Config, Eureka, Gateway WebFlux y OpenFeign.
- JPA/Hibernate con MySQL.
- Flyway con validación y `ddl-auto: validate` en configuraciones activas de servicios.
- Spring Security/JWT; roles ADMIN, ADMIN_TIENDA, VENDEDOR y CLIENTE.
- Actuator, Micrometer/Prometheus y Springdoc/OpenAPI.
- Resilience4j en inventario/ventas; ShedLock en reservas de ventas.

No existe un POM raíz agregador confirmado: cada servicio/infraestructura es un proyecto Maven independiente.

### 3.2 Infraestructura

**config-server** (`infra/config-server`, 7071) sirve el repositorio nativo `infra/config-repo`. Aquí viven datasource, puertos, Eureka, JWT, circuit breakers y rutas Gateway. Cambiarlo afecta despliegue, no UI.

**registry-server** (`infra/registry-server`, 7081) es Eureka Server.

**gateway** (`infra/gateway`, 7091) autentica JWT, configura CORS y enruta:

- auth/clientes -> auth-service;
- productos/categorías -> catálogo;
- tiendas/terminales anidadas -> tienda;
- inventario y reportes inventario -> inventario;
- ventas/pagos/comprobantes/reportes comerciales -> venta;
- auditoría -> auditoria-service.

### 3.3 auth-service

Administra login, registro, usuarios, roles, clientes y alcance por tiendas. Emite un `accessToken` y respuestas con `usuarioId`, `roles`, `clienteId` y `tiendaIds`.

Entidades/tablas:

- `Usuario` -> `usuarios`;
- `Rol` -> `roles`, relación `usuarios_roles`;
- `Cliente` -> `clientes`;
- `UsuarioTienda` -> `usuarios_tiendas`.

Endpoints clave: `/api/auth/login`, `/register`, `/me`, `/admin/usuarios`, `/health`; CRUD/consulta de `/api/clientes`, búsqueda por documento y validación documental.

### 3.4 catalogo-service

Gestiona productos/categorías. `Producto` contempla tipo, SKU/código de barras, precios minorista/costo, categoría, datos SUNAT y estados de publicación. La migración transforma el legado `libros` en `productos`.

Endpoints: CRUD `/api/productos`, búsqueda `/sku/{sku}` y CRUD `/api/categorias`. El DELETE de producto implementa desactivación; el de categoría elimina según servicio.

### 3.5 tienda-service

Gestiona tiendas, estado/online, terminales POS y zonas de cobertura. Tablas: `tiendas`, `terminales_pos`, `zonas_cobertura`.

Endpoints: CRUD parcial `/api/tiendas`; cambios `/estado`, `/online`, `/offline`; terminales en `/api/tiendas/{tiendaId}/terminales`; zonas en `/api/tiendas/{tiendaId}/zonas`.

### 3.6 inventario-service

Gestiona `stock_productos` y `movimientos_inventario`. Distingue disponible/reservado, registra ingresos, descuento, reserva, liberación, confirmación y reposición. Valida producto/tienda mediante Feign.

Endpoint principal de lectura: `/api/inventario/tiendas/{tiendaId}/productos/{productoId}/stock`. No existe un GET raíz `/api/inventario` en el controlador leído. Reportes: `/api/reportes/inventario/stock-bajo` y `/movimientos/resumen`.

### 3.7 venta-service

Orquesta venta física/online y depende de catálogo, auth/clientes, inventario y tienda. El contrato de creación usa `items`, no `lineas`:

```json
{
  "clienteId": 1,
  "tiendaId": 1,
  "terminalId": 1,
  "canalVenta": "FISICA",
  "tipoComprobante": "TICKET",
  "metodoPago": "EFECTIVO",
  "items": [{ "productoId": 101, "cantidad": 2 }]
}
```

`terminalId` aplica al POS y `clienteId` puede ser nulo según migración. Online usa `canalVenta: ONLINE`, tienda, cliente, método y items.

Entidades/tablas: `ventas`, `venta_items`, `pagos_venta`, `series_comprobante`, `comprobantes_venta`, `comprobantes_venta_detalle`, `shedlock`.

Pagos:

1. `POST /api/pagos/ventas/{ventaId}` registra JSON con método, monto, referencia/observación.
2. `POST /api/pagos/{pagoId}/comprobante` adjunta multipart `archivo`.
3. `PATCH /api/pagos/{id}/aprobar|rechazar` revisa el pago.

Comprobantes internos: creación/consulta/listado/anulación y representación de TICKET, BOLETA o FACTURA.

Reportes reales confirmados: ventas resumen/por tienda/por canal, pagos resumen y comprobantes resumen bajo `/api/reportes/...`.

### 3.8 auditoria-service

Recibe eventos de otros servicios y permite consulta paginada. Tabla `eventos_auditoria`. Ruta real: `/api/auditoria/eventos`; GET restringido a ADMIN en su seguridad.

### 3.9 Comunicación

```text
auth/catalogo/tienda ---------------------> auditoría
inventario ------> catálogo + tienda ----> auditoría
ventas ----------> catálogo + clientes + inventario + tienda + auditoría
```

Feign propaga el JWT. Si cambia un DTO/ruta/nombre Eureka, deben sincronizarse cliente y servidor.

## 4. Bases de datos

| Servicio | Base dev | Tablas confirmadas |
|---|---|---|
| auth | `db_auth` | roles, usuarios, usuarios_roles, clientes, usuarios_tiendas |
| catálogo | `db_catalogo` | categorias, productos; libros como legado migrado |
| tienda | `db_tiendas` | tiendas, terminales_pos, zonas_cobertura |
| inventario | `db_inventario` | stock_productos, movimientos_inventario; stock_libros legado |
| venta | `db_venta` | ventas, venta_items, pagos_venta, series_comprobante, comprobantes_venta, comprobantes_venta_detalle, shedlock |
| auditoría | `db_auditoria` | eventos_auditoria |

No se inspeccionó contenido real de bases. Los nombres provienen de YAML, entidades y migraciones. Las migraciones aplicadas no deben editarse; crear siempre una versión nueva.

## 5. Frontend Angular

### 5.1 Plataforma

- Angular 21 standalone, Router y SCSS.
- Tailwind 4, PrimeNG/Aura, PrimeIcons.
- GSAP, Chart.js y Swiper instalados.
- Responsive global y lazy loading de cliente/admin/POS.
- Estado local con signals y RxJS; carrito/localStorage.

### 5.2 Estructura funcional

- `core`: auth, guards, interceptor, modelos y services.
- `layouts`: público, cliente, admin y POS.
- `features`: pantallas por área.
- `shared`: tarjeta de producto y placeholder.
- `styles.scss`: identidad global.
- `environment*`: Gateway.

### 5.3 Seguridad frontend

`AuthService` llama `/api/auth/login`, persiste JWT/usuario y normaliza formatos alternativos. `jwtInterceptor` añade Bearer a llamadas internas. `authGuard` exige token; `roleGuard` valida roles de cada padre de rutas.

Roles:

- cliente: CLIENTE, ADMIN o ADMIN_TIENDA;
- admin: ADMIN o ADMIN_TIENDA;
- POS: VENDEDOR, ADMIN o ADMIN_TIENDA.

La seguridad frontend mejora UX, pero la protección real debe mantenerse backend.

### 5.4 Pantallas y rutas

Público: `/`, `/catalogo`, `/productos/:id`, `/carrito`, `/login`.

Cliente: `/cliente/checkout`, `/cliente/voucher/:ventaId`, `/cliente/compras`, `/cliente/comprobantes`.

Admin: `/admin`, productos, categorías, tiendas, terminales, inventario, ventas, pagos, comprobantes, reportes y auditoría.

POS: `/pos`.

### 5.5 Servicios frontend

- catálogo: ProductoService/CategoriaService;
- carrito: CarritoService;
- venta: VentaService/PosService;
- pago/comprobante: PagoService/ComprobanteService;
- operación: TiendaService/TerminalService/InventarioService;
- gestión: ReporteService/AuditoriaService.

Todos los endpoints se centralizan en services y usan mapeo defensivo. Los componentes no deberían construir URL ni payloads complejos.

## 6. Flujos

### Login

```text
Login -> POST /api/auth/login -> accessToken + usuario/roles
      -> localStorage -> interceptor Bearer -> redirección por rol
```

### Compra online

```text
Catálogo -> Carrito local -> Checkout
         -> POST /api/ventas (ONLINE, cliente, tienda, método, items)
         -> ventaId -> Voucher
```

### Voucher, aprobación y comprobante

```text
Crear pago JSON -> obtener pagoId -> subir archivo multipart
-> EN_REVISION -> admin aprueba/rechaza con PATCH
-> aprobado -> comprobante interno consultable
```

### POS

```text
Vendedor -> tienda/terminal -> productos + stock
-> carrito POS -> POST /api/ventas (FISICA, terminal, items)
-> ticket visual / impresión simple
```

### CRUD admin

Productos/categorías/tiendas se gestionan mediante services. Terminales reales son recursos anidados por tienda. Inventario debe apoyarse en los endpoints específicos de stock/movimiento.

## 7. Inconsistencias contractuales actuales

| Área | Frontend | Backend confirmado | Recomendación futura |
|---|---|---|---|
| Auditoría | `/api/auditoria` | `/api/auditoria/eventos` | ajustar base del service |
| Reportes | rutas genéricas | rutas agrupadas ventas/pagos/comprobantes/inventario | adaptar ReporteService |
| Inventario listado | GET raíz/por tienda | stock específico y movimientos | diseñar agregado o consumir rutas reales |
| Comprobante por venta | `/venta/{id}` | `/ventas/{id}` | cambiar en ComprobanteService |
| Terminal CRUD global | `/api/terminales` | terminales anidadas por tienda | centralizar todo bajo tienda |

La UI ya posee fallbacks en estas áreas. La documentación no modifica estos contratos.

## 8. Cambios manuales seguros del frontend

Para rediseñar:

- cambia `styles.scss` para identidad global;
- cambia `*.html` y `*.scss` de la pantalla;
- cambia layout HTML/SCSS para navegación;
- cambia `product-card` para tarjetas compartidas.

No cambies por estética:

- services, modelos de payload, AuthService, interceptor o guards;
- rutas, environment o configuración Angular;
- bindings/eventos/formControlName aunque estén en HTML.

Landing, catálogo, carrito, login, dashboard, CRUD, voucher y POS tienen carpetas independientes bajo `features`. La guía complementaria lista archivos concretos.

## 9. Áreas críticas

- JWT/roles y secretos/configuración.
- rutas Gateway/Eureka.
- contratos `items`, pagos multipart, filtros y enums.
- reservas/stock/idempotencia.
- migraciones Flyway.
- almacenamiento de vouchers.
- lazy loading de Chart.js/reportes y POS.

## 10. Recomendaciones

1. Mantener Gateway como único origen HTTP del frontend.
2. Corregir discrepancias de reportes/auditoría/inventario en services, nunca repartidas en componentes.
3. Conservar mapeos defensivos y añadir pruebas de contrato.
4. Separar cambios visuales de cambios de integración.
5. No editar migraciones existentes.
6. No exponer secretos ni tokens.
7. Probar los cuatro roles después de tocar rutas/guards.
8. Probar compra online, voucher/aprobación/comprobante y POS después de tocar ventas/pagos/inventario.
9. Ejecutar build frontend y pruebas Maven del módulo afectado antes de entregar cambios futuros.
10. Documentar cualquier endpoint nuevo tanto en backend como en service Angular.

## 11. Estado de confirmación

Confirmado desde código: módulos, puertos dev, bases, entidades/tablas, controladores, rutas Gateway, JWT/roles, Feign, migraciones, layouts/rutas Angular, services/modelos/pantallas y dependencias.

No confirmado desde código analizado: datos reales actuales de bases, disponibilidad de servicios en este momento, configuración productiva efectiva desplegada, tracing distribuido, uso activo de Swiper y existencia de módulos Java para configuraciones heredadas `orden-ms`, `pago-ms` o `producto`.
