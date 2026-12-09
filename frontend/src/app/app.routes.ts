import { Routes } from '@angular/router';
import { Home } from './home/home';
import {CreateClass} from './create-class/create-class';
import { Profile } from './profile/profile';
import { ClassOverview } from './class-overview/class-overview';
import { CoachProfileDetails } from './coach-details/coach-details';
import { StudentProfileDetails } from './student-details/student-details';

export const routes: Routes = [
  {
    path: '',
    component: Home,
    title: 'Welcome to LMS',
  },
  {
    path: 'create-class',
    component: CreateClass,
    title: 'Create a new class',
  },
  {
    path: 'me',
    component: Profile,
    title: 'Your profile',
  },
  {
    path: 'class/:id',
    component: ClassOverview,
    title: 'Class Overview'
  },
  {
    path: 'students/:id',
    component: StudentProfileDetails,
    title: 'Student'
  },
  {
    path: 'coaches/:id',
    component: CoachProfileDetails,
    title: 'Coach'
  },
  {
    path: 'profile',
    component: Profile,
    title: 'My profile'
  },
];
