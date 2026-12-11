import { Component, input } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { Profile } from './profile';
import { AuthService } from '../auth.service/auth.service';
import { StudentProfileDetails } from '../student-details/student-details';
import { CoachProfileDetails } from '../coach-details/coach-details';

@Component({ selector: 'app-student-profile-details', template: '' })
class StudentStub {
  id = input<number | null>(null);
}

@Component({ selector: 'app-coach-profile-details', template: '' })
class CoachStub {
  id = input<number | null>(null);
}

describe('Profile', () => {
  let fixture: ComponentFixture<Profile>;

  async function setup(isCoach: boolean, inputs: { role?: 'student' | 'coach'; id?: string } = {}) {
    await TestBed.configureTestingModule({
      imports: [Profile],
      providers: [{ provide: AuthService, useValue: { isCoach } }],
    })
      .overrideComponent(Profile, {
        remove: { imports: [StudentProfileDetails, CoachProfileDetails] },
        add: { imports: [StudentStub, CoachStub] },
      })
      .compileComponents();

    fixture = TestBed.createComponent(Profile);
    for (const [name, value] of Object.entries(inputs)) {
      fixture.componentRef.setInput(name, value);
    }
    fixture.detectChanges();
    await fixture.whenStable();
  }

  const student = () => fixture.debugElement.query(By.directive(StudentStub));
  const coach = () => fixture.debugElement.query(By.directive(CoachStub));

  it('should create', async () => {
    await setup(false);
    expect(fixture.componentInstance).toBeTruthy();
  });

  describe('my own profile (no route inputs)', () => {
    it('shows the student details for a student', async () => {
      await setup(false);

      expect(student()).not.toBeNull();
      expect(coach()).toBeNull();
    });

    it('shows the coach details for a coach', async () => {
      await setup(true);

      expect(coach()).not.toBeNull();
      expect(student()).toBeNull();
    });

    it('passes a null id, which means "me"', async () => {
      await setup(false);

      expect(student().componentInstance.id()).toBeNull();
    });
  });

  describe("someone else's profile (route inputs)", () => {
    it('shows the coach details when role is coach, even for a student viewer', async () => {
      await setup(false, { role: 'coach', id: '10' });

      expect(coach()).not.toBeNull();
      expect(student()).toBeNull();
    });

    it('shows the student details when role is student, even for a coach viewer', async () => {
      await setup(true, { role: 'student', id: '7' });

      expect(student()).not.toBeNull();
      expect(coach()).toBeNull();
    });

    it('converts the id to a number', async () => {
      await setup(true, { role: 'student', id: '7' });

      expect(student().componentInstance.id()).toBe(7);
    });

    it('passes the coach id to the coach details', async () => {
      await setup(false, { role: 'coach', id: '10' });

      expect(coach().componentInstance.id()).toBe(10);
    });
  });

  describe('invalid id', () => {
    it('currently passes NaN to the child for a non-numeric id', async () => {
      await setup(false, { role: 'student', id: 'abc' });

      expect(student().componentInstance.id()).toBeNaN();
    });
  });
});
