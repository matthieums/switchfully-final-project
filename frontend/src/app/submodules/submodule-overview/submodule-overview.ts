import { Component, inject, input } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { SubmoduleService } from '../../service/submoduleService'


@Component({
  imports: [],
  selector: 'app-submodule-overview',
  styleUrl: './submodule-overview.scss',
  templateUrl: './submodule-overview.html',
})
export class SubmoduleOverview {
  private submoduleService = inject(SubmoduleService);

  moduleId = input.required<number>();

  submodulesResource = rxResource({
    params: () => this.moduleId(),
    stream: ({ params }) =>
      this.submoduleService.getSubmoduleOverviews(params)
   });
}
