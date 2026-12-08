import { Component, inject, input, signal } from '@angular/core';
import { SubmoduleService } from '../submoduleService';
import { UpdateSubmoduleRequest } from '../submodule.model';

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

  submoduleId = input.required<number>();
  currentName = input.required<string>();

  showForm = signal(false);

  updateForm = new FormGroup({
    newName: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.maxLength(100), Validators.pattern(/\S/)],
    })
  });


  startEditing(): void {
    this.updateForm.controls.newName.setValue(this.currentName());
    this.showForm.set(true);
  }

  cancelEditing(): void {
    this.updateForm.reset();
    this.showForm.set(false);
  }


}
