import {
  Component,
  inject,
  input,
  numberAttribute,
  linkedSignal,
} from '@angular/core';
import { SubmoduleService } from '../../service/submoduleService';
import { form, FormField, FormRoot, required, validate } from '@angular/forms/signals';
import { Router } from '@angular/router';
import { rxResource } from '@angular/core/rxjs-interop';
import { CourseRequest } from '../../service/courseService';
import { firstValueFrom } from 'rxjs';
import {UpdateSubmoduleRequest} from '../submodule.model';

@Component({
  imports: [FormField, FormRoot],
  selector: 'app-submodule-update',
  styleUrl: './submodule-update.scss',
  templateUrl: './submodule-update.html',
})
export class SubmoduleUpdate {
  private readonly submoduleService = inject(SubmoduleService);
  private readonly router = inject(Router);
  readonly id = input.required({ transform: numberAttribute });

  protected readonly subModule = rxResource({
    params: () => this.id(),
    stream: ({ params }) => this.submoduleService.getIncludeCodelabs(params),
  });

  protected readonly model = linkedSignal<UpdateSubmoduleRequest>(() => ({
    newName: this.subModule.hasValue() ? this.subModule.value().name : '',
  }));

  protected readonly updateForm = form(
    this.model,
    (request) => {
      required(request.newName, { message: 'You must enter a valid name.' });
      validate(request.newName, ({ value }) =>
        value().trim().length === 0 && value().length > 0
          ? { kind: 'blank', message: 'The name cannot be only spaces.' }
          : undefined,
      );
    },
    {
      submission: {
        action: async (f) => {
          console.log('id =', this.id(), typeof this.id());
          try {
            await firstValueFrom(this.submoduleService.updateSubmodule(this.id(), f().value()));
            await this.router.navigate(['/submodules', this.id()]);
            return undefined;
          } catch {
            return { kind: 'serverError', message: 'The changes could not be saved.' };
          }
        },
      },
    },
  );

  protected cancel() {
    this.router.navigate(['/submodules', this.id()]);
  }
}
