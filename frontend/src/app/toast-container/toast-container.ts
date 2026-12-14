import { Component, inject } from '@angular/core';
import { ToastService } from '../service/toastService';

@Component({
  selector: 'app-toast-container',
  standalone: true,
  templateUrl: './toast-container.html',
})
export class ToastContainer {
  protected toastService = inject(ToastService);
}
