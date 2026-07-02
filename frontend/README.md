# Frontend LibWill

Aplicacion Angular para LibWill. Consume el gateway del backend en `http://localhost:7091`.

## Stack

- Angular 21.
- TypeScript.
- PrimeNG y PrimeIcons.
- Tailwind/PostCSS.
- Chart.js.
- RxJS.

## Instalacion

```powershell
npm install
```

## Ejecucion

```powershell
npm start
```

Por defecto Angular sirve en `http://localhost:4200`.

## Build

```powershell
npm run build
```

## Conexion Con Backend

Archivo DEV:

```text
src/environments/environment.ts
```

Valor actual:

```ts
export const environment = { production: false, apiUrl: 'http://localhost:7091' };
```

## Vistas Principales

- Publico: landing, catalogo, detalle de producto, carrito y login.
- Cliente: checkout, voucher, mis compras, comprobantes y seguimiento delivery.
- Admin: dashboard, productos, categorias, tiendas, terminales, inventario, ventas, pagos, comprobantes, auditoria, reportes, operaciones de venta y delivery.
- POS: nueva venta fisica.
- Repartidor: perfil, solicitudes, entrega activa y mis entregas.

## Roles Soportados

- `ROLE_ADMIN`
- `ROLE_ADMIN_TIENDA`
- `ROLE_VENDEDOR`
- `ROLE_CLIENTE`
- `ROLE_REPARTIDOR`

Las rutas estan protegidas por `authGuard` y `roleGuard`.

## Estructura

```text
src/app/
  core/
    auth/
    guards/
    interceptors/
    models/
    services/
  features/
    admin/
    cliente/
    pos/
    public/
    repartidor/
  layouts/
  shared/
```
