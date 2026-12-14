import { Component, inject, input, output, signal, resource, computed } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Modal } from '../dashboard-modal/dashboard-modal';
import { AuthService } from '../../auth.service/auth.service';
import { CourseRef } from '../../model/CourseDetails';
import { CourseService } from '../../service/courseService';
import { firstValueFrom } from 'rxjs';

@Component({
  selector: 'app-course-detail-modal',
  imports: [Modal, RouterLink],
  templateUrl: './course-detail-modal.html',
})
export class CourseDetailModal {
  protected readonly auth = inject(AuthService);
  private courseService = inject(CourseService);

  readonly course = input.required<CourseRef>();
  readonly closed = output<void>();

  protected readonly selectedModule = signal(0);

  protected readonly details = resource({
    params: () => {
      console.log('course passed to modal:', this.course());
      return this.course().id;
    },
    loader: ({ params: id }) => firstValueFrom(this.courseService.getCourseDetails(id)),
  });

  protected readonly modules = computed(() => this.details.value()?.modules ?? []);

  protected close() {
    this.closed.emit();
  }
}
