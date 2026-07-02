import { Routes } from '@angular/router';
import { PublicLayout } from './layouts/public-layout/public-layout';
import { ClientLayout } from './layouts/client-layout/client-layout';
import { AdminLayout } from './layouts/admin-layout/admin-layout';
import { Landing } from './features/public/landing/landing';
import { Login } from './features/public/login/login';
import { Catalogo } from './features/public/catalogo/catalogo';
import { ProductoDetalle } from './features/public/producto-detalle/producto-detalle';
import { Carrito } from './features/public/carrito/carrito';
import { authGuard } from './core/guards/auth.guard';
import { roleGuard } from './core/guards/role.guard';

export const routes: Routes = [
  { path: 'login', component: Login, title: 'Ingresar | LibWill' },
  {
    path: '',
    component: PublicLayout,
    children: [
      { path: '', component: Landing, title: 'LibWill | Ideas que inspiran' },
      { path: 'catalogo', component: Catalogo, title: 'Catálogo | LibWill' },
      { path: 'productos/:id', component: ProductoDetalle, title: 'Producto | LibWill' },
      { path: 'carrito', component: Carrito, title: 'Carrito | LibWill' },
    ],
  },
  {
    path: 'cliente',
    component: ClientLayout,
    canActivate: [authGuard, roleGuard],
    data: { roles: ['ROLE_CLIENTE', 'ROLE_ADMIN', 'ROLE_ADMIN_TIENDA'] },
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'compras' },
      {
        path: 'checkout',
        loadComponent: () => import('./features/cliente/checkout/checkout').then((m) => m.Checkout),
        title: 'Checkout | LibWill',
      },
      {
        path: 'voucher/:ventaId',
        loadComponent: () => import('./features/cliente/voucher/voucher').then((m) => m.Voucher),
        title: 'Voucher de pago | LibWill',
      },
      {
        path: 'compras',
        loadComponent: () =>
          import('./features/cliente/mis-compras/mis-compras').then((m) => m.MisCompras),
        title: 'Mis compras | LibWill',
      },
      {
        path: 'comprobantes',
        loadComponent: () =>
          import('./features/cliente/comprobantes/comprobantes').then((m) => m.ComprobantesCliente),
        title: 'Mis comprobantes | LibWill',
      },
      {
        path: 'seguimiento-delivery',
        loadComponent: () =>
          import('./features/cliente/seguimiento-delivery/seguimiento-delivery').then(
            (m) => m.SeguimientoDeliveryCliente,
          ),
        title: 'Seguimiento delivery | LibWill',
      },
    ],
  },
  {
    path: 'admin',
    component: AdminLayout,
    canActivate: [authGuard, roleGuard],
    data: { roles: ['ROLE_ADMIN', 'ROLE_ADMIN_TIENDA'] },
    children: [
      {
        path: '',
        loadComponent: () =>
          import('./features/admin/dashboard/dashboard').then((m) => m.DashboardAdmin),
        title: 'Dashboard admin | LibWill',
      },
      {
        path: 'productos',
        loadComponent: () =>
          import('./features/admin/productos/productos').then((m) => m.ProductosAdmin),
        title: 'Productos admin | LibWill',
      },
      {
        path: 'categorias',
        loadComponent: () =>
          import('./features/admin/categorias/categorias').then((m) => m.CategoriasAdmin),
        title: 'Categorías admin | LibWill',
      },
      {
        path: 'tiendas',
        loadComponent: () => import('./features/admin/tiendas/tiendas').then((m) => m.TiendasAdmin),
        title: 'Tiendas admin | LibWill',
      },
      {
        path: 'terminales',
        loadComponent: () =>
          import('./features/admin/terminales/terminales').then((m) => m.TerminalesAdmin),
        title: 'Terminales admin | LibWill',
      },
      {
        path: 'inventario',
        loadComponent: () =>
          import('./features/admin/inventario/inventario').then((m) => m.InventarioAdmin),
        title: 'Inventario admin | LibWill',
      },
      {
        path: 'ventas',
        loadComponent: () => import('./features/admin/ventas/ventas').then((m) => m.VentasAdmin),
        title: 'Ventas admin | LibWill',
      },
      {
        path: 'pagos',
        loadComponent: () => import('./features/admin/pagos/pagos').then((m) => m.PagosAdmin),
        title: 'Pagos admin | LibWill',
      },
      {
        path: 'comprobantes',
        loadComponent: () =>
          import('./features/admin/comprobantes/comprobantes').then((m) => m.ComprobantesAdmin),
        title: 'Comprobantes admin | LibWill',
      },
      {
        path: 'auditoria',
        loadComponent: () =>
          import('./features/admin/auditoria/auditoria').then((m) => m.AuditoriaAdmin),
        title: 'Auditoría admin | LibWill',
      },
      {
        path: 'reportes',
        loadComponent: () =>
          import('./features/admin/reportes/reportes').then((m) => m.ReportesAdmin),
        title: 'Reportes admin | LibWill',
      },
      {
        path: 'operaciones-ventas',
        loadComponent: () =>
          import('./features/admin/operaciones-ventas/operaciones-ventas').then(
            (m) => m.OperacionesVentasAdmin,
          ),
        title: 'Operaciones ventas | LibWill',
      },
      {
        path: 'delivery',
        loadComponent: () =>
          import('./features/admin/delivery/delivery').then((m) => m.DeliveryAdmin),
        title: 'Delivery admin | LibWill',
      },
    ],
  },
  {
    path: 'pos',
    loadComponent: () => import('./layouts/pos-layout/pos-layout').then((m) => m.PosLayout),
    canActivate: [authGuard, roleGuard],
    data: { roles: ['ROLE_VENDEDOR', 'ROLE_ADMIN', 'ROLE_ADMIN_TIENDA'] },
    children: [
      {
        path: '',
        loadComponent: () =>
          import('./features/pos/nueva-venta/nueva-venta').then((m) => m.NuevaVentaPos),
        title: 'Nueva venta POS | LibWill',
      },
    ],
  },
  {
    path: 'repartidor',
    loadComponent: () =>
      import('./layouts/repartidor-layout/repartidor-layout').then((m) => m.RepartidorLayout),
    canActivate: [authGuard, roleGuard],
    data: { roles: ['ROLE_REPARTIDOR'] },
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'perfil' },
      {
        path: 'perfil',
        loadComponent: () =>
          import('./features/repartidor/perfil/perfil').then((m) => m.RepartidorPerfilPage),
        title: 'Perfil repartidor | LibWill',
      },
      {
        path: 'solicitudes',
        loadComponent: () =>
          import('./features/repartidor/solicitudes/solicitudes').then(
            (m) => m.RepartidorSolicitudes,
          ),
        title: 'Solicitudes repartidor | LibWill',
      },
      {
        path: 'entrega-activa',
        loadComponent: () =>
          import('./features/repartidor/entrega-activa/entrega-activa').then(
            (m) => m.EntregaActiva,
          ),
        title: 'Entrega activa | LibWill',
      },
      {
        path: 'mis-entregas',
        loadComponent: () =>
          import('./features/repartidor/mis-entregas/mis-entregas').then((m) => m.MisEntregas),
        title: 'Mis entregas | LibWill',
      },
    ],
  },
  { path: '**', redirectTo: '' },
];
