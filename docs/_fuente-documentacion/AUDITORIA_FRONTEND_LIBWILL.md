# AUDITORIA FRONTEND LIBWILL

Fecha: 2026-06-29
Frontend: D:\Aplicaciones_distribuidas\LibWill-Front
Backend base esperado: http://localhost:7091
Backend/documentacion usados como contraste:
- D:\Aplicaciones_distribuidas\Documentacion-LibWill\ENDPOINTS_BACKEND_COMPLETOS.md
- D:\Aplicaciones_distribuidas\Documentacion-LibWill\SEGURIDAD_BACKEND_ROLES_JWT.md
- D:\Aplicaciones_distribuidas\Documentacion-LibWill\FASE5_VALIDACION_FINAL_BACKEND.md

## 1. Estado actual del frontend

El frontend actual es una aplicacion Angular 21 standalone. Compila correctamente con `npm.cmd run build` y ya tiene estructura separada por `core`, `layouts`, `features` y `shared`.

No es solo una maqueta: existen pantallas publicas, de cliente, admin y POS; tambien hay servicios HTTP por dominio, modelos TypeScript, guards, interceptor JWT y persistencia de token/carrito en `localStorage`.

Estado general: FRONTEND PARCIALMENTE FUNCIONAL, compilable, pero no completamente alineado al backend real. La prioridad para volverlo funcional minimo debe ser corregir contratos HTTP y completar pantallas/servicios faltantes, no redisenar.

## 2. Framework y dependencias

Framework usado:
- Angular 21.2.x.
- Componentes standalone, sin NgModules funcionales.
- Router con `loadComponent` para cliente/admin/POS.
- HttpClient con interceptor funcional.
- Reactive Forms y FormsModule segun pantalla.
- SCSS.

Dependencias relevantes:
- `@angular/*` 21.2.x.
- `rxjs` 7.8.
- `primeng`, `primeicons`, `@primeuix/themes`.
- `tailwindcss`, `@tailwindcss/postcss`.
- `chart.js`.
- `gsap`.
- `swiper` instalado, sin evidencia de uso necesario para funcionalidad minima.

Observacion: para la etapa funcional minima, PrimeNG/GSAP/Chart.js no deben ser prioridad. Se pueden conservar, pero no invertir tiempo en animaciones, estilos ni componentes visuales avanzados.

## 3. Estructura del frontend

Estructura relevante:

```text
src/
  app/
    app.config.ts
    app.routes.ts
    app.ts/html/scss
    core/
      auth/
      guards/
      interceptors/
      models/
      services/
    features/
      public/
      cliente/
      admin/
      pos/
    layouts/
      public-layout/
      client-layout/
      admin-layout/
      pos-layout/
    shared/
      components/
  environments/
    environment.ts
    environment.production.ts
```

Configuracion del Gateway:
- `src/environments/environment.ts`: `apiUrl: 'http://localhost:7091'`.
- `src/environments/environment.production.ts`: tambien apunta a `http://localhost:7091`.

## 4. Rutas frontend actuales

### Publico

| Ruta | Componente | Estado |
|---|---|---|
| `/` | `Landing` | Funciona visualmente; usa categorias/productos con fallbacks demo. |
| `/catalogo` | `Catalogo` | Funcional, pero usa `ProductoService.listar()` contra `/api/productos` y no el endpoint publico real `/api/productos/publicos`. |
| `/productos/:id` | `ProductoDetalle` | Funcional base, pero debe usar `/api/productos/publicos/{id}` para publico. |
| `/carrito` | `Carrito` | Funcional local con `localStorage`. |
| `/login` | `Login` | Funcional base contra `/api/auth/login`. |

### Cliente

Padre `/cliente`: protegido por `authGuard` y `roleGuard` para `ROLE_CLIENTE`, `ROLE_ADMIN`, `ROLE_ADMIN_TIENDA`.

