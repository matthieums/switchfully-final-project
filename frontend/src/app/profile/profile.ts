import { Component, inject, resource, computed, input } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { StudentProfileDetails } from '../student-details/student-details';
import { CoachProfileDetails } from '../coach-details/coach-details';
import { CodelabCommentModal } from '../codelab-comment-modal/codelab-comment-modal';
import { AuthService } from '../auth.service/auth.service';

@Component({
  imports: [StudentProfileDetails, CoachProfileDetails, CodelabCommentModal],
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
