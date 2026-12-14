import { Component, inject, input, output, signal, resource, computed } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Modal } from '../dashboard-modal/dashboard-modal';
import { AuthService } from '../../auth.service/auth.service';
import { CourseRef } from '../../model/CourseDetails';
import { CourseService } from '../../service/courseService';
import { firstValueFrom } from 'rxjs';
import { CodelabCommentModal } from '../../codelab-comment-modal/codelab-comment-modal';
import { CodelabSummary } from '../../model/CourseDetails';

@Component({
  selector: 'app-course-detail-modal',
  imports: [Modal, RouterLink, CodelabCommentModal],
  templateUrl: './course-detail-modal.html',
})
export class CourseDetailModal {
  protected readonly auth = inject(AuthService);
  private courseService = inject(CourseService);

  readonly course = input.required<CourseRef>();
  readonly closed = output<void>();

  protected readonly selectedModule = signal(0);

  protected readonly modules = computed(() => this.details.value()?.modules ?? []);

  protected close() {
    this.closed.emit();
  }

  protected readonly details = resource({
    params: () => this.course().id,
    loader: ({ params: id }) => firstValueFrom(this.courseService.getCourseDetails(id)),
  });

  protected readonly commentsFor = signal<CodelabSummary | null>(null);
}
