import { Component, signal, inject, input } from '@angular/core';
import { required, form, validate, FormField, FormRoot } from '@angular/forms/signals';
import { ModuleService } from '../service/module-service';
import { Router, RouterLink } from '@angular/router';
import { ModuleCreateRequest } from '../modules/module.model';
import { firstValueFrom } from 'rxjs';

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

  readonly courseId = input<string>(); // Not required because the module can also be created without a parent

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
          try {
            const created = await firstValueFrom(
              courseId
                ? this.moduleService.createForCourse(courseId, request)
                : this.moduleService.create(request),
            );
            await this.router.navigate(['/courses', courseId]);
            return undefined;
          } catch {
            return { kind: 'serverError', message: 'The form could not be submitted' };
          }
        },
      },
    },
  );
}
