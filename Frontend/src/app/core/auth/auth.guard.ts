import { Injectable, inject } from '@angular/core';
import { CanActivate } from '@angular/router';
import { AuthService } from './auth.service';

@Injectable({ providedIn: 'root' })
export class AuthGuard implements CanActivate {
  private auth = inject(AuthService);

  canActivate(): boolean {
    if (this.auth.isAuthenticated) {
      return true;
    }
    if (this.auth.isInitialized) {
      void this.auth.login();
      return false;
    }
    // Allow viewing UI shell with a sign-in banner if Keycloak is temporarily offline
    return true;
  }
}
