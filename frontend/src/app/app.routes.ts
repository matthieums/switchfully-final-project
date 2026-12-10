import { Routes } from '@angular/router';
import { Home } from './home/home';
import { CreateClass } from './create-class/create-class';
import { CreateCourse } from './create-course/create-course';
import { CreateModule } from './create-module/create-module';
import { CourseDetail } from './course-detail/course-detail';
import { EditCourse } from './edit-course/edit-course';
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
    path: 'create-course',
    component: CreateCourse,
    title: 'Create a new course',
  },
  {
    path: 'edit-course/:id',
    component: EditCourse,
    title: 'Edit a course',
  },
  {
    path: 'courses/:id',
    component: CourseDetail,
    title: 'Course overview',
  },
  {
    path: 'modules/:moduleId/submodules',
    component: SubmoduleOverview,
    title: 'Module overview',
  },
  {
    path: 'courses/:id/modules/new',
    component: CreateModule,
    title: 'Create a new module',
  },
];
