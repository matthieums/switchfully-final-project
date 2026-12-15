import { Component, inject, input, output, signal, resource, computed } from '@angular/core';
import { Modal } from '../dashboard-modal/dashboard-modal';
import { AuthService } from '../../auth.service/auth.service';
import { CourseRef } from '../../model/CourseDetails';
import { CourseService } from '../../service/courseService';
import { firstValueFrom } from 'rxjs';
import { CodelabCommentModal } from '../../codelab-comment-modal/codelab-comment-modal';
import { CodelabSummary } from '../../model/CourseDetails';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { toSignal } from '@angular/core/rxjs-interop';

@Component({
  selector: 'app-course-detail-modal',
  imports: [Modal, RouterLink, CodelabCommentModal],
  templateUrl: './course-detail-modal.html',
})
export class CourseDetailModal {
  protected readonly auth = inject(AuthService);
  private courseService = inject(CourseService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);
  private readonly queryParams = toSignal(this.route.queryParamMap, { requireSync: true });

  readonly course = input.required<CourseRef>();
  readonly closed = output<void>();

  protected readonly selectedModule = computed(() => Number(this.queryParams().get('module') ?? 0));

  protected readonly modules = computed(() => this.details.value()?.modules ?? []);

  protected close() {
    this.closed.emit();
  }

  protected readonly details = resource({
    params: () => this.course().id,
    loader: ({ params: id }) => firstValueFrom(this.courseService.getCourseDetails(id)),
  });

  protected readonly commentsFor = signal<CodelabSummary | null>(null);

  protected selectModule(index: number) {
    this.router.navigate([], {
      relativeTo: this.route,
      queryParams: { module: index || null },
      queryParamsHandling: 'merge',
      replaceUrl: true,
    });
  }
}