| Ruta | Componente | Estado |
|---|---|---|
| `/cliente` | redirect a `/cliente/compras` | OK. |
| `/cliente/checkout` | `Checkout` | Parcial. Crea venta online autenticada contra `/api/ventas`; debe validarse payload real y si conviene usar venta rapida publica/autenticada. |
| `/cliente/voucher/:ventaId` | `Voucher` | Parcial. Implementa subida de voucher en dos pasos. |
| `/cliente/compras` | `MisCompras` | Parcial. Lista por `clienteId` usando query en `/api/ventas`; debe confirmarse soporte backend. |
| `/cliente/comprobantes` | `ComprobantesCliente` | Parcial. Usa query `clienteId` en `/api/comprobantes`; debe confirmarse soporte backend. |

### Admin/Admin tienda

Padre `/admin`: protegido por `ROLE_ADMIN`, `ROLE_ADMIN_TIENDA`.

| Ruta | Componente | Estado |
|---|---|---|
| `/admin` | `DashboardAdmin` | Parcial. Agrega metricas desde listados generales. |
| `/admin/productos` | `ProductosAdmin` | Base CRUD existente. Debe alinear publico/admin. |
| `/admin/categorias` | `CategoriasAdmin` | Base CRUD existente. |
| `/admin/tiendas` | `TiendasAdmin` | Base CRUD existente. |
| `/admin/terminales` | `TerminalesAdmin` | Parcial. Listado global se arma consultando tiendas. CRUD `/api/terminales` no existe en endpoints confirmados. |
| `/admin/inventario` | `InventarioAdmin` | Parcial/no alineado. Rutas del service no coinciden con backend real. |
| `/admin/ventas` | `VentasAdmin` | Base listado existente. |
| `/admin/pagos` | `PagosAdmin` | Base listado/aprobacion/rechazo existente. |
| `/admin/comprobantes` | `ComprobantesAdmin` | Base listado existente. |
| `/admin/auditoria` | `AuditoriaAdmin` | No alineado: service usa `/api/auditoria`, backend expone `/api/auditoria/eventos`. |
| `/admin/reportes` | `ReportesAdmin` | No alineado: service espera endpoints de reportes distintos a los reales. |

### POS/Vendedor

Padre `/pos`: protegido por `ROLE_VENDEDOR`, `ROLE_ADMIN`, `ROLE_ADMIN_TIENDA`.

| Ruta | Componente | Estado |
|---|---|---|
| `/pos` | `NuevaVentaPos` | Parcialmente funcional. Carga productos/tiendas/terminales, intenta inventario y crea venta fisica contra `/api/ventas`. Inventario no esta alineado. |

### Repartidor

No existen rutas ni layout para `ROLE_REPARTIDOR`.

Faltan:
- `/repartidor` o similar.
- Perfil.
- Disponible/no disponible.
- Solicitudes disponibles.
- Aceptar entrega.
- Entrega activa/mis entregas.
- Cambio de estados.
- Actualizar ubicacion.

## 5. Mapa de servicios Angular

| Servicio | Archivo | Endpoints actuales | Diagnostico |
|---|---|---|---|
| `AuthService` | `src/app/core/auth/auth.service.ts` | `POST /api/auth/login` | Parcial. Falta metodo `me()` contra `/api/auth/me`; logout local OK. |
| `ProductoService` | `src/app/core/services/producto.service.ts` | `/api/productos` | Parcial. Para publico debe usar `/api/productos/publicos`; admin puede usar `/api/productos`. |
| `CategoriaService` | `src/app/core/services/categoria.service.ts` | `/api/categorias` | Usable. Tiene fallback demo en publico. |
| `CarritoService` | `src/app/core/services/carrito.service.ts` | Sin HTTP | Usable. Persistencia local OK. |
| `VentaService` | `src/app/core/services/venta.service.ts` | `/api/ventas`, query `clienteId` | Parcial. Falta venta rapida publica `/api/ventas/online/rapida` y consulta por codigo. |
| `PosService` | `src/app/core/services/pos.service.ts` | `POST /api/ventas` | Usable si payload coincide con backend. |
| `PagoService` | `src/app/core/services/pago.service.ts` | `/api/pagos`, `/ventas/{ventaId}`, `/{pagoId}/comprobante`, aprobar/rechazar | Parcial. Falta pago rapido publico `/api/pagos/online/rapida/{codigoSeguimiento}` y comprobante rapido. |
| `ComprobanteService` | `src/app/core/services/comprobante.service.ts` | `/api/comprobantes`, `/venta/{ventaId}` | Parcial. Corregir `/venta/{id}` a `/ventas/{id}`. Confirmar filtros por cliente. |
| `TiendaService` | `src/app/core/services/tienda.service.ts` | `/api/tiendas`, terminales anidadas | Mayormente usable. Eliminar/evitar `DELETE /api/tiendas/{id}` si backend no lo expone. |
| `TerminalService` | `src/app/core/services/terminal.service.ts` | `/api/terminales`, `/api/tiendas/{id}/terminales` | Parcial. Backend confirma terminales anidadas, no CRUD global `/api/terminales`. |
| `InventarioService` | `src/app/core/services/inventario.service.ts` | `/api/inventario`, `/tiendas/{id}`, `/productos/{id}`, `/ajustes` | No alineado. Backend usa `/api/inventario/tiendas/{tiendaId}/productos`, stock con `/stock`, ingresos/reservas/movimientos. |
| `ReporteService` | `src/app/core/services/reporte.service.ts` | `/api/reportes/resumen`, `/ventas`, `/ventas-por-dia`, etc. | No alineado. Backend expone `/api/reportes/ventas/resumen`, `/ventas/por-tienda`, `/ventas/por-canal`, `/pagos/resumen`, `/comprobantes/resumen`, `/api/reportes/inventario/...`. |
| `AuditoriaService` | `src/app/core/services/auditoria.service.ts` | `/api/auditoria` | No alineado. Backend expone `/api/auditoria/eventos`. |
| `ApiService<T>` | `src/app/core/services/api.service.ts` | Generico | Poco usado. Puede mantenerse o eliminarse si no se usa. |

