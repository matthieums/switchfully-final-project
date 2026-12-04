import { ComponentFixture, TestBed } from '@angular/core/testing';
import { SubmoduleOverview } from './submodule-overview';

describe('SubmoduleOverview', () => {
  let component: SubmoduleOverview;
  let fixture: ComponentFixture<SubmoduleOverview>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SubmoduleOverview]
    })
      .compileComponents();

    fixture = TestBed.createComponent(SubmoduleOverview);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
