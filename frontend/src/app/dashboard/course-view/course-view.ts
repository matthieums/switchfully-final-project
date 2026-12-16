import { Component, computed, inject, resource, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { CourseService } from '../../service/courseService';
import { AuthService } from '../../auth.service/auth.service';
import { CourseDetailModal } from '../course-detail-modal/course-detail-modal';
import { CourseRef } from '../../model/CourseDetails';

@Component({
  imports: [RouterLink, CourseDetailModal],
  selector: 'app-course-view',
  styleUrl: './course-view.scss',
  templateUrl: './course-view.html',
})
export class CourseView {
  private courseService = inject(CourseService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);
  protected readonly auth = inject(AuthService);

  private readonly queryParams = toSignal(this.route.queryParamMap, { requireSync: true });

  protected readonly courses = resource({
    loader: () =>
      firstValueFrom(
        this.auth.isCoach
          ? this.courseService.getAll()
          : this.courseService.getCourseOfCurrentStudent(),
      ),
  });

  protected readonly search = signal('');
  protected readonly filtered = computed(() => {
    const term = this.search().trim().toLowerCase();
    const list = this.courses.value() ?? [];
    return term ? list.filter((c) => c.name.toLowerCase().includes(term)) : list;
  });

  /** The course whose modal is open, taken from ?course=<id> */
  protected readonly openedCourse = computed(() => {
    const id = Number(this.queryParams().get('course'));
    if (!id) return null;
    return (this.courses.value() ?? []).find((c) => c.id === id) ?? null;
  });

  openCourse(course: CourseRef) {
    this.router.navigate([], {
      relativeTo: this.route,
      queryParams: { course: course.id },
      queryParamsHandling: 'merge',
    });
  }

  closeCourse() {
    this.router.navigate([], {
      relativeTo: this.route,
      queryParams: { course: null, module: null },
      queryParamsHandling: 'merge',
      replaceUrl: true,
    });
  }
}
