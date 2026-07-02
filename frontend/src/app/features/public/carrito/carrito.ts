import { CurrencyPipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../../core/auth/auth.service';
import { CarritoService } from '../../../core/services/carrito.service';

@Component({ selector: 'app-carrito', standalone: true, imports: [CurrencyPipe, RouterLink], templateUrl: './carrito.html', styleUrl: './carrito.scss' })
export class Carrito {
  readonly carrito = inject(CarritoService);
  private readonly auth = inject(AuthService);
  readonly continuarRuta = this.auth.isAuthenticated() ? '/cliente/checkout' : '/login';
}
