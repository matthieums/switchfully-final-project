import { ComponentFixture, TestBed } from '@angular/core/testing';
import { SwitchClass } from './switch-class';

describe('SwitchClass', () => {
  let component: SwitchClass;
  let fixture: ComponentFixture<SwitchClass>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SwitchClass],
    }).compileComponents();

    fixture = TestBed.createComponent(SwitchClass);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
