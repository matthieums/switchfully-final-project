import { ComponentFixture, TestBed } from '@angular/core/testing';
import { SubmoduleUpdate } from './submodule-update';

describe('SubmoduleUpdate', () => {
  let component: SubmoduleUpdate;
  let fixture: ComponentFixture<SubmoduleUpdate>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SubmoduleUpdate]
    })
      .compileComponents();

    fixture = TestBed.createComponent(SubmoduleUpdate);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
