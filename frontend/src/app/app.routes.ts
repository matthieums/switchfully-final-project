import { Routes } from '@angular/router';
import { Home } from './home/home';
import {CreateClass} from './create-class/create-class';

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
  }
];
