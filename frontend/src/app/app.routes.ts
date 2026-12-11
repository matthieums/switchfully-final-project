import { Routes } from '@angular/router';
import { Home } from './home/home';
import { CreateClass } from './create-class/create-class';
import { CreateCourse } from './create-course/create-course';
import { CreateModule } from './create-module/create-module';
import { CourseDetail } from './course-detail/course-detail';
import { EditCourse } from './edit-course/edit-course';
import { Profile } from './profile/profile';
import { SubmoduleOverview } from './submodules/submodule-overview/submodule-overview';
import { SubmoduleUpdate } from './submodules/submodule-update/submodule-update';
import { ModuleDetail } from './modules/module-detail/module-detail';
import { EditModule } from './modules/edit-module/edit-module';
import { SubmoduleCreate } from './submodules/submodule-create/submodule-create';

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
    path: 'edit-module/:id',
    component: EditModule,
    title: 'Edit a module',
  },
  {
    path: 'edit-submodule/:id',
    component: SubmoduleUpdate,
    title: 'Edit a module',
  },
  {
    path: 'courses/:id',
    component: CourseDetail,
    title: 'Course overview',
  },
  {
    path: 'modules/:moduleId',
    component: ModuleDetail,
    title: 'Module overview',
  },
  {
    path: 'submodules/:submoduleId',
    component: SubmoduleOverview,
    title: 'Sub-Module overview',
  },
  {
    path: 'courses/:courseId/modules/new',
    component: CreateModule,
    title: 'Create a new module',
  },
  {
    path: 'modules/:moduleId/submodules/new',
    component: SubmoduleCreate,
    title: 'Create a new Sub Module',
  },
];
