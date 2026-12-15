import { Component, inject, input, output, resource, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { firstValueFrom } from 'rxjs';
import { Modal } from '../dashboard/dashboard-modal/dashboard-modal';
import { CodelabService } from '../service/codelabService';
import { ToastService } from '../service/toastService';
import { CodelabSummary } from '../model/CourseDetails';

@Component({
  selector: 'app-codelab-comment-modal',
  imports: [Modal, DatePipe],
  templateUrl: './codelab-comment-modal.html',
})
export class CodelabCommentModal {
  private readonly codelabService = inject(CodelabService);
  private readonly toastService = inject(ToastService);

  readonly codelab = input.required<CodelabSummary>();
  readonly closed = output<void>();

  protected readonly draft = signal('');
  protected readonly isPosting = signal(false);

  protected readonly comments = resource({
    params: () => this.codelab().id,
    loader: ({ params: id }) => firstValueFrom(this.codelabService.getComments(id)),
  });

  protected submit(): void {
    const text = this.draft().trim();
    if (!text || this.isPosting()) return;

    this.isPosting.set(true);
    this.codelabService.createComment(this.codelab().id, { message: text }).subscribe({
      next: (created) => {
        this.comments.value.update((list) => [...(list ?? []), created]);
        this.draft.set('');
        this.isPosting.set(false);
        this.toastService.success('Comment added successfully.');
      },
      error: (err) => {
        console.error('Failed to post comment', err);
        this.isPosting.set(false);
        this.toastService.error('Something went wrong while saving the comment.');
      },
    });
  }
}
