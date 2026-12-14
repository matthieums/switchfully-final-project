import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of, Subject, throwError } from 'rxjs';
import { vi, type Mock } from 'vitest';
import { CodelabCommentModal } from './codelab-comment-modal';
import { CodelabService, LmsCodelabCommentResponse } from '../service/codelabService';
import { ToastService } from '../service/toastService';

describe('CodelabCommentModal', () => {
  let fixture: ComponentFixture<CodelabCommentModal>;
  let serviceMock: { getComments: Mock; createComment: Mock };
  let toastMock: { success: Mock; error: Mock };

  const el = () => fixture.nativeElement as HTMLElement;

  const existing = [
    { id: 1, comment: 'First comment', createdAt: '2026-12-14T09:00:00Z' },
    { id: 2, comment: 'Second comment', createdAt: '2026-12-14T09:30:00Z' },
  ] as LmsCodelabCommentResponse[];

  const created = {
    id: 3,
    comment: 'New comment',
    createdAt: '2026-12-14T10:00:00Z',
  } as LmsCodelabCommentResponse;

  async function setup(options: { comments?: unknown; createResult?: unknown } = {}) {
    const { comments = of(existing), createResult = of(created) } = options;
    serviceMock = {
      getComments: vi.fn().mockReturnValue(comments),
      createComment: vi.fn().mockReturnValue(createResult),
    };
    toastMock = { success: vi.fn(), error: vi.fn() };

    await TestBed.configureTestingModule({
      imports: [CodelabCommentModal],
      providers: [
        { provide: CodelabService, useValue: serviceMock },
        { provide: ToastService, useValue: toastMock },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(CodelabCommentModal);
    fixture.componentRef.setInput('codelab', { id: 42, name: 'Hello World' });
  }

  async function settle() {
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();
  }

  const input = () => el().querySelector<HTMLInputElement>('.input-group input')!;
  const postButton = () => el().querySelector<HTMLButtonElement>('.input-group button')!;
  const commentTexts = () =>
    Array.from(el().querySelectorAll('.modal-body .border p')).map((p) => p.textContent?.trim());

  async function typeComment(value: string) {
    input().value = value;
    input().dispatchEvent(new Event('input'));
    await settle();
  }

  async function post() {
    postButton().click();
    await settle();
  }

  async function pressEnter() {
    input().dispatchEvent(new KeyboardEvent('keyup', { key: 'Enter' }));
    await settle();
  }

  describe('loading', () => {
    it('loads the comments of the given codelab', async () => {
      await setup();
      await settle();

      expect(serviceMock.getComments).toHaveBeenCalledWith(42);
    });

    it('shows the codelab name in the title', async () => {
      await setup();
      await settle();

      expect(el().querySelector('.modal-title')?.textContent).toContain('Hello World');
    });

    it('shows a spinner while loading', async () => {
      await setup({ comments: new Subject() });
      fixture.detectChanges();
      await Promise.resolve();
      fixture.detectChanges();

      expect(el().querySelector('.spinner-border')).not.toBeNull();
      expect(el().textContent).toContain('Loading comments');
      expect(commentTexts()).toEqual([]);
    });

    it('shows an error when loading fails', async () => {
      await setup({ comments: throwError(() => new Error('boom')) });
      await settle();

      expect(el().querySelector('.alert-danger')?.textContent).toContain(
        'Unable to load the comments.',
      );
    });

    it('reloads when the codelab changes', async () => {
      await setup();
      await settle();

      fixture.componentRef.setInput('codelab', { id: 43, name: 'Primitive types' });
      await settle();

      expect(serviceMock.getComments).toHaveBeenLastCalledWith(43);
      expect(el().querySelector('.modal-title')?.textContent).toContain('Primitive types');
    });
  });

  describe('list', () => {
    it('shows the existing comments in order', async () => {
      await setup();
      await settle();

      expect(commentTexts()).toEqual(['First comment', 'Second comment']);
    });

    it('shows the creation date of each comment', async () => {
      await setup();
      await settle();

      const dates = el().querySelectorAll('.modal-body .border small');
      expect(dates.length).toBe(2);
      expect(dates[0].textContent?.trim()).not.toBe('');
    });

    it('shows an empty message when there are no comments', async () => {
      await setup({ comments: of([]) });
      await settle();

      expect(el().textContent).toContain('No comments yet. Be the first to add one!');
      expect(commentTexts()).toEqual([]);
    });
  });

  describe('posting', () => {
    it('disables the post button while the input is empty or blank', async () => {
      await setup();
      await settle();

      expect(postButton().disabled).toBe(true);

      await typeComment('   ');
      expect(postButton().disabled).toBe(true);

      await typeComment('Hello');
      expect(postButton().disabled).toBe(false);
    });

    it('creates the comment with the trimmed text for the right codelab', async () => {
      await setup();
      await settle();

      await typeComment('  New comment  ');
      await post();

      expect(serviceMock.createComment).toHaveBeenCalledWith(42, { message: 'New comment' });
    });

    it('appends the new comment, clears the input and shows a success toast', async () => {
      await setup();
      await settle();

      await typeComment('New comment');
      await post();

      expect(commentTexts()).toEqual(['First comment', 'Second comment', 'New comment']);
      expect(input().value).toBe('');
      expect(postButton().disabled).toBe(true);
      expect(toastMock.success).toHaveBeenCalledWith('Comment added successfully.');
    });

    it('replaces the empty message with the first comment', async () => {
      await setup({ comments: of([]) });
      await settle();

      await typeComment('New comment');
      await post();

      expect(el().textContent).not.toContain('No comments yet.');
      expect(commentTexts()).toEqual(['New comment']);
    });

    it('submits on Enter', async () => {
      await setup();
      await settle();

      await typeComment('New comment');
      await pressEnter();

      expect(serviceMock.createComment).toHaveBeenCalledTimes(1);
      expect(commentTexts()).toContain('New comment');
    });

    it('does not post a blank comment on Enter', async () => {
      await setup();
      await settle();

      await typeComment('   ');
      await pressEnter();

      expect(serviceMock.createComment).not.toHaveBeenCalled();
    });

    it('shows a spinner and ignores a second submit while posting', async () => {
      const pending = new Subject<LmsCodelabCommentResponse>();
      await setup({ createResult: pending });
      await settle();

      await typeComment('New comment');
      await post();

      expect(postButton().disabled).toBe(true);
      expect(postButton().querySelector('.spinner-border')).not.toBeNull();

      await pressEnter();
      expect(serviceMock.createComment).toHaveBeenCalledTimes(1);

      pending.next(created);
      pending.complete();
      await settle();

      expect(commentTexts()).toContain('New comment');
      expect(postButton().textContent?.trim()).toBe('Post');
    });

    it('keeps the text and shows an error toast when posting fails', async () => {
      vi.spyOn(console, 'error').mockImplementation(() => {});
      await setup({ createResult: throwError(() => new Error('boom')) });
      await settle();

      await typeComment('New comment');
      await post();

      expect(toastMock.error).toHaveBeenCalledWith(
        'Something went wrong while saving the comment.',
      );
      expect(toastMock.success).not.toHaveBeenCalled();
      expect(input().value).toBe('New comment');
      expect(commentTexts()).toEqual(['First comment', 'Second comment']);
      expect(postButton().disabled).toBe(false);
    });
  });

  describe('closing', () => {
    it('emits closed when the close button is clicked', async () => {
      await setup();
      await settle();
      const closed = vi.fn();
      fixture.componentInstance.closed.subscribe(closed);

      el().querySelector<HTMLButtonElement>('.btn-close')!.click();

      expect(closed).toHaveBeenCalledTimes(1);
    });
  });
});
