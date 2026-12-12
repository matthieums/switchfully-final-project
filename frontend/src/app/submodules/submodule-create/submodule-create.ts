import { Component, inject, input, numberAttribute, signal } from '@angular/core';
import { SubmoduleService } from '../../service/submoduleService';
import { CreateSubmoduleRequest } from '../submodule.model';
import { Router, RouterLink } from '@angular/router';
import { form, FormField, FormRoot, required, validate } from '@angular/forms/signals';
import { firstValueFrom } from 'rxjs';
import {optionalNumber} from '../../shared/route-params';

@Component({
  imports: [FormField, FormRoot, RouterLink],
  selector: 'app-submodule-create',
  styleUrl: './submodule-create.scss',
  templateUrl: './submodule-create.html',
})
export class SubmoduleCreate {
  private submoduleService = inject(SubmoduleService);
  private router = inject(Router);
  readonly courseId = input(undefined, {transform: optionalNumber});
  readonly moduleId = input(undefined, {transform: optionalNumber});

  newSubmodule = signal<CreateSubmoduleRequest>({ name: '' });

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
            await this.router.navigate(['/modules', moduleId]);
            return undefined;
          } catch {
            return { kind: 'serverError', message: 'The form could not be submitted' };
          }
        },
      },
    },
  );
}
