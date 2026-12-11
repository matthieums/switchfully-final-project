import { Component, inject, input, signal, output } from '@angular/core';
import { SubmoduleService } from '../../service/submoduleService';
import { CreateSubmoduleRequest, CreateSubmoduleResponse } from '../submodule.model';
import { Router, RouterLink } from '@angular/router';
import { form, FormField, FormRoot, required, validate } from '@angular/forms/signals';
import { firstValueFrom } from 'rxjs';

@Component({
  imports: [FormField, FormRoot, RouterLink ],
  selector: 'app-submodule-create',
  styleUrl: './submodule-create.scss',
  templateUrl: './submodule-create.html',
})
export class SubmoduleCreate {
  private submoduleService = inject(SubmoduleService);
  private router = inject(Router);
  newSubmodule = signal<CreateSubmoduleRequest>({ name: '' });

  readonly moduleId = input<string>(); // Not required because the module can also be created without a parent

  submoduleForm = form(
    this.newSubmodule,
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
          const request = { name: f().value().name.trim() };
          const moduleId = this.moduleId();
          try {
            const created = await firstValueFrom(
              moduleId
                ? this.submoduleService.createForModule(moduleId, request)
                : this.submoduleService.create(request),
            );
            await this.router.navigate(['/submodules', created.subModuleId]);
            return undefined;
          } catch {
            return { kind: 'serverError', message: 'The form could not be submitted' };
          }
        },
      },
    },
  );
}
