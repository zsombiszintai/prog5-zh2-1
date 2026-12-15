import {Routes} from '@angular/router';
import {CourseListComponent} from './components/course-list/course-list.component';
import {CourseStudentsComponent} from './components/course-students/course-students.component';

export const routes: Routes = [
  {path: 'courses', component: CourseListComponent},
  {path: 'courses/:id/students', component: CourseStudentsComponent},
  {path: '', redirectTo: 'courses', pathMatch: 'full'},
];
