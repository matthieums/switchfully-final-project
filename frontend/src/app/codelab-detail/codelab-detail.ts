import { Component, inject, signal, OnInit } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { CodelabService, CodelabDetailResponse } from '../service/codelabService';

@Component({
  selector: 'app-codelab-detail',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './codelab-detail.html',
  styleUrl: './codelab-detail.scss',
})
export class CodelabDetail implements OnInit {
  private route = inject(ActivatedRoute);
  private codelabService = inject(CodelabService);

  protected readonly codelab = signal<CodelabDetailResponse | null>(null);

  async ngOnInit(): Promise<void> {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      const data = await firstValueFrom(this.codelabService.getById(Number(idParam)));
      this.codelab.set(data);
    }
  }
}
