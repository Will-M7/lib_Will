import { Component, inject, signal } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';
import { CarritoService } from '../../core/services/carrito.service';

@Component({ selector: 'app-client-layout', standalone: true, imports: [RouterLink, RouterLinkActive, RouterOutlet], templateUrl: './client-layout.html', styleUrl: './client-layout.scss' })
export class ClientLayout {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  readonly carrito = inject(CarritoService);
  readonly menuOpen = signal(false);
  readonly user = this.auth.getCurrentUser();
  readonly displayName = this.user?.nombre ?? this.user?.username ?? this.user?.email ?? 'Cliente LibWill';
  readonly initial = this.displayName.charAt(0).toUpperCase();

  logout(): void { this.auth.logout(); void this.router.navigate(['/']); }
}
