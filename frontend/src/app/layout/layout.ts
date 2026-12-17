import { Component, computed, inject, signal } from '@angular/core';
import { NavigationEnd, Router, RouterLink, RouterOutlet } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { filter } from 'rxjs';
import { Footer } from './footer/footer';
import { Header } from './header/header';
import { AuthService } from '../auth.service/auth.service';


@Component({
  imports: [Header, Footer, RouterOutlet, RouterLink],
  selector: 'app-layout',
  styleUrl: './layout.scss',
  templateUrl: './layout.html',
})
export class Layout {
  private readonly router = inject(Router);
  protected readonly auth = inject(AuthService);

  protected readonly pageTitle = signal('');
  protected readonly currentUrl = signal(this.router.url);

  // Hide sidebar on the public landing page ('/')
  protected readonly showSidebar = computed(() => {
    const path = this.currentUrl().split('?')[0];
    return path !== '' && path !== '/';
  });

  // Highlights the matching sidebar item on both /dashboard?tab=... AND detail routes
  protected readonly activeSection = computed(() => {
    const url = this.currentUrl();
    if (url.startsWith('/dashboard')) {
      const tab = this.router.parseUrl(url).queryParams['tab'];
      return tab ?? 'classes';
    }
    if (url.startsWith('/class') || url.startsWith('/create-class')) return 'classes';
    if (url.startsWith('/courses')) return 'courses';
    if (url.startsWith('/modules')) return 'modules';
    if (url.startsWith('/submodules')) return 'submodules';
    if (url.startsWith('/codelabs')) return 'codelabs';
    return '';
  });

  constructor() {
    this.router.events
      .pipe(
        filter((e): e is NavigationEnd => e instanceof NavigationEnd),
        takeUntilDestroyed(),
      )
      .subscribe((e) => {
        this.currentUrl.set(e.urlAfterRedirects);
        let route = this.router.routerState.snapshot.root;
        while (route.firstChild) route = route.firstChild;
        this.pageTitle.set(route.title ?? '');
      });
  }
}