## 6. Guards, interceptor y JWT

### Guards

- `authGuard`: valida solo presencia de token en `localStorage`. No valida expiracion ni llama `/api/auth/me`.
- `roleGuard`: compara roles de `route.data.roles` contra roles extraidos por `AuthService`.

### Interceptor

`jwt.interceptor.ts`:
- Agrega `Authorization: Bearer <token>` cuando la URL comienza por `environment.apiUrl` o `/api/`.
- Convierte rutas relativas `/api/...` en absolutas `http://localhost:7091/api/...`.

Estado: util y reutilizable. Como mejora funcional minima, formatearlo/expandirlo para legibilidad y manejo 401 opcional, pero no es obligatorio para empezar.

### JWT y roles

`AuthService`:
- Guarda `libwill_token` y `libwill_user` en `localStorage`.
- Decodifica JWT con `atob`.
- Acepta `token`, `accessToken` o `jwt`.
- Extrae `roles`, `authorities`, `role`, `rol`.
- Extrae `clienteId`, `tiendaIds`.

Backend documentado:
- Roles reales en JWT: `ROLE_ADMIN`, `ROLE_ADMIN_TIENDA`, `ROLE_VENDEDOR`, `ROLE_CLIENTE`, `ROLE_REPARTIDOR`.
- `ROLE_INTERNAL` es interno y no debe usarse desde frontend.

Problema funcional:
- Falta `GET /api/auth/me` despues del login o al iniciar app para confirmar sesion y obtener usuario real.
- No hay manejo de expiracion del JWT.
- No hay ruta para `ROLE_REPARTIDOR`.

## 7. Login/logout y redireccion por rol

Login actual:
- Formulario reactivo con `username` y `password`.
- Llama `AuthService.login()`.
- Redirecciona:
  - `ROLE_ADMIN` o `ROLE_ADMIN_TIENDA` -> `/admin`.
  - `ROLE_VENDEDOR` -> `/pos`.
  - `ROLE_CLIENTE` -> returnUrl seguro `/cliente/...` o `/cliente/compras`.
  - Otro -> `/catalogo`.

Logout actual:
- Limpia `localStorage`.
- Layout admin/POS redirige a `/login`.
- Layout cliente redirige a `/`.

Falta:
- Redireccion para `ROLE_REPARTIDOR` -> futura ruta `/repartidor`.
- Llamar `/api/auth/me` para hidratar usuario/roles reales.

## 8. Modelos/interfaces existentes

Existen modelos para:
- Auth: `auth.models.ts`.
- Producto/categoria/carrito.
- Venta/pago/comprobante.
- Tienda/terminal/inventario.
- POS.
- Reportes/auditoria.

