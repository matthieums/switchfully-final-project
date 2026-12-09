import { ComponentFixture, TestBed } from '@angular/core/testing';
import { CodelabForm } from './codelab-form';

describe('CodelabForm', () => {
  let component: CodelabForm;
  let fixture: ComponentFixture<CodelabForm>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CodelabForm],
    }).compileComponents();

    fixture = TestBed.createComponent(CodelabForm);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
