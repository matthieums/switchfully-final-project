import { ComponentFixture, TestBed } from '@angular/core/testing';
import { CodelabDetail } from './codelab-detail';

describe('CodelabDetail', () => {
  let component: CodelabDetail;
  let fixture: ComponentFixture<CodelabDetail>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CodelabDetail],
    }).compileComponents();

    fixture = TestBed.createComponent(CodelabDetail);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
