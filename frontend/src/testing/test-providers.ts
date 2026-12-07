import { provideRouter } from '@angular/router';
import { vi } from 'vitest';
import { AuthService } from '../app/auth.service/auth.service';

export const testProviders = () => [
  provideRouter([]),
  {
    provide: AuthService,
    useValue: {
      isAuthenticated: false,
      username: undefined,
      register: vi.fn(),
      login: vi.fn(),
      logout: vi.fn(),
    },
  },
];
