import { Component } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Dashboard } from './dashboard';
import { ClassView } from '../class-view/class-view';
import { CourseView } from '../course-view/course-view';

@Component({ selector: 'app-class-view', template: '<p>class stub</p>' })
class ClassViewStub {}

@Component({ selector: 'app-course-view', template: '<p>course stub</p>' })
class CourseViewStub {}

describe('Dashboard', () => {
  let fixture: ComponentFixture<Dashboard>;

  const el = () => fixture.nativeElement as HTMLElement;
  const tabs = () => Array.from(el().querySelectorAll<HTMLButtonElement>('button[role="tab"]'));
  const tab = (label: string) => tabs().find((t) => t.textContent?.trim() === label)!;

  async function click(button: HTMLButtonElement) {
    button.click();
    await fixture.whenStable();
    fixture.detectChanges();
  }

  beforeEach(async () => {
    await TestBed.configureTestingModule({ imports: [Dashboard] })
      .overrideComponent(Dashboard, {
        remove: { imports: [ClassView, CourseView] },
        add: { imports: [ClassViewStub, CourseViewStub] },
      })
      .compileComponents();

    fixture = TestBed.createComponent(Dashboard);
    fixture.detectChanges();
    await fixture.whenStable();
  });

  it('renders the two tabs', () => {
    expect(tabs().map((t) => t.textContent?.trim())).toEqual(['Classes', 'Courses']);
  });

  it('shows the classes tab by default', () => {
    expect(el().querySelector('app-class-view')).not.toBeNull();
    expect(el().querySelector('app-course-view')).toBeNull();
    expect(tab('Classes').classList).toContain('active');
    expect(tab('Courses').classList).not.toContain('active');
  });

  it('marks the active tab for assistive technology', () => {
    expect(tab('Classes').getAttribute('aria-selected')).toBe('true');
    expect(tab('Courses').getAttribute('aria-selected')).toBe('false');
  });

  it('switches to the courses view when Courses is clicked', async () => {
    await click(tab('Courses'));

    expect(el().querySelector('app-course-view')).not.toBeNull();
    expect(el().querySelector('app-class-view')).toBeNull();
    expect(tab('Courses').classList).toContain('active');
    expect(tab('Classes').classList).not.toContain('active');
    expect(tab('Courses').getAttribute('aria-selected')).toBe('true');
  });

  it('switches back to the classes view', async () => {
    await click(tab('Courses'));
    await click(tab('Classes'));

    expect(el().querySelector('app-class-view')).not.toBeNull();
    expect(el().querySelector('app-course-view')).toBeNull();
  });

  it('keeps the same view when the active tab is clicked again', async () => {
    await click(tab('Classes'));

    expect(el().querySelector('app-class-view')).not.toBeNull();
    expect(tab('Classes').classList).toContain('active');
  });
});
