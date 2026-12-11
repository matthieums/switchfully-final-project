import { Component, inject, input } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { ModuleService } from '../../service/module-service'
import { RouterLink } from '@angular/router';
import { SubmoduleService } from '../../service/submoduleService';


@Component({
  imports: [RouterLink],
  selector: 'app-submodule-overview',
  styleUrl: './submodule-overview.scss',
  templateUrl: './submodule-overview.html',
})
export class SubmoduleOverview {
  private moduleService = inject(SubmoduleService);

  submoduleId = input.required<number>();

  submodulesResource = rxResource({
    params: () => this.submoduleId(),
    stream: ({ params }) =>
      this.moduleService.getIncludeCodelabs(params)
   });
}
