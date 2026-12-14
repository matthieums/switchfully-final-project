import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { SubmoduleCreate } from './submodule-create';

describe('SubmoduleCreate', () => {
  let component: SubmoduleCreate;
  let fixture: ComponentFixture<SubmoduleCreate>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SubmoduleCreate],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    }).compileComponents();

    fixture = TestBed.createComponent(SubmoduleCreate);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
