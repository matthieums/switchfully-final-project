import { Component, computed, inject, resource, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { CourseService } from '../../service/courseService';
import { AuthService } from '../../auth.service/auth.service';
import { Modal } from '../dashboard-modal/dashboard-modal';
import { CreateCourse } from '../../create-course/create-course';
import { CourseDetailModal } from '../course-detail-modal/course-detail-modal';
import { CourseRef } from '../../model/CourseDetails';
import { toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';

type CourseModal = { type: 'create' } | { type: 'course'; course: CourseRef } | null;

@Component({
  imports: [Modal, CreateCourse, CourseDetailModal],
  selector: 'app-course-view',
  styleUrl: './course-view.scss',
  templateUrl: './course-view.html',
})
export class CourseView {
  private courseService = inject(CourseService);
  protected readonly auth = inject(AuthService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);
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

  protected readonly modal = signal<CourseModal>(null);

  protected readonly openedCourse = computed(() => {
    const id = Number(this.queryParams().get('course'));
    if (!id) return null;
    return (this.courses.value() ?? []).find((c) => c.id === id) ?? null;
  });

  protected readonly creating = signal(false);

  openCreate() {
    this.creating.set(true);
  }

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

  onCreated() {
    this.creating.set(false);
    this.courses.reload();
  }
}
