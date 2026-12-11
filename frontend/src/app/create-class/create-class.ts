import { Component, signal, inject } from '@angular/core';
import { required, form, FormField, FormRoot } from '@angular/forms/signals';
import { ClassService, ClassCreateRequest } from '../service/classService';
import { firstValueFrom } from 'rxjs';
import { AuthService } from '../auth.service/auth.service';
import { Router } from '@angular/router';

@Component({
  imports: [FormField, FormRoot],
  selector: 'app-create-class',
  styleUrl: './create-class.scss',
  templateUrl: './create-class.html',
})
export class CreateClass {
  private classService = inject(ClassService);
  private title = 'Create a class';
  protected readonly newClass = signal<ClassCreateRequest>({ name: '', courseId: null });
  private router = inject(Router);
  protected readonly submitError = signal<string | null>(null);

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
              await this.router.navigate(['/class', created.id]);
            } catch {
              this.submitError.set('Could not create the class. Please try again.');
            }
          },
      },
    },
  );
}
