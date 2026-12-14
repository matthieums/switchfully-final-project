import {
  Component,
  ElementRef,
  afterNextRender,
  output,
  signal,
  viewChild,
  inject,
} from '@angular/core';
import { DatePipe } from '@angular/common';
import { CodelabService, LmsCodelabCommentResponse } from '../service/codelabService';
import {ToastService} from "../service/toastService";

declare var bootstrap: any;

@Component({
  selector: 'app-codelab-comment-modal',
  standalone: true,
  imports: [DatePipe],
  templateUrl: './codelab-comment-modal.html',
})
export class CodelabCommentModal {
  codelabId = signal<number | null>(null);
  confirmed = output<number>();
  private codelabService = inject(CodelabService);
  private toastService = inject(ToastService);

  private modalEl = viewChild<ElementRef<HTMLElement>>('modalElement');
  private modalInstance?: any;

  comments = signal<LmsCodelabCommentResponse[]>([]);
  isLoading = signal<boolean>(false);

  constructor() {
    afterNextRender(() => {
      const el = this.modalEl()?.nativeElement;
      if (el) {
        this.modalInstance = new bootstrap.Modal(el);
      }
    });
  }

  open(id: number): void {
    this.codelabId.set(id);
    this.comments.set([]);
    this.isLoading.set(true);
    this.modalInstance?.show();

    this.codelabService.getComments(id).subscribe({
      next: (data) => {
        this.comments.set(data);
        this.isLoading.set(false);
      },
      error: (err) => {
        console.error('Failed to load comments', err);
        this.isLoading.set(false);
      },
    });
  }

  submitComment(inputEl: HTMLInputElement): void {
    const id = this.codelabId();
    const text = inputEl.value.trim();
    if (id === null || !text) return;

    this.codelabService.createComment(id, { message: text }).subscribe({
      next: (createdComment) => {
        this.comments.update((current) => [...current, createdComment]);
        inputEl.value = ''; // Clear the input after posting
        this.toastService.success('Comment added successfully.');
      },
      error: (err) => {
        this.toastService.error('Something went wrong while saving the comment.');
        console.error('Failed to post comment', err)
      },
    });
  }

  close(): void {
    this.modalInstance?.hide();
  }
}
