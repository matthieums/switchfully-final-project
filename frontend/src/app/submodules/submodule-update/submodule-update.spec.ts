import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { SubmoduleUpdate } from './submodule-update';

describe('SubmoduleUpdate', () => {
  let component: SubmoduleUpdate;
  let fixture: ComponentFixture<SubmoduleUpdate>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SubmoduleUpdate],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    }).compileComponents();

    fixture = TestBed.createComponent(SubmoduleUpdate);
    component = fixture.componentInstance;
    fixture.componentRef.setInput('id', 1);
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
