import { Component, resource, input, inject } from '@angular/core';
import { LoadingSpinner } from '../loading-spinner/loading-spinner';
import { firstValueFrom } from 'rxjs';
import { StudentDetails } from '../model/StudentDetails';
import { UserService } from '../service/user-service';
import { RouterLink } from '@angular/router';
import { Location } from '@angular/common';

@Component({
  selector: 'app-student-profile-details',
  imports: [LoadingSpinner, RouterLink],
  templateUrl: './student-details.html',
})
export class StudentProfileDetails {
  private userService = inject(UserService);
  private readonly location = inject(Location);

  id = input<number | null>(null);

  /** True when shown inside another view (e.g. the class overview): hides page-level navigation. */
  embedded = input(false);

  protected readonly student = resource<StudentDetails, { id: number | null }>({
    params: () => ({ id: this.id() }),
    loader: ({ params }) => firstValueFrom(this.userService.getStudent(params.id)),
  });

  goBack(): void {
    this.location.back();
  }
}
