import { Component, resource, input, inject } from '@angular/core';
import { LoadingSpinner } from '../loading-spinner/loading-spinner';
import { CoachDetails } from '../model/CoachDetails';import { UserService } from '../service/user-service';
import { firstValueFrom } from 'rxjs';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-coach-profile-details',
  imports: [LoadingSpinner, RouterLink],
  templateUrl: './coach-details.html',
})
export class CoachProfileDetails {
  private userService = inject(UserService);
  id = input<number | null>(null);

  protected readonly coach = resource<CoachDetails, { id: number | null }>({
    params: () => ({ id: this.id() }),
    loader: ({ params }) => firstValueFrom(this.userService.getCoach(params.id)),
  });
}
