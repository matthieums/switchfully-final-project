import { Component, signal, computed, inject } from '@angular/core';
import { ClassView } from '../class-view/class-view';
import { CourseView } from '../course-view/course-view'
import { toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute, Router } from '@angular/router';
type Tab = 'classes' | 'courses';

@Component({
  imports: [ClassView, CourseView],
  selector: 'app-dashboard',
  styleUrl: './dashboard.scss',
  templateUrl: './dashboard.html',
})
export class Dashboard {
  private router = inject(Router);
  private route = inject(ActivatedRoute);
  private readonly queryParams = toSignal(this.route.queryParamMap, { requireSync: true });

  protected readonly activeTab = computed(() => this.queryParams().get('tab') ?? 'classes');

  protected selectTab(tab: string) {
    this.router.navigate([], {
      relativeTo: this.route,
      queryParams: { tab, course: null, module: null }, // switching tab closes the modal
      queryParamsHandling: 'merge',
      replaceUrl: true,
    });
  }
}
