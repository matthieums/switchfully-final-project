import { Component, inject, input, numberAttribute } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { SubmoduleService } from '../../service/submoduleService';
import { optionalNumber } from '../../shared/route-params';


@Component({
  imports: [RouterLink],
  selector: 'app-submodule-overview',
  styleUrl: './submodule-overview.scss',
  templateUrl: './submodule-overview.html',
})
export class SubmoduleOverview {
  private moduleService = inject(SubmoduleService);

  readonly submoduleId = input.required({ transform: numberAttribute });
  readonly moduleId = input(undefined, { transform: optionalNumber });

  submodule = rxResource({
    params: () => this.submoduleId(),
    stream: ({ params }) => this.moduleService.getIncludeCodelabs(params),
  });
}
