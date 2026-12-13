import { Component, inject, input, numberAttribute, linkedSignal } from '@angular/core';
import { form, FormField, FormRoot, required, validate } from '@angular/forms/signals';
import { Router } from '@angular/router';
import { ModuleService } from '../../service/module-service';
import { rxResource } from '@angular/core/rxjs-interop';
import { firstValueFrom } from 'rxjs';
import { ModuleRequest } from '../module.model';

@Component({
  imports: [FormField, FormRoot],
  selector: 'app-edit-module',
  styleUrl: './edit-module.scss',
  templateUrl: './edit-module.html',
})
export class EditModule {
  private readonly moduleService = inject(ModuleService);
  private readonly router = inject(Router);
  readonly moduleId = input.required({ transform: numberAttribute });

  protected readonly module = rxResource({
    params: () => this.moduleId(),
    stream: ({ params }) => this.moduleService.getIncludeSubModules(params),
  });

  protected readonly model = linkedSignal<ModuleRequest>(() => ({
    name: this.module.hasValue() ? this.module.value().name : '',
  }));

  protected readonly moduleForm = form(
    this.model,
    (request) => {
      required(request.name, { message: 'You must enter a valid name.' });
      validate(request.name, ({ value }) =>
        value().trim().length === 0 && value().length > 0
          ? { kind: 'blank', message: 'The name cannot be only spaces.' }
          : undefined,
      );
    },
    {
      submission: {
        action: async (f) => {
          try {
            await firstValueFrom(
              this.moduleService.update(this.moduleId(), { name: f().value().name.trim() }),
            );
          } catch {
            return { kind: 'serverError', message: 'The changes could not be saved.' };
          }
          await this.backToModule();
          return undefined;
        },
      },
    },
  );

  protected cancel() {
    this.backToModule();
  }

  // back to the module page, keeping ?courseId=… if it was there
  private backToModule() {
    return this.router.navigate(['/modules', this.moduleId()], { queryParamsHandling: 'preserve' });
  }
}
