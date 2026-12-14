import { Routes } from '@angular/router';
import { Home } from './home/home';
import {CreateClass} from './create-class/create-class';
import {CreateCourse} from './create-course/create-course';
import { CourseDetail } from './course-detail/course-detail';
import { EditCourse } from './edit-course/edit-course';
import { Profile } from './profile/profile';
import { CodelabForm } from './codelab-form/codelab-form';
import { CodelabDetail } from './codelab-detail/codelab-detail';
import { ClassOverview } from './class-overview/class-overview';
import { CoachProfileDetails } from './coach-details/coach-details';
import { StudentProfileDetails } from './student-details/student-details';
import { SubmoduleOverview } from './submodules/submodule-overview/submodule-overview';
import { Dashboard } from './dashboard/dashboard/dashboard';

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
    title: 'Class Overview',
  },
  {
    path: 'students/:id',
    component: StudentProfileDetails,
    title: 'Student',
  },
  {
    path: 'coaches/:id',
    component: CoachProfileDetails,
    title: 'Coach',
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
    title: 'Submodule overview',
  },
  {
    path: 'codelabs/create',
    component: CodelabForm,
    title: 'Create a new codelab',
  },
  {
    path: 'codelab/:id',
    component: CodelabDetail,
    title: 'Codelab details',
  },
  {
    path: 'codelab/:id/edit', // <-- Add this route!
    component: CodelabForm,
    title: 'Edit codelab',
  },
  {
    path: 'dashboard',
    component: Dashboard,
    title: 'Dashboard',
  },
];
