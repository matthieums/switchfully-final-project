import { Component, signal, inject, input } from '@angular/core';
import { required, form, validate, FormField, FormRoot } from '@angular/forms/signals';
import { ModuleService } from '../service/module-service';
import { Router, RouterLink } from '@angular/router';
import { ModuleCreateRequest } from '../modules/module.model';
import { firstValueFrom } from 'rxjs';
import { optionalNumber } from '../shared/route-params';
import { Location } from '@angular/common';


@Component({
  imports: [FormField, FormRoot, RouterLink],
  selector: 'app-create-module',
  styleUrl: './create-module.scss',
  templateUrl: './create-module.html',
})
export class CreateModule {
  private moduleService = inject(ModuleService);
  private router = inject(Router);
  protected readonly newModule = signal<ModuleCreateRequest>({ name: '' });
  private location = inject(Location);

  readonly courseId = input(undefined, { transform: optionalNumber });

  protected cancel(): void {
    this.location.back();
  }

  moduleForm = form(
    this.newModule,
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
          const courseId = this.courseId();

          let created;
          try {
            created = await firstValueFrom(
              courseId !== undefined
                ? this.moduleService.createForCourse(courseId, request)
                : this.moduleService.create(request),
            );
          } catch {
            return { kind: 'serverError', message: 'The form could not be submitted.' };
          }

          await this.router.navigate(['/modules', created.id], {
            queryParams: courseId !== undefined ? { courseId } : {},
          });
          return undefined;
        },
      },
    },
  );
}
