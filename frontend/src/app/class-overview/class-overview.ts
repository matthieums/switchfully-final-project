import { Component, resource, input, computed, inject } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { ClassDetails } from '../model/ClassDetails';
import { HttpErrorResponse } from '@angular/common/http';
import { ClassService } from '../service/classService';
import { LoadingSpinner } from '../loading-spinner/loading-spinner';
import { AuthService } from '../auth.service/auth.service';
import { RouterLink } from '@angular/router';
@Component({
  imports: [LoadingSpinner, RouterLink],
  selector: 'app-class-overview',
  styleUrl: './class-overview.scss',
  templateUrl: './class-overview.html',
})
export class ClassOverview {
  classService = inject(ClassService);
  auth = inject(AuthService);
  id = input.required<number>();

  classInfo = resource<ClassDetails, number>({
    params: () => this.id(),
    loader: ({ params }) => {
      console.log('Resource loader triggered:', params);
      return firstValueFrom(this.classService.get(params));
    },
  });

  protected readonly errorMessage = computed(() => {
    const err = this.classInfo.error();
    if (!err) return null;
    switch ((err as HttpErrorResponse).status) {
      case 403:
        return 'You are not allowed to view this class.';
      case 404:
        return 'This class does not exist.';
      case 401:
        return 'Please log in again.';
      default:
        return 'Something went wrong. Please try again.';
    }
  });
}
