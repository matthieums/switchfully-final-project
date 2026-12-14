import { ComponentFixture, TestBed } from '@angular/core/testing';
import { CodelabCommentModal } from './codelab-comment-modal';

describe('CodelabCommentModal', () => {
  let component: CodelabCommentModal;
  let fixture: ComponentFixture<CodelabCommentModal>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CodelabCommentModal],
    }).compileComponents();

    fixture = TestBed.createComponent(CodelabCommentModal);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
