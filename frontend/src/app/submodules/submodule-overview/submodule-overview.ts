import { Component, computed, inject, input, numberAttribute } from '@angular/core';
import { Location } from '@angular/common';
import { rxResource } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { of } from 'rxjs';
import { SubmoduleService } from '../../service/submoduleService';
import { ModuleService } from '../../service/module-service';
import { CourseService } from '../../service/courseService';
import { optionalNumber } from '../../shared/route-params';
import { Breadcrumb, BreadcrumbItem } from '../../breadcrumb/breadcrumb';

@Component({
  imports: [RouterLink, Breadcrumb],
  selector: 'app-submodule-overview',
  styleUrl: './submodule-overview.scss',
  templateUrl: './submodule-overview.html',
})
export class SubmoduleOverview {
  private readonly submoduleService = inject(SubmoduleService);
  private readonly moduleService = inject(ModuleService);
  private readonly courseService = inject(CourseService);
  private readonly location = inject(Location);

  readonly submoduleId = input.required({ transform: numberAttribute });
  readonly moduleId = input(undefined, { transform: optionalNumber });
  readonly courseId = input(undefined, { transform: optionalNumber });

  submodule = rxResource({
    params: () => this.submoduleId(),
    stream: ({ params }) => this.submoduleService.getIncludeCodelabs(params),
  });

  private readonly parentModule = rxResource({
    params: () => this.moduleId(),
    stream: ({ params }) => (params ? this.moduleService.getIncludeSubModules(params) : of(null)),
  });

  private readonly course = rxResource({
    params: () => this.courseId(),
    stream: ({ params }) => (params ? this.courseService.getById(params) : of(null)),
  });

  //Navigation
  readonly hasQueryParams = computed(() => Boolean(this.courseId() || this.moduleId()));

  readonly breadcrumbs = computed<BreadcrumbItem[]>(() => {
    const items: BreadcrumbItem[] = [{ label: 'Courses', link: ['/dashboard'] }];

    const c = this.course.value();
    const cId = this.courseId();
    if (c && cId) {
      items.push({ label: c.name, link: ['/courses', cId] });
    }

    const m = this.parentModule.value();
    const mId = this.moduleId();
    if (m && mId) {
      items.push({
        label: m.name,
        link: ['/modules', mId],
        queryParams: cId ? { courseId: cId } : undefined,
      });
    }

    const s = this.submodule.value();
    if (s) {
      items.push({ label: s.name });
    }

    return items;
  });

  goBack(): void {
    this.location.back();
  }
}
