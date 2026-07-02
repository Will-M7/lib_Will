# Guía para cambios manuales del frontend LibWill

## Regla práctica

Cada pantalla usa normalmente:

```text
pantalla.html  -> estructura y contenido visible
pantalla.scss  -> colores, tamaños, espaciado y responsive
pantalla.ts    -> estado, formularios, llamadas y acciones
```

Si solo quieres cambiar apariencia, trabaja primero en HTML/SCSS y conserva bindings Angular (`{{ }}`, `[prop]`, `(evento)`, `@if`, `@for`, `formControlName` y `routerLink`).

## 1. Diseño general

Archivos:

- `src/styles.scss`: variables `--ink`, `--muted`, `--purple`, `--violet`, `--cream`, `--line`, `--card`; tipografía, reset y responsive global.
- `src/app/layouts/public-layout/*`: navbar/footer público.
- `src/app/layouts/client-layout/*`: cabecera y navegación cliente.
- `src/app/layouts/admin-layout/*`: sidebar/topbar admin.
- `src/app/layouts/pos-layout/*`: barra superior POS.

Puedes cambiar sin tocar lógica:

- colores CSS y gradientes;
- `font-family`, tamaños, pesos y line-height;
- padding, gap, border-radius y sombras;
- grids, flex, orden visual y breakpoints;
- iconos PrimeIcons existentes;
- textos descriptivos que no sean valores de enum o controles.

Evita renombrar clases sin actualizar SCSS, quitar `<router-outlet>`, cambiar `routerLink`, borrar botones con `(click)` o controles ligados a formularios.

## 2. Landing

- `features/public/landing/landing.html`: secciones y textos.
- `features/public/landing/landing.scss`: hero, cards, beneficios, tiendas y CTA.
- `features/public/landing/landing.ts`: carga productos/categorías, fallback, carrito y GSAP.
- `shared/components/product-card/*`: aspecto de productos compartidos.

Seguro: reordenar secciones completas conservando bindings, cambiar fondos, copy, tamaños y decoraciones. Con cuidado: selectores GSAP y `@for` de categorías/productos. No elimines las referencias usadas por la animación sin revisar `landing.ts`.

## 3. Catálogo y detalle

- `features/public/catalogo/*`
- `features/public/producto-detalle/*`
- `shared/components/product-card/*`

Seguro: grid, card, filtros visuales, empty/loading/error. Con cuidado: inputs de búsqueda, selección de categoría, `(agregar)` y links `/productos/:id`. No cambies `ProductoService` si el objetivo es solo diseño.

## 4. Carrito

- `features/public/carrito/*`
- estado: `core/services/carrito.service.ts`.

Seguro: diseño de ítems/resumen, disposición móvil, textos. Con cuidado: botones que llaman `cambiarCantidad`, `quitar`, `vaciar`; ruta calculada para checkout/login. No cambies la clave `libwill_carrito` salvo que aceptes perder carritos guardados.

## 5. Login

- `features/public/login/login.html/.scss` para diseño.
- `login.ts` para validación/redirección.
- `core/auth/auth.service.ts` para contrato JWT.

No cambies `formControlName="username"` o `password`, `submit`, redirecciones ni persistencia si solo quieres estética. Evita mostrar tokens o errores crudos sensibles.

## 6. Cliente, checkout y voucher

- Checkout: `features/cliente/checkout/*`.
- Voucher: `features/cliente/voucher/*`.
- Compras: `features/cliente/mis-compras/*`.
- Comprobantes: `features/cliente/comprobantes/*`.

Seguro: tarjetas, resumen, badges, drag area, espaciado y responsive. Con cuidado: selector de archivo, tipos MIME, `ventaId`, estados de pago, total y navegación. No cambies `VentaService.construirPayloadOnline` ni el flujo de dos pasos de `PagoService` por un ajuste visual.

## 7. Dashboard y administración

- Dashboard: `features/admin/dashboard/*`.
- Productos: `features/admin/productos/*`.
- Categorías: `features/admin/categorias/*`.
- Tiendas/terminales/inventario: sus carpetas homónimas.
- Pagos/ventas/comprobantes/reportes/auditoría: carpetas homónimas.

Seguro: convertir tabla visible a cards conservando `@for`, cambiar modal visual, filtros en filas/columnas, badges y estados. Con cuidado: formularios reactivos, métodos `guardar`, `confirmarEliminar`, aprobar/rechazar, filtros que alimentan signals y Chart.js.

### Formularios productos/categorías

