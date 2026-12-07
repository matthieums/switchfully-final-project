import { Component, inject } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { SubmoduleService } from '../submoduleService'


@Component({
  imports: [],
  selector: 'app-submodule-overview',
  styleUrl: './submodule-overview.scss',
  templateUrl: './submodule-overview.html',
})
export class SubmoduleOverview {
  private submoduleService = inject(SubmoduleService);

  submodulesResource = rxResource({
    stream: () => this.submoduleService.getSubmoduleOverviews()
    });

}
