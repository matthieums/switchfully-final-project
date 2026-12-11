import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { firstValueFrom } from 'rxjs';
import { CourseService, CourseResponse, CourseWithModulesResponse } from './courseService';

describe('CourseService', () => {
  let service: CourseService;
  let http: HttpTestingController;

  const base = 'http://localhost:8080/courses';
  const course: CourseResponse = { id: 1, name: 'Java Basics' };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(CourseService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('create posts the request to /courses', async () => {
    const result = firstValueFrom(service.create({ name: 'Java Basics' }));

    const req = http.expectOne(base);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ name: 'Java Basics' });
    req.flush(course);

    expect(await result).toEqual(course);
  });

  it('getById requests /courses/{id}', async () => {
    const detail: CourseWithModulesResponse = { id: 1, name: 'Java Basics', modules: [] };
    const result = firstValueFrom(service.getById(1));

    const req = http.expectOne(`${base}/1`);
    expect(req.request.method).toBe('GET');
    req.flush(detail);

    expect(await result).toEqual(detail);
  });

  it('update puts the request to /courses/{id}', async () => {
    const result = firstValueFrom(service.update(1, { name: 'Renamed' }));

    const req = http.expectOne(`${base}/1`);
    expect(req.request.method).toBe('PUT');
    expect(req.request.body).toEqual({ name: 'Renamed' });
    req.flush({ id: 1, name: 'Renamed' });

    expect(await result).toEqual({ id: 1, name: 'Renamed' });
  });

  it('getAll requests /courses', async () => {
    const result = firstValueFrom(service.getAll());

    const req = http.expectOne(base);
    expect(req.request.method).toBe('GET');
    req.flush([course]);

    expect(await result).toEqual([course]);
  });

  describe('getCourseOfCurrentStudent', () => {
    it('wraps the single course in a list', async () => {
      const result = firstValueFrom(service.getCourseOfCurrentStudent());

      http.expectOne(`${base}/me`).flush(course);

      expect(await result).toEqual([course]);
    });

    it('returns an empty list when the body is null', async () => {
      const result = firstValueFrom(service.getCourseOfCurrentStudent());

      http.expectOne(`${base}/me`).flush(null);

      expect(await result).toEqual([]);
    });

    it.each([404, 409])('returns an empty list on a %i', async (status) => {
      const result = firstValueFrom(service.getCourseOfCurrentStudent());

      http.expectOne(`${base}/me`).flush('nope', { status, statusText: 'Error' });

      expect(await result).toEqual([]);
    });

    it('propagates other errors', async () => {
      const result = firstValueFrom(service.getCourseOfCurrentStudent());

      http.expectOne(`${base}/me`).flush('boom', { status: 500, statusText: 'Server Error' });

      const error = await result.catch((e) => e);
      expect(error.status).toBe(500);
    });
  });
});