Estado: utiles, defensivos y reutilizables. Riesgo: los mapeos aceptan demasiados nombres alternativos y pueden ocultar desalineaciones reales. Para implementacion funcional minima conviene conservarlos, pero centralizar contratos confirmados por endpoint.

Faltan modelos para:
- Delivery/repartidor.
- Operaciones de ventas: estado, compensaciones, outbox.
- Venta online rapida por codigo seguimiento.
- Pago rapido publico por codigo seguimiento.
- Respuesta de `/api/auth/me` si difiere del usuario login/JWT.

## 9. Formularios existentes

Formularios/pantallas con entrada:
- Login: `username`, `password`.
- Carrito: cantidades.
- Checkout: confirmacion de venta online desde carrito.
- Voucher: archivo, metodo/monto/referencia/observacion.
- POS: busqueda, cantidades, tipo comprobante, metodo pago, datos factura.
- Admin productos/categorias/tiendas/terminales: formularios CRUD.
- Admin pagos: aprobar/rechazar con motivo.
- Admin reportes/auditoria: filtros.

Estado: suficiente para funcional minimo en varias areas. Deben revisarse payloads reales antes de runtime contra backend.

## 10. Errores actuales detectados

Errores de compilacion:
- Ninguno. `npm.cmd run build` finalizo OK.

Errores/bugs funcionales probables:
1. Publico usa `/api/productos` protegido en vez de `/api/productos/publicos`.
2. Detalle publico usa `/api/productos/{id}` protegido en vez de `/api/productos/publicos/{id}`.
3. Falta `AuthService.me()` contra `/api/auth/me`.
4. Falta flujo para `ROLE_REPARTIDOR`.
5. `AuditoriaService` usa ruta incorrecta: debe ser `/api/auditoria/eventos`.
6. `ReporteService` usa rutas no confirmadas por backend real.
7. `InventarioService` usa rutas no confirmadas por backend real.
8. `ComprobanteService.obtenerPorVenta()` usa `/api/comprobantes/venta/{id}` y backend documenta `/api/comprobantes/ventas/{ventaId}`.
9. `TerminalService` conserva CRUD global `/api/terminales` no confirmado.
10. Faltan pantallas admin para operaciones de venta: estado, compensaciones, outbox y procesar pendientes.
11. Faltan servicios de delivery/repartidor.
12. Hay textos/fallbacks demo que pueden confundir al validar contra backend real.
13. Reportes usan `Chart.js` y fallbacks; funcionalmente no bloquea, pero puede ocultar que los endpoints reales no estan conectados.

## 11. Partes incompletas

- Auth: falta `/api/auth/me`, validacion de sesion y redireccion repartidor.
- Publico: falta usar endpoints publicos reales y venta/pago rapido publico si aplica.
- Cliente: falta seguimiento delivery; validar filtros `clienteId` para mis ventas/comprobantes.
- Vendedor: falta vista de stock alineada, ventas, pagos asignados, comprobante si aplica; hoy solo hay POS.
- Admin/Admin tienda: faltan endpoints operativos de ventas, delivery admin y alineacion reportes/auditoria/inventario.
- Repartidor: falta todo el modulo.
- Delivery: no hay servicio Angular.
- Operaciones/outbox: no hay servicio ni pantalla.
- Error handling 401/403 global: basico, no centralizado.

## 12. Partes que ya sirven

Reutilizable directamente:
- Estructura Angular standalone.
- `app.routes.ts` como base de navegacion.
- `environment.ts` apuntando al Gateway correcto.
- `jwt.interceptor.ts`.
- `AuthService` como base de login/token/roles.
- `authGuard` y `roleGuard`.
- `CarritoService`.
- Layouts existentes si se simplifica CSS/HTML.
- Pantallas de login, catalogo, carrito, checkout, voucher, mis compras, admin listados y POS como base funcional.
- Modelos actuales como punto de partida.
- Servicios con adaptadores, corrigiendo rutas puntuales.

## 13. Partes que deben eliminarse o reemplazarse

