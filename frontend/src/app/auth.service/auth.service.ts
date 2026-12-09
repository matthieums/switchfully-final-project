import Keycloak from 'keycloak-js';
import { Injectable } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private keycloak = new Keycloak({
    url: 'https://keycloak.switchfully.com',
    realm: 'endproject-team4',
    clientId: 'lms-frontend',
  });

  init() {
    return this.keycloak.init({
      onLoad: 'check-sso',
      pkceMethod: 'S256',
      checkLoginIframe: false,
    });
  }
  register() {
    return this.keycloak.register({
      redirectUri: window.location.origin + '/me',
    });
  }
  login() {
    return this.keycloak.login();
  }
  logout() {
    return this.keycloak.logout({ redirectUri: window.location.origin });
  }
  get isAuthenticated() {
    return !!this.keycloak.authenticated;
  }
  get token() {
    return this.keycloak.token;
  }
  get username(): string | undefined {
    return this.keycloak.tokenParsed?.['preferred_username'];
  }

  get roles(): string[] {
    const access = this.keycloak.tokenParsed?.['lms-backend']?.roles ?? {};
    return Object.values<any>(access).flatMap((c) => c.roles ?? []);
  }

  get isCoach() {
    return this.roles.includes('COACH');
  }
  get isStudent() {
    return this.roles.includes('STUDENT');
  }

  async getValidToken(): Promise<string | undefined> {
    if (!this.keycloak.authenticated) return undefined;
    try {
      await this.keycloak.updateToken(30); // refresh if it expires in < 30 s
    } catch {
      await this.keycloak.login(); // refresh token expired → log in again
    }
    return this.keycloak.token;
  }
}
