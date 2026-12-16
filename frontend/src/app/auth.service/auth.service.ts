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
      redirectUri: document.baseURI.replace(/\/$/, '') + '/me',
    });
  }
  login() {
    return this.keycloak.login();
  }
  logout() {
    return this.keycloak.logout({ redirectUri: document.baseURI.replace(/\/$/, '') });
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
    const access = this.keycloak.tokenParsed?.['resource_access'];
    return access?.['lms-backend']?.roles ?? [];
  }

  get isCoach() {
    return this.roles.includes('ROLE_COACH');
  }
  get isStudent() {
    return this.roles.includes('ROLE_STUDENT');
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
