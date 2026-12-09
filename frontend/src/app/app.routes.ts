import { Routes } from '@angular/router';
import { Home } from './home/home';
import {CreateClass} from './create-class/create-class';
import { Profile } from './profile/profile';
import { SubmoduleOverview } from './submodules/submodule-overview/submodule-overview';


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
    path: 'modules/:moduleId/submodules',
    component: SubmoduleOverview,
    title: 'Submodule overview',
  },
];
