import { Component, inject, input, signal, output } from '@angular/core';
import { SubmoduleService } from '../../service/submoduleService';
import { UpdateSubmoduleResponse, UpdateSubmoduleRequest } from '../submodule.model';

import {
  ReactiveFormsModule,
  FormGroup,
  FormControl,
  Validators,
  FormsModule,
} from '@angular/forms';

@Component({
  imports: [ReactiveFormsModule, FormsModule],
  selector: 'app-submodule-update',
  styleUrl: './submodule-update.scss',
  templateUrl: './submodule-update.html',
})
export class SubmoduleUpdate {
  private submoduleService = inject(SubmoduleService);

  isSaving = signal(false);
  successMessage = signal('');
  errorMessage = signal('');

  submoduleUpdated = output<UpdateSubmoduleResponse>();

  submoduleId = input.required<number>();
  currentName = input.required<string>();

  showForm = signal(false);

  updateForm = new FormGroup({
    newName: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.maxLength(100), Validators.pattern(/\S/)],
    }),
  });

  startEditing(): void {
    this.successMessage.set('');
    this.errorMessage.set('');
    this.updateForm.controls.newName.setValue(this.currentName());
    this.showForm.set(true);
  }

  cancelEditing(): void {
    this.updateForm.reset();
    this.errorMessage.set('');
    this.showForm.set(false);
  }

  updateSubmodule(): void {
    if (
      this.updateForm.invalid ||
      this.isSaving() ||
      this.updateForm.controls.newName.value === this.currentName()
    ) {
      return;
    }

    this.isSaving.set(true);
    this.successMessage.set('');
    this.errorMessage.set('');

    const request: UpdateSubmoduleRequest = {
      newName: this.updateForm.controls.newName.value,
    };

    this.submoduleService.updateSubmodule(this.submoduleId(), request).subscribe({
      next: (response) => {
        this.successMessage.set(`${response.oldName} was renamed to ${response.updatedName}.`);

        this.isSaving.set(false);
        this.showForm.set(false);
        this.submoduleUpdated.emit(response);
      },
      error: () => {
        this.errorMessage.set('Could not update submodule.');
        this.isSaving.set(false);
      },
    });
  }
}