Eliminar/reemplazar o dejar fuera de prioridad:
- Fallbacks demo en landing/catalogo/POS cuando se este validando runtime real. Pueden quedarse solo como mensajes de error claros, no como datos falsos.
- Rutas de service no existentes: `/api/inventario`, `/api/inventario/tiendas/{id}`, `/api/inventario/productos/{id}`, `/api/inventario/ajustes`, `/api/auditoria`, `/api/reportes/resumen`, `/api/reportes/ventas`, `/api/terminales` CRUD global si no existe.
- Estilos/animaciones avanzadas como prioridad de fase. No hace falta borrarlas de inmediato, pero no deben guiar el trabajo.
- `PlaceholderPage` si no se usa en rutas reales.
- Swiper/GSAP si mas adelante se busca reducir dependencias y no aportan funcionalidad.

No eliminar por ahora:
- PrimeNG/PrimeIcons si ya hay templates dependientes.
- Chart.js si se mantienen reportes, aunque su prioridad es baja.

## 14. Que falta para conectar con backend real

### Auth
- Agregar `GET /api/auth/me`.
- Usar `me()` despues de login y al entrar a zonas protegidas si es necesario.
- Normalizar redireccion por rol incluyendo `ROLE_REPARTIDOR`.

### Catalogo publico
- Separar metodos:
  - `listarPublicos()` -> `GET /api/productos/publicos`.
  - `obtenerPublicoPorId(id)` -> `GET /api/productos/publicos/{id}`.
  - mantener admin -> `/api/productos`.

### Venta online rapida/publica
- Agregar en `VentaService`:
  - `POST /api/ventas/online/rapida`.
  - `GET /api/ventas/online/rapida/{codigoSeguimiento}`.

### Pagos publicos/cliente
- Agregar en `PagoService`:
  - `POST /api/pagos/online/rapida/{codigoSeguimiento}`.
  - `POST /api/pagos/online/rapida/{codigoSeguimiento}/{pagoId}/comprobante`.
- Mantener endpoints autenticados actuales para cliente si backend los soporta.

### Inventario
- Cambiar rutas a:
  - `GET /api/inventario/tiendas/{tiendaId}/productos`.
  - `GET /api/inventario/tiendas/{tiendaId}/productos/{productoId}/stock`.
  - `POST /api/inventario/tiendas/{tiendaId}/productos/{productoId}/ingresos` si se necesita ajuste/ingreso.
  - `GET /api/inventario/movimientos`.

### Comprobantes
- Corregir:
  - `GET /api/comprobantes/ventas/{ventaId}`.
  - `POST /api/comprobantes/ventas/{ventaId}` si se genera manualmente.
  - `GET /api/comprobantes/{id}/representacion` si se descarga/visualiza.

### Auditoria
- Cambiar a:
  - `GET /api/auditoria/eventos`.
  - `GET /api/auditoria/eventos/{id}`.

### Reportes
- Cambiar a endpoints reales:
  - `GET /api/reportes/ventas/resumen`.
  - `GET /api/reportes/ventas/por-tienda`.
  - `GET /api/reportes/ventas/por-canal`.
  - `GET /api/reportes/pagos/resumen`.
  - `GET /api/reportes/comprobantes/resumen`.
  - `GET /api/reportes/inventario/stock-bajo`.
  - `GET /api/reportes/inventario/movimientos/resumen`.

### Admin operaciones ventas
- Crear servicio/pantalla para:
  - `GET /api/ventas/operaciones/estado`.
  - `POST /api/ventas/compensaciones-pendientes/reintentar-elegibles`.
  - `GET /api/ventas/outbox`.
  - `POST /api/ventas/outbox/procesar-pendientes`.

### Delivery/repartidor
- Crear `DeliveryService` y modulo/pantallas simples para:
  - `GET /api/delivery/repartidor/perfil`.
  - `POST /api/delivery/repartidor/disponible`.
  - `POST /api/delivery/repartidor/no-disponible`.
  - `GET /api/delivery/repartidor/solicitudes-disponibles`.
  - `POST /api/delivery/solicitudes/{id}/aceptar`.
  - `GET /api/delivery/repartidor/entrega-activa`.
  - `GET /api/delivery/repartidor/mis-entregas`.
  - `PATCH /api/delivery/solicitudes/{id}/en-tienda`.
  - `PATCH /api/delivery/solicitudes/{id}/recogido`.
  - `PATCH /api/delivery/solicitudes/{id}/en-camino`.
  - `PATCH /api/delivery/solicitudes/{id}/entregado`.
  - `PATCH /api/delivery/solicitudes/{id}/fallido`.
  - `POST /api/delivery/repartidor/ubicacion`.
  - `GET /api/delivery/ventas/{ventaId}/seguimiento`.

