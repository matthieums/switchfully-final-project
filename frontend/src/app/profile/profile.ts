import { Component, inject, resource, computed, input } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { StudentProfileDetails } from '../student-details/student-details';
import { CoachProfileDetails } from '../coach-details/coach-details';
import { AuthService } from '../auth.service/auth.service';
import { signal } from '@angular/core';
import { CodelabSummary } from '../model/CourseDetails';

@Component({
  imports: [StudentProfileDetails, CoachProfileDetails],
  selector: 'app-profile',
  styleUrl: './profile.scss',
  templateUrl: './profile.html',
})
export class Profile {
  private auth = inject(AuthService);

  role = input<'student' | 'coach'>();
  id = input<string>();

  protected readonly kind = computed(
    () => this.role() ?? (this.auth.isCoach ? 'coach' : 'student'),
  );
  protected readonly userId = computed(() => {
    const raw = this.id();
    return raw === undefined ? null : Number(raw);
  });
}
