# Mapa técnico del frontend oficial LibWill

## 1. Arquitectura

Aplicación Angular 21 con componentes standalone, Router, SCSS y carga diferida. No usa NgModules de funcionalidades. La separación principal es:

```text
app.routes.ts
|-- layouts     -> marcos de navegación
|-- features    -> pantallas por área funcional
|-- core        -> autenticación, guards, HTTP, modelos y servicios
`-- shared      -> componentes reutilizables
```

Dependencias principales de `package.json`:

- Angular 21.2 y RxJS 7.8.
- Tailwind CSS 4 mediante PostCSS.
- PrimeNG 21, PrimeUIX Aura y PrimeIcons.
- GSAP para entrada ligera de la landing.
- Chart.js para reportes.
- Swiper instalado y disponible; su uso activo no se confirmó en los componentes revisados.

`angular.json` configura `src/main.ts`, SCSS global, assets desde `public`, build de producción con hashing y presupuestos de 750 kB de advertencia/1 MB de error para bundle inicial.

## 2. Arranque y configuración global

- `src/main.ts`: arranque Angular.
- `src/app/app.config.ts`: registra Router, scroll/restauración, HttpClient con interceptor JWT y PrimeNG Aura.
- `src/app/app.routes.ts`: fuente única de rutas, lazy loading y roles.
- `src/styles.scss`: variables CSS, reset, tipografía, responsive global y estilos heredados comunes.
- `src/environments/environment.ts` y `.production.ts`: `apiUrl: http://localhost:7091`.
- `public/favicon.ico`: único asset público confirmado.

```text
Componente -> Service -> HttpClient -> jwtInterceptor
                                      |
                                      +-- agrega Bearer JWT
                                      `-- prefija /api con Gateway :7091
