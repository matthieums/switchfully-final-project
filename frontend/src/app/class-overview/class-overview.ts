import { Component, resource, input, computed, inject, signal, linkedSignal } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { ClassDetails } from '../model/ClassDetails';
import { HttpErrorResponse } from '@angular/common/http';
import { ClassService } from '../service/classService';
import { LoadingSpinner } from '../loading-spinner/loading-spinner';
import { AuthService } from '../auth.service/auth.service';
import { AddExistingModal } from '../shared/add-existing-modal/add-existing-modal';
import { CourseService } from '../service/courseService';
import { outputFromObservable, rxResource, toObservable } from '@angular/core/rxjs-interop';
import { StudentProfileDetails } from '../student-details/student-details';

@Component({
  imports: [LoadingSpinner, AddExistingModal, StudentProfileDetails],
  selector: 'app-class-overview',
  styleUrl: './class-overview.scss',
  templateUrl: './class-overview.html',
})
export class ClassOverview {
  classService = inject(ClassService);
  private courseService = inject(CourseService);
  auth = inject(AuthService);
  id = input.required<number>();

  classInfo = resource<ClassDetails, number>({
    params: () => this.id(),
    loader: ({ params }) => firstValueFrom(this.classService.get(params)),
  });

  protected readonly errorMessage = computed(() => {
    const err = this.classInfo.error();
    if (!err) return null;
    switch ((err as HttpErrorResponse).status) {
      case 403:
        return 'You are not allowed to view this class.';
      case 404:
        return 'This class does not exist.';
      case 401:
        return 'Please log in again.';
      default:
        return 'Something went wrong. Please try again.';
    }
  });

  /** Student whose profile is shown in place of the overview; resets to null when the class id changes. */
  protected readonly selectedStudentId = linkedSignal<number, number | null>({
    source: this.id,
    computation: () => null,
  });

  /** Emits the open student's id, or null when the overview is shown. */
  readonly selectedStudentChange = outputFromObservable(toObservable(this.selectedStudentId));

  protected readonly showCourseModal = signal(false);

  protected readonly allCourses = rxResource({
    stream: () => this.courseService.getAll(),
  });

  // every course except the one already assigned (if any)
  protected readonly availableCourses = computed(() => {
    const currentId = this.classInfo.value()?.course?.id;
    return (this.allCourses.value() ?? []).filter((c) => c.id !== currentId);
  });

  protected readonly assignCourse = (courseId: number) =>
    this.classService.assignCourse(this.id(), courseId);
}
