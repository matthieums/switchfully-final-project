import { Component, input } from '@angular/core';
import { LmsTableOfContentsResponse } from '../progress.model';

@Component({
  selector: 'app-table-of-contents',
  imports: [],
  templateUrl: './table-of-contents.html',
  styleUrl: './table-of-contents.scss',
})
export class TableOfContents {
  toc = input.required<LmsTableOfContentsResponse>();
}