```

## 3. Rutas y autorización

### Públicas

| Ruta | Componente | Función |
|---|---|---|
| `/` | `Landing` dentro de `PublicLayout` | portada premium |
| `/catalogo` | `Catalogo` | búsqueda/filtro y productos |
| `/productos/:id` | `ProductoDetalle` | detalle y agregado al carrito |
| `/carrito` | `Carrito` | cantidades, subtotal y continuación |
| `/login` | `Login` | autenticación y redirección por rol |

### Cliente

El padre `/cliente` usa `ClientLayout`, `authGuard` y `roleGuard`. Admite `ROLE_CLIENTE`, `ROLE_ADMIN` y `ROLE_ADMIN_TIENDA`.

- `/cliente/checkout` -> `Checkout` (lazy).
- `/cliente/voucher/:ventaId` -> `Voucher` (lazy).
- `/cliente/compras` -> `MisCompras` (lazy).
- `/cliente/comprobantes` -> `ComprobantesCliente` (lazy).

### Administración

El padre `/admin` usa `AdminLayout`, autenticación y roles `ROLE_ADMIN`/`ROLE_ADMIN_TIENDA`. Todos sus hijos son lazy:

- dashboard `/admin`;
- productos, categorías, tiendas, terminales e inventario;
- ventas, pagos y comprobantes;
- reportes y auditoría.

### POS

`/pos` carga de forma diferida `PosLayout` y `NuevaVentaPos`. Admite `ROLE_VENDEDOR`, `ROLE_ADMIN` y `ROLE_ADMIN_TIENDA`; no cliente.

La ruta comodín redirige a `/`.

## 4. Core

### Auth

`core/auth/auth.service.ts`:

- `POST /api/auth/login`;
- acepta defensivamente `token`, `accessToken` o `jwt`;
- guarda `libwill_token` y `libwill_user` en `localStorage`;
- combina usuario almacenado y payload JWT;
- extrae `usuarioId`, `clienteId`, roles y `tiendaIds`;
- ofrece `logout`, `isAuthenticated`, `getCurrentUser`, `getClienteId`, `getRoles`, `hasRole` y `hasAnyRole`.

Modificarlo solo para cambios reales de contrato de autenticación. No es un archivo de diseño.

### Guards

- `auth.guard.ts`: si no hay token, redirige a `/login?returnUrl=...`.
- `role.guard.ts`: compara `route.data.roles`; si falla, redirige a `/`.

### Interceptor

`jwt.interceptor.ts` considera internas las URL que comienzan con el Gateway o `/api/`, convierte rutas relativas `/api/...` en absolutas y añade `Authorization: Bearer <token>`.

### Modelos

- `auth.models.ts`: login/respuesta/usuario.
- `producto.model.ts`, `categoria.model.ts`: catálogo y payloads admin.
- `carrito.model.ts`: producto + cantidad.
- `venta.model.ts`: venta online y resumen.
- `pago.model.ts`: estado, voucher y revisión.
- `comprobante.model.ts`: comprobantes internos.
- `tienda.model.ts`, `terminal.model.ts`, `inventario.model.ts`.
- `pos.model.ts`: contexto, ítems, payload y ticket POS.
- `reporte.model.ts`, `auditoria.model.ts`.

Los campos `raw` preservan el DTO original. Los mapeos defensivos aceptan nombres alternativos; esto reduce fallos visuales pero puede ocultar cambios de contrato, por lo que debe revisarse ante modificaciones backend.

## 5. Servicios y endpoints consumidos

| Servicio frontend | Base/endpoints principales | Uso |
|---|---|---|
| `AuthService` | `/api/auth/login` | sesión/JWT |
| `ProductoService` | `/api/productos`, `/{id}`; POST/PUT/DELETE | público y CRUD admin |
| `CategoriaService` | `/api/categorias`, `/{id}`; POST/PUT/DELETE | filtros, landing y CRUD |
| `CarritoService` | localStorage, sin HTTP | carrito público |
| `VentaService` | `/api/ventas`, `/{id}`, query `clienteId` | online, compras y admin |
| `PosService` | `POST /api/ventas` | venta física |
| `PagoService` | `/api/pagos`; `/ventas/{id}`; `/{id}/comprobante`; PATCH aprobar/rechazar | voucher/admin |
| `ComprobanteService` | `/api/comprobantes`, query cliente, `/{id}` | cliente/admin |
| `TiendaService` | `/api/tiendas` y terminales anidadas | admin/POS |
| `TerminalService` | agrega terminales desde tiendas; conserva base `/api/terminales` para CRUD | admin/POS |
| `InventarioService` | `/api/inventario/...` | stock admin/POS |
| `ReporteService` | `/api/reportes/...` | KPIs/gráficos |
| `AuditoriaService` | `/api/auditoria...` | consulta admin |
| `ApiService<T>` | base abstracta de listar | utilidad mínima |

Contratos importantes:

- Venta online envía `clienteId`, `tiendaId`, `canalVenta: ONLINE`, `tipoComprobante`, `metodoPago` e `items[{productoId,cantidad}]`.
- POS envía tienda, terminal, `canalVenta: FISICA`, comprobante, método e `items`.
- Voucher usa dos pasos: JSON `POST /api/pagos/ventas/{ventaId}` y luego multipart `POST /api/pagos/{pagoId}/comprobante` con `archivo`.
- Rechazo usa `PATCH` y `observacionRevision`.

### Diferencias frontend/backend detectadas por lectura de código

Estas no se inventan; resultan de comparar ambos repositorios:

- `AuditoriaService` consulta `/api/auditoria` y `/{id}`, mientras el backend expone `/api/auditoria/eventos` y `/eventos/{id}`.
- `ReporteService` espera `/api/reportes/resumen`, `/ventas`, `/ventas-por-dia`, etc. El backend confirmado expone `/api/reportes/ventas/resumen`, `/ventas/por-tienda`, `/ventas/por-canal`, `/pagos/resumen`, `/comprobantes/resumen` y `/api/reportes/inventario/...`.
- `InventarioService` contiene listados `/api/inventario`, `/tiendas/{id}` y `/productos/{id}` no presentes en el controlador backend; el endpoint confirmado de stock termina en `/stock`.
- `ComprobanteService.obtenerPorVenta` usa singular `/venta/{id}` y el backend usa plural `/ventas/{id}`.
- `TerminalService` compensa la inexistencia de un listado global backend agregando terminales anidadas por tienda; sus operaciones CRUD sobre `/api/terminales` no están confirmadas por controlador.

La UI implementa estados de error/fallback para varios de estos casos. Si se decide corregirlos, hacerlo exclusivamente en el service correspondiente.

## 6. Layouts

- `public-layout`: navbar responsive, menú móvil, carrito, login/compra y footer.
- `client-layout`: navegación catálogo/carrito/compras/comprobantes, usuario y logout.
- `admin-layout`: sidebar/topbar, menú de todos los módulos, usuario/rol, tienda y logout.
- `pos-layout`: barra compacta, contexto de caja, usuario, regreso condicional a admin y logout.

Para cambiar navegación visual, editar el HTML/SCSS del layout. Para cambiar visibilidad por rol, revisar también el TS y las rutas.

## 7. Pantallas

### Públicas

- **Landing:** hero, GSAP, categorías y destacados con fallback, beneficios, multitienda y CTA.
- **Catálogo:** carga productos/categorías, búsqueda local, filtro, loading/error/empty y agregado.
- **Detalle:** carga por ID, datos comerciales y carrito.
- **Carrito:** estado local, cantidades, subtotal y ruta login/checkout.
- **Login:** formulario reactivo, estado de error y redirección ADMIN/ADMIN_TIENDA/VENDEDOR/CLIENTE.

### Cliente

- **Checkout:** carrito, cliente, tienda/método, creación online y enlace al voucher.
- **Voucher:** validación PNG/JPEG/PDF, dos pasos de pago, consulta de estado y badges.
- **Mis compras:** ventas del cliente, estado de venta/pago, voucher y comprobante.
- **Comprobantes:** lista por cliente, estados y fallback.

### Admin

- **Dashboard:** agrega ventas, pagos, comprobantes y productos con KPIs/fallback.
- **Productos/Categorías:** CRUD, filtros, formularios modales y validaciones.
- **Tiendas/Terminales:** administración y filtros; terminales dependen de tienda.
- **Inventario:** filtros, stock efectivo y estado; depende de endpoints aún no alineados.
- **Ventas/Comprobantes:** listados y estados.
- **Pagos:** filtros, detalle, voucher, aprobar y rechazar.
- **Reportes:** filtros, KPIs y Chart.js; funciona con fallback si no hay endpoints.
- **Auditoría:** filtros, cards/tabla, detalle y metadata; actualmente requiere alinear la ruta base.

### POS

`NuevaVentaPos` carga tiendas, terminales, productos e inventario; permite buscar/agregar, editar cantidades, seleccionar comprobante/método, confirmar venta física y mostrar/imprimir un ticket visual.

## 8. Shared

- `product-card`: tarjeta reutilizada en landing/catálogo.
- `placeholder-page`: componente heredado disponible, aunque las rutas principales ya tienen pantallas reales.
- No se confirmaron pipes o directivas compartidas propias activas.

## 9. Estilos y rediseño

Orden recomendado para cambios visuales:

1. `src/styles.scss` para tokens globales, tipografía, reset y reglas generales.
2. `layouts/*/*.scss` y `.html` para navegación/estructura.
3. `features/<área>/<pantalla>/*.scss` y `.html` para la pantalla.
4. `shared/components/product-card` para tarjetas repetidas.
5. TS solo si cambia interacción, datos o condiciones.

No modificar por un rediseño: `environment*`, interceptor, guards, `AuthService`, services HTTP, modelos de payload, `app.config.ts` o rutas. Cambiar nombres de controles de formulario, eventos `(click)`, `formControlName`, `routerLink` o bindings puede romper lógica incluso si el archivo es HTML.

## 10. Lazy loading

Cliente, admin y POS usan `loadComponent`. Landing, catálogo, detalle, carrito y login son importaciones directas. Mantener lazy loading evita aumentar el bundle inicial; importar reportes/Chart.js de forma directa en raíz sería especialmente costoso.
