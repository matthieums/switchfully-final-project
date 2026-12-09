import { Component, signal, inject } from '@angular/core';
import { required, form, FormField, FormRoot } from '@angular/forms/signals';
import { firstValueFrom } from 'rxjs';
import { CodelabService, CodelabCreateRequest } from '../service/codelabService';

@Component({
  imports: [FormField, FormRoot],
  selector: 'app-codelab-form',
  styleUrl: './codelab-form.scss',
  templateUrl: './codelab-form.html',
})
export class CodelabForm {
  private codelabService = inject(CodelabService);

  protected readonly codelabModel = signal<CodelabCreateRequest>({ name: '' });

  codelabForm = form(
    this.codelabModel,
    (request) => {
      required(request.name, { message: 'You must enter a valid name.' });
    },
    {
      submission: {
        action: async () => {
          await firstValueFrom(this.codelabService.create(this.codelabModel()));
        },
      },
    },
  );
}
