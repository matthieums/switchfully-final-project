import { Component, signal, inject, input, output } from '@angular/core';
import { required, form, FormField, FormRoot } from '@angular/forms/signals';
import { ClassService, ClassCreateRequest } from '../service/classService';
import { firstValueFrom } from 'rxjs';
import { AuthService } from '../auth.service/auth.service';
import { Router } from '@angular/router';
import { ClassCreatedResponse } from '../service/classService';

@Component({
  imports: [FormField, FormRoot],
  selector: 'app-create-class',
  styleUrl: './create-class.scss',
  templateUrl: './create-class.html',
})
export class CreateClass {
  private classService = inject(ClassService);
  private router = inject(Router);
  protected readonly newClass = signal<ClassCreateRequest>({ name: '', courseId: null });
  private readonly title = 'Create a class';
  protected submitError = signal<string | null>(null);
  redirectAfterCreate = input(true);
  created = output<ClassCreatedResponse>();
  cancelled = output<void>();

  classForm = form(
    this.newClass,
    (request) => {
      required(request.name, { message: 'You must enter a valid name.' });
    },
    {
      submission: {
        action: async () => {
          try {
            const created = await firstValueFrom(this.classService.create(this.newClass()));
            this.newClass.set({ name: '', courseId: null }); // reset for the next use
            this.created.emit(created);
            if (this.redirectAfterCreate()) {
              await this.router.navigate(['/class', created.id]);
            }
          } catch {
            this.submitError.set('Could not create the class. Please try again.');
          }
        },
      },
    },
  );
}
