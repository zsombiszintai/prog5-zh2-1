import { Component, OnInit, signal } from '@angular/core';
import {CourseService} from '../../core/services/course.service';
import { CourseDto } from '../../core/model/course.model';

@Component({
  selector: 'app-course-list',
  imports: [],
  templateUrl: './course-list.component.html',
  styleUrl: './course-list.component.css',
})
export class CourseListComponent implements OnInit {
  protected readonly courses = signal<CourseDto[]>([]);
  protected readonly loadFailed = signal(false);

  constructor(private readonly courseService: CourseService) {}

  ngOnInit(): void {
    this.courseService.listCourses().subscribe({
      next: (courses) => this.courses.set(courses),
      error: () => this.loadFailed.set(true),
    });
  }
}
