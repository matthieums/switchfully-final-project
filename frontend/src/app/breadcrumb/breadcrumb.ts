// breadcrumb.ts
import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';

export interface BreadcrumbItem {
  label: string;
  link?: any[];
  queryParams?: Record<string, any>;
}

@Component({
  selector: 'app-breadcrumb',
  imports: [RouterLink],
  template: `
    <nav aria-label="breadcrumb" class="mb-3">
      <ol class="breadcrumb">
        @for (item of items(); track item.label; let isLast = $last) {
          <li
            class="breadcrumb-item"
            [class.active]="isLast"
            [attr.aria-current]="isLast ? 'page' : null"
          >
            @if (!isLast && item.link) {
              <a [routerLink]="item.link" [queryParams]="item.queryParams">
                {{ item.label }}
              </a>
            } @else {
              {{ item.label }}
            }
          </li>
        }
      </ol>
    </nav>
  `,
})
export class Breadcrumb {
  readonly items = input.required<BreadcrumbItem[]>();
}
