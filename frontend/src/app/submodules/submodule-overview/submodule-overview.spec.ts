import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { SubmoduleOverview } from './submodule-overview';

describe('SubmoduleOverview', () => {
  let component: SubmoduleOverview;
  let fixture: ComponentFixture<SubmoduleOverview>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SubmoduleOverview],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    }).compileComponents();

    fixture = TestBed.createComponent(SubmoduleOverview);
    component = fixture.componentInstance;
    fixture.componentRef.setInput('submoduleId', 1);
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
