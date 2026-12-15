import {Component, OnInit, signal} from '@angular/core';
import {RouterLink} from '@angular/router';
import {CourseDto} from '../../core/model/course.model';
import {CourseService} from '../../core/services/course.service';

@Component({
  selector: 'app-course-list',
  templateUrl: './course-list.component.html',
  imports: [RouterLink],
})
export class CourseListComponent implements OnInit {
  protected readonly courses = signal<CourseDto[] | null>(null);
  protected readonly loadFailed = signal(false);

  constructor(private readonly courseService: CourseService) {
  }

  ngOnInit(): void {
    this.courseService.listCourses().subscribe({
      next: (courses) => this.courses.set(courses),
      error: () => this.loadFailed.set(true),
    });
  }
}
