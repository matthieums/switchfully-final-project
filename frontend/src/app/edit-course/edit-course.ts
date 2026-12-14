import { Component, inject, input, linkedSignal, numberAttribute } from '@angular/core';
import { Router } from '@angular/router';
import { rxResource } from '@angular/core/rxjs-interop';
import { required, validate, form, FormField, FormRoot } from '@angular/forms/signals';
import { firstValueFrom } from 'rxjs';
import { CourseService, CourseRequest } from '../service/courseService';

@Component({
  imports: [FormField, FormRoot],
  selector: 'app-edit-course',
  templateUrl: './edit-course.html',
})
export class EditCourse {
  private readonly courseService = inject(CourseService);
  private readonly router = inject(Router);
  readonly courseId = input.required({ transform: numberAttribute });

  protected readonly course = rxResource({
    params: () => this.courseId(),
    stream: ({ params }) => this.courseService.getById(params),
  });

  protected readonly model = linkedSignal<CourseRequest>(() => ({
    name: this.course.hasValue() ? this.course.value().name : '',
  }));

  protected readonly courseForm = form(
    this.model,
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
            await firstValueFrom(this.courseService.update(this.courseId(), f().value()));
            await this.router.navigate(['/courses', this.courseId()]);
            return undefined;
          } catch {
            return { kind: 'serverError', message: 'The changes could not be saved.' };
          }
        },
      },
    },
  );

  protected cancel() {
    this.router.navigate(['/courses', this.courseId()]);
  }
}
