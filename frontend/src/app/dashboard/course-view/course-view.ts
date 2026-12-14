import { Component, computed, inject, resource, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { RouterLink } from '@angular/router';
import { CourseService } from '../../service/courseService';
import { AuthService } from '../../auth.service/auth.service';
import { Modal } from '../dashboard-modal/dashboard-modal';
import { CreateCourse } from '../../create-course/create-course';
import { CourseDetailModal } from '../course-detail-modal/course-detail-modal';
import { CourseRef } from '../../model/CourseDetails';

type CourseModal = { type: 'create' } | { type: 'course'; course: CourseRef } | null;

@Component({
  imports: [Modal, RouterLink, CreateCourse, CourseDetailModal],
  selector: 'app-course-view',
  styleUrl: './course-view.scss',
  templateUrl: './course-view.html',
})
export class CourseView {
  private courseService = inject(CourseService);
  protected readonly auth = inject(AuthService);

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

  openCreate() {
    this.modal.set({ type: 'create' });
  }

  openCourse(course: CourseRef) {
    this.modal.set({ type: 'course', course });
  }

  closeModal() {
    this.modal.set(null);
  }

  onCreated() {
    this.closeModal();
    this.courses.reload();
  }
}
