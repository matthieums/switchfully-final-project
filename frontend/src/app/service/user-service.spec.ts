import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { UserService, UserInfo } from './user-service';
import { firstValueFrom } from 'rxjs';

describe('UserService', () => {
  let service: UserService;
  let httpTestingController: HttpTestingController;

  const apiUrl = 'http://localhost:8080/students/me';

  const mockUser: UserInfo = {
    id: '123',
    firstname: 'John',
    lastname: 'Doe',
    displayName: 'John Doe',
    email: 'john.doe@example.com',
    lmsClassName: 'Angular Fundamentals',
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [UserService, provideHttpClient(), provideHttpClientTesting()],
    });

    service = TestBed.inject(UserService);
    httpTestingController = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTestingController.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should send a GET request to retrieve the current user', () => {
    service.getUserInfo().subscribe();

    const request = httpTestingController.expectOne(apiUrl);

    expect(request.request.method).toBe('GET');

    request.flush(mockUser);
  });

  it('should return the user information', async () => {
    const userPromise = firstValueFrom(service.getUserInfo());

    const request = httpTestingController.expectOne(apiUrl);

    request.flush(mockUser);

    const user = await userPromise;

    expect(user).toEqual(mockUser);
  });

  it('should propagate HTTP errors', async () => {
    const userPromise = firstValueFrom(service.getUserInfo());

    const request = httpTestingController.expectOne(apiUrl);

    request.flush('Internal server error', {
      status: 500,
      statusText: 'Internal Server Error',
    });

    const error = await userPromise.catch((error) => error);

    expect(error.status).toBe(500);
  });
});
