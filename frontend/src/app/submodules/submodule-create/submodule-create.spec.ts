import { ComponentFixture, TestBed } from '@angular/core/testing';
import { SubmoduleCreate } from './submodule-create';

describe('SubmoduleCreate', () => {
  let component: SubmoduleCreate;
  let fixture: ComponentFixture<SubmoduleCreate>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SubmoduleCreate]
    })
      .compileComponents();

    fixture = TestBed.createComponent(SubmoduleCreate);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
