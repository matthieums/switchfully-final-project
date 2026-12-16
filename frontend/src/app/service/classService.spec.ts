import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { firstValueFrom } from 'rxjs';
import { ClassService, ClassCreatedResponse } from './classService';
import { ClassDetails } from '../model/ClassDetails';
import { ClassSummary } from '../model/ClassSummary';

describe('ClassService', () => {
  let service: ClassService;
  let http: HttpTestingController;

  const base = 'http://localhost:8080/class';

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(ClassService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  describe('create', () => {
    it('posts the request to /class and returns the created class', async () => {
      const created: ClassCreatedResponse = { id: 42, name: 'Java 2027' };
      const result = firstValueFrom(service.create({ name: 'Java 2027', courseId: null }));

      const req = http.expectOne(base);
      expect(req.request.method).toBe('POST');
      expect(req.request.body).toEqual({ name: 'Java 2027', courseId: null });
      req.flush(created);

      expect(await result).toEqual(created);
    });

    it('propagates a 403', async () => {
      const result = firstValueFrom(service.create({ name: 'X', courseId: null }));

      http.expectOne(base).flush('Forbidden', { status: 403, statusText: 'Forbidden' });

      const error = await result.catch((e) => e);
      expect(error.status).toBe(403);
    });
  });

  describe('get', () => {
    it('requests /class/{id} and returns the details', async () => {
      const details: ClassDetails = {
        id: 5,
        name: 'Java 2027',
        course: null,
        students: [{ id: 1, displayName: 'Annie' }],
        coaches: [{ id: 10, displayName: 'Carl' }],
      };
      const result = firstValueFrom(service.get(5));

      const req = http.expectOne(`${base}/5`);
      expect(req.request.method).toBe('GET');
      req.flush(details);

      expect(await result).toEqual(details);
    });

    it('propagates a 404', async () => {
      const result = firstValueFrom(service.get(999));

      http.expectOne(`${base}/999`).flush('Not found', { status: 404, statusText: 'Not Found' });

      const error = await result.catch((e) => e);
      expect(error.status).toBe(404);
    });
  });

  describe('getMyClasses', () => {
    it('requests /class and returns the list', async () => {
      const classes: ClassSummary[] = [
        { id: 1, name: 'Java 2027', course: {id: 9, name: 'test'} },
        { id: 2, name: 'Angular', course: null },
      ];
      const result = firstValueFrom(service.getMyClasses());

      const req = http.expectOne(base);
      expect(req.request.method).toBe('GET');
      req.flush(classes);

      expect(await result).toEqual(classes);
    });

    it('returns an empty list as is', async () => {
      const result = firstValueFrom(service.getMyClasses());

      http.expectOne(base).flush([]);

      expect(await result).toEqual([]);
    });
  });
});
