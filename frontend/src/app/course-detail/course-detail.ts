import { Component, computed, inject, input, numberAttribute } from '@angular/core';
import { CourseService } from '../service/courseService';
import { RouterLink } from '@angular/router';
import { rxResource } from '@angular/core/rxjs-interop';

@Component({
  imports: [RouterLink],
  selector: 'app-course-detail',
  styleUrl: './course-detail.scss',
  templateUrl: './course-detail.html',
})
export class CourseDetail {
  private courseService = inject(CourseService);
  readonly courseId = input.required({ transform: numberAttribute });
  protected readonly course = rxResource({
    params: () => this.courseId(),
    stream: ({ params }) => this.courseService.getById(params),
  });

  sortedModules = computed(() =>
    [...(this.course.value()?.modules ?? [])].sort((a, b) => a.id - b.id),
  );
}