## 15. Comparacion frontend actual vs backend real

| Flujo requerido | Estado frontend | Backend real | Accion |
|---|---|---|---|
| Login | Existe | `POST /api/auth/login` | Mantener; validar payload/respuesta. |
| Guardar token | Existe | JWT con roles `ROLE_*` | Mantener. |
| Obtener usuario actual | Falta | `GET /api/auth/me` | Implementar. |
| Logout | Existe local | No requiere backend | Mantener. |
| Redirigir ADMIN | Existe | `ROLE_ADMIN` | Mantener. |
| Redirigir ADMIN_TIENDA | Existe | `ROLE_ADMIN_TIENDA` | Mantener. |
| Redirigir VENDEDOR | Existe | `ROLE_VENDEDOR` | Mantener. |
| Redirigir CLIENTE | Existe | `ROLE_CLIENTE` | Mantener. |
| Redirigir REPARTIDOR | Falta | `ROLE_REPARTIDOR` | Implementar. |
| Productos publicos | Parcial | `/api/productos/publicos` | Corregir service/pantallas publicas. |
| Detalle producto publico | Parcial | `/api/productos/publicos/{id}` | Corregir. |
| Venta online rapida publica | Falta | `/api/ventas/online/rapida` | Implementar si aplica al flujo publico. |
| Pago rapido publico | Falta | `/api/pagos/online/rapida/{codigoSeguimiento}` | Implementar si aplica. |
| Cliente crea venta online | Parcial | `POST /api/ventas` y/o rapida | Validar contrato y payload. |
| Cliente sube voucher | Parcial | `/api/pagos/.../comprobante` | Validar nombres de campos multipart. |
| Cliente mis ventas | Parcial | `/api/ventas` + filtros no documentados explicitamente | Confirmar filtro real o filtrar por respuesta. |
| Cliente seguimiento delivery | Falta | `/api/delivery/ventas/{ventaId}/seguimiento` | Implementar. |
| Vendedor stock | Parcial/no alineado | `/api/inventario/tiendas/{id}/productos` | Corregir. |
| Vendedor venta fisica | Existe parcial | `POST /api/ventas` | Validar payload runtime. |
| Vendedor pagos asignados | Falta/parcial admin pagos | `/api/pagos` | Crear vista simple o reutilizar pagos filtrados. |
| Admin tiendas | Existe | `/api/tiendas` | Validar CRUD permitido. |
| Admin productos | Existe | `/api/productos` | Validar payload. |
| Admin inventario | Parcial/no alineado | endpoints inventario reales | Corregir. |
| Admin ventas | Existe | `/api/ventas` | Mantener y validar. |
| Admin pagos | Existe | `/api/pagos`, aprobar/rechazar | Mantener y validar. |
| Admin comprobantes | Existe | `/api/comprobantes` | Corregir detalle por venta. |
| Admin delivery | Falta | `/api/delivery/admin/...` y `/api/delivery/...` | Implementar vista minima. |
| Admin auditoria | Existe no alineado | `/api/auditoria/eventos` | Corregir. |
| Admin operaciones | Falta | ventas operaciones/outbox/compensaciones | Implementar. |
| Repartidor | Falta | endpoints delivery repartidor | Implementar. |

## 16. Plan de implementacion por fases

### Fase 0 - Congelar diseno y limpiar criterio funcional

Objetivo: no invertir en estetica.

Acciones:
- Mantener estilos existentes solo si no bloquean.
- No crear componentes visuales complejos.
- Usar tablas, formularios y botones HTML basicos en pantallas nuevas.

### Fase 1 - Auth real y roles

Archivos:
- `src/app/core/auth/auth.service.ts`
- `src/app/features/public/login/login.ts`
- `src/app/app.routes.ts`
- layouts si se agrega repartidor

Acciones:
- Agregar `me()`.
- Hidratar usuario real.
- Redirigir `ROLE_REPARTIDOR`.
- Asegurar que `ROLE_INTERNAL` nunca aparezca en rutas frontend.

