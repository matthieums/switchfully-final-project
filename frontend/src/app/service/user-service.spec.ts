import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { firstValueFrom } from 'rxjs';
import { UserService } from './user-service';
import { StudentDetails } from '../model/StudentDetails';
import { CoachDetails } from '../model/CoachDetails';

describe('UserService', () => {
  let service: UserService;
  let http: HttpTestingController;

  const base = 'http://localhost:8080';

  const student: StudentDetails = {
    id: 7,
    firstname: 'John',
    lastname: 'Doe',
    displayName: 'John Doe',
    email: 'john.doe@example.com',
    lmsClass: { id: 3, name: 'Angular Fundamentals', courseId: null },
  };

  const coach: CoachDetails = {
    id: 10,
    firstname: 'Carl',
    lastname: 'Coach',
    displayName: 'Coach Carl',
    email: 'carl@example.com',
    lmsClasses: [{ id: 3, name: 'Angular Fundamentals', courseId: null }],
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [UserService, provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(UserService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  describe('getStudent', () => {
    it('requests /students/{id} with GET and returns the student', async () => {
      const result = firstValueFrom(service.getStudent(7));

      const req = http.expectOne(`${base}/students/7`);
      expect(req.request.method).toBe('GET');
      req.flush(student);

      expect(await result).toEqual(student);
    });

    it('requests /students/me when the id is null', async () => {
      const result = firstValueFrom(service.getStudent(null));

      http.expectOne(`${base}/students/me`).flush(student);

      expect(await result).toEqual(student);
    });

    it('propagates HTTP errors', async () => {
      const result = firstValueFrom(service.getStudent(999));

      http.expectOne(`${base}/students/999`).flush('Forbidden', {
        status: 403,
        statusText: 'Forbidden',
      });

      const error = await result.catch((e) => e);
      expect(error.status).toBe(403);
    });
  });

  describe('getCoach', () => {
    it('requests /coaches/{id} with GET and returns the coach', async () => {
      const result = firstValueFrom(service.getCoach(10));

      const req = http.expectOne(`${base}/coaches/10`);
      expect(req.request.method).toBe('GET');
      req.flush(coach);

      expect(await result).toEqual(coach);
    });

    it('requests /coaches/me when the id is null', async () => {
      const result = firstValueFrom(service.getCoach(null));

      http.expectOne(`${base}/coaches/me`).flush(coach);

      expect(await result).toEqual(coach);
    });

    it('propagates HTTP errors', async () => {
      const result = firstValueFrom(service.getCoach(999));

      http.expectOne(`${base}/coaches/999`).flush('Not found', {
        status: 404,
        statusText: 'Not Found',
      });

      const error = await result.catch((e) => e);
      expect(error.status).toBe(404);
    });
  });
});
