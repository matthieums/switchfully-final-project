import { Component, computed, inject, input, numberAttribute } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { ModuleService } from '../../service/module-service';
import { RouterLink } from '@angular/router';
import {optionalNumber} from "../../shared/route-params";

@Component({
  imports: [RouterLink],
  selector: 'app-module-detail',
  styleUrl: './module-detail.scss',
  templateUrl: './module-detail.html',
})
export class ModuleDetail {
  private moduleService = inject(ModuleService);
  readonly moduleId = input.required({ transform: numberAttribute });
  readonly courseId = input(undefined, { transform: optionalNumber });

  protected readonly basePath = computed(() => {
    const cId = this.courseId();
    return cId !== undefined
      ? ['/courses', cId, 'modules', this.moduleId()]
      : ['/modules', this.moduleId()];
  });

  module = rxResource({
    params: () => this.moduleId(),
    stream: ({ params }) => this.moduleService.getIncludeSubModules(params),
  });

  sortedSubmodules = computed(() =>
    [...(this.module.value()?.submodules ?? [])].sort((a, b) => a.subModuleId - b.subModuleId),
  );
}
