import { Component, computed, inject, resource, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { CourseService } from '../../service/courseService';
import { AuthService } from '../../auth.service/auth.service';
import { Modal } from '../dashboard-modal/dashboard-modal';
import { RouterLink } from '@angular/router';
import { CreateCourse } from '../../create-course/create-course';

interface DemoCodelab {
  name: string;
}
interface DemoSubmodule {
  name: string;
  codelabs: DemoCodelab[];
}
interface DemoModule {
  name: string;
  submodules: DemoSubmodule[];
}

interface CourseRef {
  id: number;
  name: string;
}

type CourseModal = { type: 'create' } | { type: 'course'; course: CourseRef } | null;

@Component({
  imports: [Modal, RouterLink, CreateCourse],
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
  protected readonly selectedModule = signal(0);

  protected readonly demoModules: DemoModule[] = [
    {
      name: 'Module 1: Java basics',
      submodules: [
        {
          name: 'Variables and types',
          codelabs: [{ name: 'Hello World' }, { name: 'Primitive types' }],
        },
        { name: 'Control flow', codelabs: [{ name: 'If and switch' }, { name: 'Loops' }] },
      ],
    },
    {
      name: 'Module 2: Object-oriented programming',
      submodules: [
        { name: 'Classes and objects', codelabs: [{ name: 'Your first class' }] },
        { name: 'Inheritance', codelabs: [{ name: 'Extending a class' }, { name: 'Interfaces' }] },
      ],
    },
    { name: 'Module 3: Collections', submodules: [] },
  ];

  openCreate() {
    this.modal.set({ type: 'create' });
  }
  openCourse(course: CourseRef) {
    this.selectedModule.set(0);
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
