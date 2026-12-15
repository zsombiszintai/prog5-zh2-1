import {Component, inject} from '@angular/core';
import {AsyncPipe} from '@angular/common';
import {ActivatedRoute, RouterLink} from '@angular/router';
import {catchError, map, of, startWith, switchMap} from 'rxjs';
import {CourseService} from '../../core/services/course.service';

@Component({
  selector: 'app-course-students',
  imports: [AsyncPipe, RouterLink],
  templateUrl: './course-students.component.html',
})
export class CourseStudentsComponent {
  private readonly courseService = inject(CourseService);
  protected readonly students$ = inject(ActivatedRoute).paramMap.pipe(
    map(params => Number(params.get('id'))),
    switchMap(id => {
      if (!Number.isSafeInteger(id) || id < 1) return of('error' as const);
      return this.courseService.listEnrolledStudents(id).pipe(
        startWith(null),
        catchError(() => of('error' as const)),
      );
    }),
  );
}
