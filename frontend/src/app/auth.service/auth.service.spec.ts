import { TestBed } from '@angular/core/testing';
import { vi } from 'vitest';
import { AuthService } from './auth.service';

vi.mock('keycloak-js', () => ({
  default: vi.fn().mockImplementation(function () {
    return {
      init: vi.fn().mockResolvedValue(false),
      register: vi.fn(),
      login: vi.fn(),
      logout: vi.fn(),
      authenticated: false,
      token: undefined,
    };
  }),
}));

describe('AuthService', () => {
  let service: AuthService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(AuthService);
  });

  it('should create', () => {
    expect(service).toBeTruthy();
  });

  it('is not authenticated by default', () => {
    expect(service.isAuthenticated).toBe(false);
  });
});
