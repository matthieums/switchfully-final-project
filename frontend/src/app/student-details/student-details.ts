import { Component, resource, input, inject } from '@angular/core';
import { LoadingSpinner } from '../loading-spinner/loading-spinner';
import { firstValueFrom } from 'rxjs';
import { StudentDetails } from '../model/StudentDetails';
import { UserService } from '../service/user-service';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-student-profile-details',
  imports: [LoadingSpinner, RouterLink],
  templateUrl: './student-details.html',
})
export class StudentProfileDetails {
  private userService = inject(UserService);
  id = input<number | null>(null);

  protected readonly student = resource<StudentDetails, { id: number | null }>({
    params: () => ({ id: this.id() }),
    loader: ({ params }) => firstValueFrom(this.userService.getStudent(params.id)),
  });
}
