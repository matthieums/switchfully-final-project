import { Component, signal } from '@angular/core';
import { Layout } from './layout/layout';
import { ToastContainer } from './toast-container/toast-container';

@Component({
  imports: [Layout, ToastContainer],
  selector: 'app-root',
  styleUrl: './app.scss',
  templateUrl: './app.html',
})
export class App {
  protected readonly title = signal('frontend');
}