No renombres controles sin revisar `productos.ts`/`categorias.ts`. Los payloads se construyen en métodos específicos y los services hacen mapeo al backend. Campos comerciales como `precioMinorista`, `precioCosto`, SUNAT, categoría, activo y visibleWeb tienen significado contractual.

## 8. POS

- `features/pos/nueva-venta/nueva-venta.html/.scss`: interfaz de caja.
- `nueva-venta.ts`: selección, carrito, stock, validación y confirmación.
- `layouts/pos-layout/*`: cabecera.
- `core/services/pos.service.ts`: payload de venta física.
- `core/models/pos.model.ts`: tipos.

Seguro: distribución de columnas, tamaño del total, botones, ticket e impresión CSS. Con cuidado: selectores de tienda/terminal, cantidades, tipos `TICKET|BOLETA|FACTURA`, métodos `EFECTIVO|YAPE|TARJETA|TRANSFERENCIA|OTRO`, `items` y `window.print()`.

No reemplaces `items` por `lineas`: el contrato backend confirmado usa `items`.

## 9. Responsive

Revisar primero el SCSS de la pantalla; después el layout; finalmente `src/styles.scss`.

Puntos recomendados: 360, 390, 768, 1024 y 1440 px. Mantener:

- `max-width: 100%`, `min-width: 0` y `overflow-x: hidden` global;
- inputs de al menos 16 px en móvil para evitar zoom automático;
- botones táctiles de aproximadamente 44 px;
- cards apiladas en móvil y tablas alternativas cuando corresponda;
- nombres de archivo y textos largos con `overflow-wrap`.

No soluciones overflow ocultando contenido importante; primero identifica el elemento ancho.

## 10. Colores, fuentes, cards y botones

### Colores

Cambia variables en `:root` dentro de `styles.scss`. Después busca colores literales en SCSS de layouts/features porque no todo utiliza variables.

### Fuente

La pila global está en `:root`. Si agregas una fuente web, asegúrate de cargarla de forma legítima y de definir fallbacks. No es necesario tocar Angular/servicios.

### Cards y botones

Cada feature tiene estilos propios. Para coherencia, define tokens globales nuevos (`--radius-card`, `--shadow-card`, etc.) y migra gradualmente; no hagas una sustitución masiva ciega.

## 11. Archivos que no debes alterar por diseño

- `src/environments/*`
- `core/interceptors/jwt.interceptor.ts`
- `core/guards/*`
- `core/auth/auth.service.ts`
- `core/services/*`
- `core/models/*` de payload
- `app.routes.ts` y `app.config.ts`
- `package.json`, `angular.json`, `tsconfig*`

Solo deben cambiar si buscas modificar integración, seguridad, build o navegación.

## 12. Cambios que pueden romper backend

- alterar URL base o endpoints;
- quitar Bearer/interceptor;
- cambiar campos `items`, `productoId`, `cantidad`, `tiendaId`, `terminalId`, `clienteId`, `metodoPago` o `tipoComprobante`;
- mandar voucher en un único paso cuando backend exige crear pago y después archivo;
- usar POST en aprobar/rechazar cuando backend usa PATCH;
- cambiar valores enum o capitalización;
- reemplazar rutas anidadas de terminal por `/api/terminales` sin soporte backend;
- asumir endpoints de inventario/reportes/auditoría que no coinciden con controladores reales.

## 13. Método seguro de trabajo

1. Haz una copia o rama antes de editar.
2. Cambia una pantalla a la vez.
3. Empieza por `.scss`; toca `.html` solo cuando la estructura lo requiera.
4. Conserva bindings y acciones Angular.
5. Prueba móvil y escritorio.
6. Ejecuta `npm run build` después de cada bloque lógico.
7. Revisa consola/red: 401/403 es autenticación/rol; 404 suele ser contrato/ruta; 400 suele ser payload.
8. Si cambia un endpoint, centraliza la corrección en `core/services`, no en componentes.
9. Si cambia un DTO, ajusta un único mapper defensivo.
10. Nunca incluyas token, password o datos personales en logs o capturas.

## 14. Contratos que ya merecen revisión antes de futuras mejoras

- auditoría frontend `/api/auditoria` vs backend `/api/auditoria/eventos`;
- reportes frontend genéricos vs rutas backend agrupadas;
- inventario frontend de listado vs endpoints backend de stock/movimientos;
- comprobante por venta singular vs plural;
- CRUD global de terminales frontend vs terminales backend anidadas.

Estos ajustes son de lógica/integración, no de diseño. Si solo quieres personalizar la apariencia, déjalos intactos.
