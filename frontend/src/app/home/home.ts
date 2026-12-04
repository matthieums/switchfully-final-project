import { Component, inject } from '@angular/core';
import { AuthService } from '../auth.service/auth.service';

@Component({
  imports: [],
  selector: 'app-home',
  styleUrl: './home.scss',
  templateUrl: './home.html',
})
export class Home {
  auth = inject(AuthService);
}
