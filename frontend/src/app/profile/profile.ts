import { Component, inject, resource } from '@angular/core';
import { UserService } from '../service/user-service';
import { firstValueFrom } from 'rxjs';
import { LoadingSpinner } from '../loading-spinner/loading-spinner';
import { RouterLink } from '@angular/router';
@Component({
  imports: [LoadingSpinner, RouterLink],
  selector: 'app-profile',
  styleUrl: './profile.scss',
  templateUrl: './profile.html',
})
export class Profile {
  userService = inject(UserService);
  userInfo = resource({
    loader: () => firstValueFrom(this.userService.getUserInfo()),
  });
}
