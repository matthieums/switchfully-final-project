import { Component, signal, inject } from '@angular/core';
import { required, form, FormField, FormRoot } from '@angular/forms/signals';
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
  private title = 'Create a course';
  protected readonly newCourse = signal<CourseCreateRequest>({ name: '' });

  courseForm = form(
    this.newCourse,
    (request) => {
      required(request.name, { message: 'You must enter a valid name.' });
    },
    {
      submission: {
        action: async () => {
          const created = await firstValueFrom(this.courseService.create(this.newCourse()));
          await this.router.navigate(['/courses', created.id]);
        },
      },
    },
  );
}
