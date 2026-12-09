import { Component, inject, input, numberAttribute, resource } from '@angular/core';
import { CourseService, CourseWithModulesResponse } from '../service/courseService';
import { RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { rxResource } from '@angular/core/rxjs-interop';

@Component({
  imports: [RouterLink],
  selector: 'app-course-detail',
  styleUrl: './course-detail.scss',
  templateUrl: './course-detail.html',
})
export class CourseDetail {
  private courseService = inject(CourseService);
  readonly id = input.required({ transform: numberAttribute });
  private title = 'Course overview';
  protected readonly course = rxResource({
    params: () => this.id(),
    stream: ({ params }) => this.courseService.getById(params),
  });
}
