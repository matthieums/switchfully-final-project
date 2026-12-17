import { Component, signal, inject, input, output } from '@angular/core';
import { required, form, validate, FormField, FormRoot } from '@angular/forms/signals';
import { firstValueFrom } from 'rxjs';
import { CourseService, CourseRequest, CourseResponse } from '../service/courseService';
import { Router } from '@angular/router';
import { Location } from '@angular/common';

@Component({
  imports: [FormField, FormRoot],
  selector: 'app-create-course',
  styleUrl: './create-course.scss',
  templateUrl: './create-course.html',
})
export class CreateCourse {
  private courseService = inject(CourseService);
  private router = inject(Router);
  private location = inject(Location);

  redirectAfterCreate = input(true, {
    transform: (v: boolean | undefined) => v ?? true,
  });
  created = output<CourseResponse>();
  cancelled = output<void>();

  protected readonly newCourse = signal<CourseRequest>({ name: '' });

  protected cancel(): void {
    this.location.back();
  }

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
            this.newCourse.set({ name: '' });
            this.created.emit(created);
            console.log(this.redirectAfterCreate());
            if (this.redirectAfterCreate()) {
              await this.router.navigate(['/courses', created.id]);
            }
            return undefined;
          } catch {
            return { kind: 'serverError', message: 'The form could not be submitted.' };
          }
        },
      },
    },
  );
}