### Fase 2 - Alinear servicios HTTP existentes

Archivos principales:
- `src/app/core/services/producto.service.ts`
- `src/app/core/services/inventario.service.ts`
- `src/app/core/services/comprobante.service.ts`
- `src/app/core/services/auditoria.service.ts`
- `src/app/core/services/reporte.service.ts`
- `src/app/core/services/terminal.service.ts`
- `src/app/core/services/venta.service.ts`
- `src/app/core/services/pago.service.ts`

Acciones:
- Corregir rutas contra ENDPOINTS_BACKEND_COMPLETOS.
- Eliminar o aislar metodos que apunten a endpoints inexistentes.
- Agregar metodos faltantes publicos/operaciones/delivery.

### Fase 3 - Publico y cliente funcional minimo

Archivos:
- `src/app/features/public/catalogo/*`
- `src/app/features/public/producto-detalle/*`
- `src/app/features/public/carrito/*`
- `src/app/features/cliente/checkout/*`
- `src/app/features/cliente/voucher/*`
- `src/app/features/cliente/mis-compras/*`
- nueva pantalla seguimiento delivery si aplica

Acciones:
- Catalogo publico con `/api/productos/publicos`.
- Detalle publico real.
- Crear venta online autenticada o rapida segun flujo validado.
- Registrar pago/voucher.
- Ver mis ventas.
- Ver seguimiento delivery.

### Fase 4 - Vendedor/POS funcional minimo

Archivos:
- `src/app/features/pos/nueva-venta/*`
- `src/app/layouts/pos-layout/*`
- `src/app/core/services/inventario.service.ts`
- `src/app/core/services/pago.service.ts`
- `src/app/core/services/venta.service.ts`

Acciones:
- Ver stock real por tienda.
- Crear venta fisica.
- Ver ventas/pagos basicos del vendedor si backend permite filtro.
- Generar/ver comprobante si aplica.

### Fase 5 - Admin/Admin tienda funcional minimo

Archivos:
- `src/app/features/admin/*`
- `src/app/app.routes.ts`
- servicios existentes y nuevo servicio operaciones

Acciones:
- Alinear inventario/reportes/auditoria.
- Agregar pantalla simple de operaciones venta/outbox.
- Agregar pantalla o seccion delivery admin.
- Mantener CRUD solo donde endpoint real existe.

### Fase 6 - Repartidor funcional minimo

Archivos nuevos sugeridos:
- `src/app/layouts/repartidor-layout/repartidor-layout.ts/html/scss`
- `src/app/features/repartidor/perfil/perfil.ts/html/scss`
- `src/app/features/repartidor/solicitudes/solicitudes.ts/html/scss`
- `src/app/features/repartidor/entrega-activa/entrega-activa.ts/html/scss`
- `src/app/core/services/delivery.service.ts`
- `src/app/core/models/delivery.model.ts`

Acciones:
- Perfil.
- Disponible/no disponible.
- Solicitudes disponibles.
- Aceptar entrega.
- Cambiar estados.
- Actualizar ubicacion.

### Fase 7 - Validacion runtime DEV

Acciones:
- Levantar frontend contra Gateway `http://localhost:7091`.
- Probar login por rol: ADMIN, ADMIN_TIENDA, VENDEDOR, CLIENTE, REPARTIDOR.
- Probar flujos minimos A-G.
- Registrar endpoints con errores 4xx/5xx y ajustar solo frontend si el backend ya es correcto.

## 17. Lista exacta de archivos que se deben modificar

### Modificar seguro en primera implementacion

- `src/app/core/auth/auth.service.ts`
- `src/app/features/public/login/login.ts`
- `src/app/app.routes.ts`
- `src/app/core/services/producto.service.ts`
- `src/app/core/services/venta.service.ts`
- `src/app/core/services/pago.service.ts`
- `src/app/core/services/inventario.service.ts`
- `src/app/core/services/comprobante.service.ts`
- `src/app/core/services/auditoria.service.ts`
- `src/app/core/services/reporte.service.ts`
- `src/app/core/services/terminal.service.ts`
- `src/app/features/public/catalogo/catalogo.ts`
- `src/app/features/public/producto-detalle/producto-detalle.ts`
- `src/app/features/cliente/checkout/checkout.ts`
- `src/app/features/cliente/voucher/voucher.ts`
- `src/app/features/cliente/mis-compras/mis-compras.ts`
- `src/app/features/cliente/comprobantes/comprobantes.ts`
- `src/app/features/pos/nueva-venta/nueva-venta.ts`
- `src/app/features/admin/inventario/inventario.ts`
- `src/app/features/admin/auditoria/auditoria.ts`
- `src/app/features/admin/reportes/reportes.ts`
- `src/app/features/admin/comprobantes/comprobantes.ts`

