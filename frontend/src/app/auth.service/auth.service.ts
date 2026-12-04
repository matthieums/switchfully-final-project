import Keycloak from 'keycloak-js';
import { Injectable } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private keycloak = new Keycloak({
    url: 'https://keycloak.switchfully.com',
    realm: 'javafin-2026-09',
    clientId: 'team5-frontend',
  });

  init() {
    return this.keycloak.init({
      onLoad: 'check-sso',
      pkceMethod: 'S256',
      checkLoginIframe: false,
    });
  }
  register() { return this.keycloak.register(); }
  login()    { return this.keycloak.login(); }
  logout()   { return this.keycloak.logout({ redirectUri: window.location.origin }); }
  get isAuthenticated() { return !!this.keycloak.authenticated; }
  get token() { return this.keycloak.token; }
  get username(): string | undefined {
    return this.keycloak.tokenParsed?.['preferred_username'];
  }
}
