import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { AuthService } from '../../../core/auth/auth.service';

@Component({ selector: 'app-login', standalone: true, imports: [ReactiveFormsModule, RouterLink], templateUrl: './login.html', styleUrl: './login.scss' })
export class Login {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  readonly loading = signal(false);
  readonly error = signal('');
  readonly mostrarPassword = signal(false);
  readonly form = this.fb.nonNullable.group({
    username: ['', [Validators.required]],
    password: ['', [Validators.required]],
  });

  submit(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.loading.set(true); this.error.set('');
    this.auth.login(this.form.getRawValue()).pipe(finalize(() => this.loading.set(false))).subscribe({
      next: () => this.redirectAfterLogin(),
      error: error => this.error.set(error?.status === 0
        ? 'No pudimos conectar con LibWill. Verifica que el Gateway esté disponible.'
        : 'Usuario o contraseña incorrectos. Revisa tus datos e inténtalo nuevamente.'),
    });
  }

  private redirectAfterLogin(): void {
    const roles = this.auth.getRoles();
    if (roles.includes('ROLE_ADMIN') || roles.includes('ROLE_ADMIN_TIENDA')) return void this.router.navigate(['/admin']);
    if (roles.includes('ROLE_VENDEDOR')) return void this.router.navigate(['/pos']);
    if (roles.includes('ROLE_CLIENTE')) {
      const returnUrl = this.route.snapshot.queryParamMap.get('returnUrl');
      const safeReturn = returnUrl?.startsWith('/cliente/') ? returnUrl : '/cliente/compras';
      return void this.router.navigateByUrl(safeReturn);
    }
    if (roles.includes('ROLE_REPARTIDOR')) return void this.router.navigate(['/repartidor']);
    void this.router.navigate(['/catalogo']);
  }
}