### Crear nuevos archivos probables

- `src/app/core/services/delivery.service.ts`
- `src/app/core/services/operaciones-venta.service.ts`
- `src/app/core/models/delivery.model.ts`
- `src/app/core/models/operaciones-venta.model.ts`
- `src/app/layouts/repartidor-layout/repartidor-layout.ts`
- `src/app/layouts/repartidor-layout/repartidor-layout.html`
- `src/app/layouts/repartidor-layout/repartidor-layout.scss`
- `src/app/features/repartidor/perfil/perfil.ts`
- `src/app/features/repartidor/perfil/perfil.html`
- `src/app/features/repartidor/perfil/perfil.scss`
- `src/app/features/repartidor/solicitudes/solicitudes.ts`
- `src/app/features/repartidor/solicitudes/solicitudes.html`
- `src/app/features/repartidor/solicitudes/solicitudes.scss`
- `src/app/features/repartidor/entrega-activa/entrega-activa.ts`
- `src/app/features/repartidor/entrega-activa/entrega-activa.html`
- `src/app/features/repartidor/entrega-activa/entrega-activa.scss`
- `src/app/features/admin/operaciones-ventas/operaciones-ventas.ts`
- `src/app/features/admin/operaciones-ventas/operaciones-ventas.html`
- `src/app/features/admin/operaciones-ventas/operaciones-ventas.scss`
- `src/app/features/admin/delivery/delivery.ts`
- `src/app/features/admin/delivery/delivery.html`
- `src/app/features/admin/delivery/delivery.scss`

### Modificar solo si estorban la funcionalidad

- `src/styles.scss`
- `src/app/layouts/public-layout/*`
- `src/app/layouts/client-layout/*`
- `src/app/layouts/admin-layout/*`
- `src/app/layouts/pos-layout/*`

## 18. Riesgos

1. Los servicios actuales son defensivos y pueden mostrar pantallas vacias sin evidenciar que el endpoint esta mal.
2. Algunos filtros usados por frontend (`clienteId`, `estadoPago`) no estan documentados explicitamente en endpoints; deben validarse runtime.
3. `AuthGuard` acepta cualquier token presente aunque este vencido.
4. Los datos demo/fallback pueden confundir pruebas funcionales.
5. El modulo repartidor requiere nueva navegacion y nuevo servicio; es el mayor hueco funcional.
6. Operaciones de venta/outbox pueden ser endpoints sensibles; deben limitarse a ADMIN/ADMIN_TIENDA.
7. No se debe tocar backend salvo bloqueo real confirmado durante pruebas.
8. Si el backend usa CORS restrictivo, los errores apareceran en runtime aunque Angular compile.
9. `environment.production.ts` apunta a localhost; OK para DEV, no para despliegue real.

## 19. Recomendacion final

El frontend esta listo para iniciar implementacion funcional minima, pero no esta listo para validacion end-to-end completa todavia.

Recomendacion de orden:
1. Corregir Auth: agregar `/api/auth/me` y redireccion `ROLE_REPARTIDOR`.
2. Corregir servicios HTTP contra endpoints reales: productos publicos, inventario, auditoria, reportes, comprobantes.
3. Probar flujos basicos publico/cliente/POS/admin existentes.
4. Agregar faltantes criticos: operaciones ventas/outbox y modulo repartidor.
5. Recién despues limpiar CSS/demo/fallbacks si afectan la prueba.

Conclusion: SI esta listo para empezar la implementacion funcional minima. No conviene redisenar ni rehacer arquitectura. La mejor ruta es conservar la base Angular actual y ajustar contratos/pantallas faltantes por fases.
