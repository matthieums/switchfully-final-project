import { Routes } from '@angular/router';
import { Home } from './home/home';
import { CreateClass } from './create-class/create-class';
import { CreateCourse } from './create-course/create-course';
import { CreateModule } from './create-module/create-module';
import { CourseDetail } from './course-detail/course-detail';
import { EditCourse } from './edit-course/edit-course';
import { Profile } from './profile/profile';
import { CodelabForm } from './codelab-form/codelab-form';
import { CodelabDetail } from './codelab-detail/codelab-detail';
import { ClassOverview } from './class-overview/class-overview';
import { CoachProfileDetails } from './coach-details/coach-details';
import { StudentProfileDetails } from './student-details/student-details';
import { SubmoduleOverview } from './submodules/submodule-overview/submodule-overview';
import { SubmoduleUpdate } from './submodules/submodule-update/submodule-update';
import { ModuleDetail } from './modules/module-detail/module-detail';
import { EditModule } from './modules/edit-module/edit-module';
import { SubmoduleCreate } from './submodules/submodule-create/submodule-create';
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
    path: 'courses/new',
    component: CreateCourse,
    title: 'Create a new course',
  },
  {
    path: 'courses/:courseId',
    component: CourseDetail,
  },
  {
    path: 'courses/:courseId/edit',
    component: EditCourse,
    title: 'Edit a course',
  },
  {
    path: 'modules/new',
    component: CreateModule,
    title: 'Create a new module',
  },
  {
    path: 'modules/:moduleId',
    component: ModuleDetail,
    title: 'Module overview',
  },
  {
    path: 'modules/:moduleId/edit',
    component: EditModule,
    title: 'Edit a module',
  },
  {
    path: 'submodules/new',
    component: SubmoduleCreate,
    title: 'Create a new Sub-Module',
  },
  {
    path: 'submodules/:submoduleId',
    component: SubmoduleOverview,
    title: 'Sub-Module overview',
  },
  {
    path: 'submodules/:submoduleId/edit',
    component: SubmoduleUpdate,
    title: 'Edit a Sub-Module',
  },
  {
    path: 'codelabs/create',
    component: CodelabForm,
    title: 'Create a new codelab',
  },
  {
    path: 'codelabs/:id',
    component: CodelabDetail,
    title: 'Codelab details',
  },
  {
    path: 'codelabs/:id/edit',
    component: CodelabForm,
    title: 'Edit codelab',
  },
  {
    path: 'dashboard',
    component: Dashboard,
    title: 'Dashboard',
  },
];
