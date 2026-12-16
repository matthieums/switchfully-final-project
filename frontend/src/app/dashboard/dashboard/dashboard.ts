import { Component, computed, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute, Router } from '@angular/router';
import { AuthService } from '../../auth.service/auth.service';
import { ClassView } from '../class-view/class-view';
import { CourseView } from '../course-view/course-view';
import { ModuleView } from '../module-view/module-view';
import { SubmoduleView } from '../submodule-view/submodule-view';
import { CodelabView } from '../codelab-view/codelab-view';

const DEFAULT_TAB = 'classes';
const COACH_ONLY_TABS = ['modules', 'submodules', 'codelabs'];

@Component({
  selector: 'app-dashboard',
  imports: [ClassView, CourseView, ModuleView, SubmoduleView, CodelabView],
  templateUrl: './dashboard.html',
})
export class Dashboard {
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  protected readonly auth = inject(AuthService);

  private readonly queryParams = toSignal(this.route.queryParamMap, { requireSync: true });

  protected readonly activeTab = computed(() => {
    const tab = this.queryParams().get('tab') ?? DEFAULT_TAB;
    if (!this.auth.isCoach && COACH_ONLY_TABS.includes(tab)) {
      return DEFAULT_TAB;
    }
    return tab;
  });

  protected selectTab(tab: string) {
    this.router.navigate([], {
      relativeTo: this.route,
      queryParams: { tab },
      replaceUrl: true,
    });
  }
}
