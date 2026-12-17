import { Component, inject, input, signal } from '@angular/core';
import { SubmoduleService } from '../../service/submoduleService';
import { CreateSubmoduleRequest } from '../submodule.model';
import { Router, RouterLink } from '@angular/router';
import { form, FormField, FormRoot, required, validate } from '@angular/forms/signals';
import { firstValueFrom } from 'rxjs';
import { optionalNumber } from '../../shared/route-params';
import { Location } from '@angular/common';

@Component({
  imports: [FormField, FormRoot, RouterLink],
  selector: 'app-submodule-create',
  styleUrl: './submodule-create.scss',
  templateUrl: './submodule-create.html',
})
export class SubmoduleCreate {
  private submoduleService = inject(SubmoduleService);
  private router = inject(Router);
  private location = inject(Location);
  readonly moduleId = input(undefined, { transform: optionalNumber });

  newSubmodule = signal<CreateSubmoduleRequest>({ name: '' });

  protected cancel(): void {
    this.location.back();
  }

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

          let created;
          try {
            created = await firstValueFrom(
              moduleId !== undefined
                ? this.submoduleService.createForModule(moduleId, request)
                : this.submoduleService.create(request),
            );
          } catch {
            return { kind: 'serverError', message: 'The form could not be submitted.' };
          }
          console.log(created.subModuleId);
          // open the new submodule, keeping ?courseId=…&moduleId=… if present
          await this.router.navigate(['/submodules', created.subModuleId], {
            queryParamsHandling: 'preserve',
          });
          return undefined;
        },
      },
    },
  );
}
