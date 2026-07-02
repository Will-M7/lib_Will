import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterOutlet } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';
import { PosService } from '../../core/services/pos.service';

@Component({
  selector: 'app-pos-layout',
  standalone: true,
  imports: [RouterLink, RouterOutlet],
  templateUrl: './pos-layout.html',
  styleUrl: './pos-layout.scss',
})
export class PosLayout {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  readonly pos = inject(PosService);
  readonly user = this.auth.getCurrentUser();
  readonly displayName = this.user?.nombre ?? this.user?.username ?? this.user?.email ?? 'Vendedor';
  readonly roles = this.auth.getRoles();
  readonly isAdmin = this.auth.hasAnyRole(['ROLE_ADMIN', 'ROLE_ADMIN_TIENDA']);
  readonly roleLabel = this.roles.includes('ROLE_ADMIN')
    ? 'Administrador'
    : this.roles.includes('ROLE_ADMIN_TIENDA')
      ? 'Administrador de tienda'
      : 'Vendedor';

  logout(): void {
    this.auth.logout();
    void this.router.navigate(['/login']);
  }
}
