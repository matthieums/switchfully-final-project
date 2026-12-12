import { Component, computed, inject, input } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { ModuleService } from '../../service/module-service';
import { RouterLink } from '@angular/router';

@Component({
  imports: [RouterLink],
  selector: 'app-module-detail',
  styleUrl: './module-detail.scss',
  templateUrl: './module-detail.html',
})
export class ModuleDetail {
  private moduleService = inject(ModuleService);
  moduleId = input.required<number>();
  courseId = input<number | undefined, string | undefined>(undefined, {
    transform: (v) => (v ? Number(v) : undefined),
  });

  module = rxResource({
    params: () => this.moduleId(),
    stream: ({ params }) => this.moduleService.getIncludeSubModules(params),
  });

  sortedSubmodules = computed(() =>
    [...(this.module.value()?.submodules ?? [])].sort((a, b) => a.subModuleId - b.subModuleId),
  );
}
