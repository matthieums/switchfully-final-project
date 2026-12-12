import { Component, inject, input, numberAttribute, linkedSignal, computed } from '@angular/core';
import { form, FormField, FormRoot, required, validate } from '@angular/forms/signals';
import { Router } from '@angular/router';
import { ModuleService } from '../../service/module-service';
import { rxResource } from '@angular/core/rxjs-interop';
import { firstValueFrom } from 'rxjs';
import { ModuleRequest } from '../module.model';
import { optionalNumber } from '../../shared/route-params';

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
  readonly courseId = input(undefined, { transform: optionalNumber });

  protected readonly module = rxResource({
    params: () => this.moduleId(),
    stream: ({ params }) => this.moduleService.getIncludeSubModules(params),
  });

  protected readonly model = linkedSignal<ModuleRequest>(() => ({
    name: this.module.hasValue() ? this.module.value().name : '',
  }));

  protected readonly basePath = computed(() => {
    const cId = this.courseId();
    return cId !== undefined
      ? ['/courses', cId, 'modules', this.moduleId()]
      : ['/modules', this.moduleId()];
  });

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
            await firstValueFrom(this.moduleService.update(this.moduleId(), f().value()));
            await this.router.navigate(this.basePath());
            return undefined;
          } catch {
            return { kind: 'serverError', message: 'The changes could not be saved.' };
          }
        },
      },
    },
  );

  protected cancel() {
    this.router.navigate(this.basePath());
  }
}
