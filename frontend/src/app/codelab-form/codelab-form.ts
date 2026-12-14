import { Component, signal, inject } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { required, maxLength, form, FormField, FormRoot } from '@angular/forms/signals';
import { firstValueFrom } from 'rxjs';
import { CodelabService } from '../service/codelabService';
import { ToastService } from '../service/toastService';

@Component({
  imports: [FormField, FormRoot, RouterLink],
  selector: 'app-codelab-form',
  styleUrl: './codelab-form.scss',
  templateUrl: './codelab-form.html',
})
export class CodelabForm {
  private codelabService = inject(CodelabService);
  private toastService = inject(ToastService);
  private router = inject(Router);

  protected readonly codelabModel = signal<{ name: string }>({ name: '' });

  codelabForm = form(
    this.codelabModel,
    (request) => {
      required(request.name, { message: 'You must enter a valid name.' });
      maxLength(request.name, 100, { message: 'Name must be at most 100 characters.' });
    },
    {
      submission: {
        action: async () => {
          const formValue = this.codelabModel();

          try {
            const created = await firstValueFrom(
              this.codelabService.create({ name: formValue.name }),
            );
            this.toastService.success('Codelab created successfully.');
            await this.router.navigate(['/codelab', created.id]);
          } catch (error) {
            this.toastService.error('Something went wrong while creating the codelab.');
          }
        },
      },
    },
  );
}
