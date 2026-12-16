import { Component, signal, inject, input } from '@angular/core';
import { Location } from '@angular/common';
import { Router } from '@angular/router';
import { required, maxLength, form, FormField, FormRoot } from '@angular/forms/signals';
import { firstValueFrom } from 'rxjs';
import { CodelabService } from '../service/codelabService';
import { ToastService } from '../service/toastService';
import { optionalNumber } from '../shared/route-params';

@Component({
  imports: [FormField, FormRoot],
  selector: 'app-codelab-form',
  styleUrl: './codelab-form.scss',
  templateUrl: './codelab-form.html',
})
export class CodelabForm {
  private codelabService = inject(CodelabService);
  private toastService = inject(ToastService);
  private router = inject(Router);
  private location = inject(Location);

  readonly submoduleId = input(undefined, { transform: optionalNumber });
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
          const subId = this.submoduleId();

          try {
            const created = await firstValueFrom(
              this.codelabService.create({ name: formValue.name }),
            );
            if (subId) {
              await firstValueFrom(
                this.codelabService.update(created.id, {
                  name: created.name,
                  subModuleIds: [subId],
                }),
              );
            }
            this.toastService.success('Codelab created successfully.');
            await this.router.navigate(['/codelabs', created.id], {
              queryParamsHandling: 'preserve',
            });
          } catch (error) {
            this.toastService.error('Something went wrong while creating the codelab.');
          }
        },
      },
    },
  );

  protected cancel(): void {
    this.location.back();
  }
}
