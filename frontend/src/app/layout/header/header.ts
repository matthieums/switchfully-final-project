import {Component, inject} from '@angular/core';
import { AuthService } from '../../auth.service/auth.service';
import { RouterLink } from '@angular/router';

@Component({
  imports: [RouterLink],
  selector: 'app-header',
  styleUrl: './header.scss',
  templateUrl: './header.html',
})
export class Header {
  auth = inject(AuthService);
  protected readonly username = this.auth.username;
}
