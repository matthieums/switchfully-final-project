import { Component, inject, input, signal, output } from '@angular/core';
import { SubmoduleService } from '../../service/submoduleService';
import { ReactiveFormsModule, FormGroup, FormControl, Validators } from '@angular/forms';
import { CreateSubmoduleRequest, CreateSubmoduleResponse } from '../submodule.model';

@Component({
  imports: [ReactiveFormsModule],
  selector: 'app-submodule-create',
  styleUrl: './submodule-create.scss',
  templateUrl: './submodule-create.html',
})
export class SubmoduleCreate {
  private submoduleService = inject(SubmoduleService);

  moduleId = input.required<number>();

  submoduleCreated = output<CreateSubmoduleResponse>();

  showForm = signal(false);

  createForm = new FormGroup({
    name: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.maxLength(100), Validators.pattern(/\S/)],
    }),
  });

  createSubmodule(): void {
    if (this.createForm.invalid) {
      return;
    }

    const request: CreateSubmoduleRequest = {
      name: this.createForm.controls.name.value,
    };

    this.isSaving.set(true);
    this.successMessage.set('');
    this.errorMessage.set('');

    this.submoduleService.createSubmodule(this.moduleId(), request).subscribe({
      next: (response) => {
        this.successMessage.set(`${response.name} was successfully created.`);
        this.createForm.reset();
        this.isSaving.set(false);
        this.showForm.set(false);
        this.submoduleCreated.emit(response);
      },

      error: () => {
        this.errorMessage.set('Could not create submodule');
        this.isSaving.set(false);
      },
    });
  }

  toggleForm(): void {
    this.showForm.set(!this.showForm());
  }

  isSaving = signal(false);
  successMessage = signal('');
  errorMessage = signal('');
}
