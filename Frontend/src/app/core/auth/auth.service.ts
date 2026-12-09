import { Injectable } from '@angular/core';
import Keycloak, { KeycloakInstance } from 'keycloak-js';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private keycloak: KeycloakInstance = new Keycloak(environment.keycloak);
  private initialized = false;

  async initialize(): Promise<void> {
    try {
      await this.keycloak.init({
        onLoad: 'check-sso',
        pkceMethod: 'S256',
        checkLoginIframe: false
      });
      this.initialized = true;
    } catch (e) {
      console.warn('Keycloak is not reachable yet.', e);
    }
  }

  get isInitialized(): boolean {
    return this.initialized;
  }

  get isAuthenticated(): boolean {
    return !!this.keycloak.authenticated;
  }

  get username(): string {
    return (this.keycloak.tokenParsed?.['preferred_username'] as string) ?? 'Guest';
  }

  get roles(): string[] {
    const realmRoles = (this.keycloak.tokenParsed?.['realm_access']?.['roles'] as string[]) ?? [];
    return realmRoles.map(r => r.toUpperCase());
  }

  async login(): Promise<void> {
    if (!this.initialized) {
      await this.initialize();
    }
    await this.keycloak.login();
  }

  async logout(): Promise<void> {
    await this.keycloak.logout({ redirectUri: window.location.origin });
  }

  async getToken(): Promise<string | undefined> {
    if (!this.keycloak.authenticated) return undefined;
    try {
      await this.keycloak.updateToken(30);
      return this.keycloak.token;
    } catch {
      return undefined;
    }
  }

  hasAnyRole(required: string[]): boolean {
    const upper = required.map(r => r.toUpperCase());
    return upper.some(r => this.roles.includes(r));
  }
}
