import { Component, inject } from '@angular/core';
import { AuthService } from '../auth.service/auth.service';
import { RouterLink } from '@angular/router';

@Component({
  imports: [RouterLink],
  selector: 'app-home',
  styleUrl: './home.scss',
  templateUrl: './home.html',
})
export class Home {
  auth = inject(AuthService);
}
