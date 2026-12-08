import { Component, signal, inject } from '@angular/core';
import {
  required,
  form,
  validate,
  FormField,
  FormRoot,
} from '@angular/forms/signals';
import { firstValueFrom } from 'rxjs';
import { CourseService, CourseCreateRequest } from '../service/courseService';
import { Router, RouterLink } from '@angular/router';

@Component({
  imports: [FormField, FormRoot],
  selector: 'app-create-course',
  styleUrl: './create-course.scss',
  templateUrl: './create-course.html',
})
export class CreateCourse {
  private courseService = inject(CourseService);
  private router = inject(Router);
  protected readonly newCourse = signal<CourseCreateRequest>({ name: '' });

  courseForm = form(
    this.newCourse,
    (request) => {
      required(request.name, { message: 'You must enter a valid name.' });
      validate(request.name, ({ value }) =>
        value().trim().length === 0 && value().length > 0
          ? { kind: 'blank', message: 'The name cannot be only spaces.' }
          : undefined,
      );
    },
    {
      submission: {
        action: async (f) => {
          try {
            const created = await firstValueFrom(this.courseService.create(f().value()));
            await this.router.navigate(['/courses', created.id]);
            return undefined;
          } catch {
            return { kind: 'serverError', message: 'The form could not be submitted.' };
          }
        },
      },
    },
  );
}
