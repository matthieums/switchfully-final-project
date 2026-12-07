import { Routes } from '@angular/router';
import { Home } from './home/home';
import {CreateClass} from './create-class/create-class';
import {CreateCourse} from './create-course/create-course';
import { CourseDetail } from './course-detail/course-detail';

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
    path: 'create-course',
    component: CreateCourse,
    title: 'Create a new course',
  },
  {
    path: 'courses/:id',
    component: CourseDetail,
    title: 'Course overview',
  },
];
