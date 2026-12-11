import { Component, signal } from '@angular/core';
import { ClassView } from '../class-view/class-view';
import { CourseView } from '../course-view/course-view'

type Tab = 'classes' | 'courses';

@Component({
  imports: [ClassView, CourseView],
  selector: 'app-coach-dashboard',
  styleUrl: './coach-dashboard.scss',
  templateUrl: './coach-dashboard.html',
})
export class CoachDashboard {
  protected readonly activeTab = signal<Tab>('classes');

  select(tab: Tab) {
    this.activeTab.set(tab);
  }
}
