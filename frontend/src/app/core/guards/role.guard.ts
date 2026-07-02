import { inject } from '@angular/core'; import { CanActivateFn, Router } from '@angular/router'; import { AuthService } from '../auth/auth.service';
export const roleGuard: CanActivateFn = route => inject(AuthService).hasAnyRole((route.data['roles'] as string[] | undefined) ?? []) ? true : inject(Router).createUrlTree(['/']);
