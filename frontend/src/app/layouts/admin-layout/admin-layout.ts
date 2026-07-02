import { Component, inject, signal } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';

@Component({
  selector: 'app-admin-layout',
  standalone: true,
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  templateUrl: './admin-layout.html',
  styleUrl: './admin-layout.scss',
})
export class AdminLayout {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  readonly sidebarOpen = signal(false);
  readonly user = this.auth.getCurrentUser();
  readonly displayName =
    this.user?.nombre ?? this.user?.username ?? this.user?.email ?? 'Administrador';
  readonly role = this.auth.getRoles().includes('ROLE_ADMIN')
    ? 'Administrador general'
    : 'Administrador de tienda';
  readonly initial = this.displayName.charAt(0).toUpperCase();
  readonly items = [
    { label: 'Dashboard', url: '/admin', icon: 'pi pi-th-large', exact: true },
    { label: 'Productos', url: '/admin/productos', icon: 'pi pi-box' },
    { label: 'Categorías', url: '/admin/categorias', icon: 'pi pi-tags' },
    { label: 'Ventas', url: '/admin/ventas', icon: 'pi pi-receipt' },
    { label: 'Pagos', url: '/admin/pagos', icon: 'pi pi-wallet', accent: true },
    { label: 'Comprobantes', url: '/admin/comprobantes', icon: 'pi pi-file' },
    { label: 'Inventario', url: '/admin/inventario', icon: 'pi pi-warehouse' },
    { label: 'Tiendas', url: '/admin/tiendas', icon: 'pi pi-building' },
    { label: 'Terminales', url: '/admin/terminales', icon: 'pi pi-desktop' },
    { label: 'Reportes', url: '/admin/reportes', icon: 'pi pi-chart-bar' },
    { label: 'Auditoría', url: '/admin/auditoria', icon: 'pi pi-shield' },
    { label: 'Operaciones ventas', url: '/admin/operaciones-ventas', icon: 'pi pi-cog', accent: true },
    { label: 'Delivery', url: '/admin/delivery', icon: 'pi pi-truck' },
  ];

  closeSidebar(): void {
    this.sidebarOpen.set(false);
  }
  logout(): void {
    this.auth.logout();
    void this.router.navigate(['/login']);
  }
}
