import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {CourseDto} from '../model/course.model';
import {StudentDto} from '../model/student.model';

@Injectable({
  providedIn: 'root'
})
export class CourseService {

  private baseUrl = 'http://localhost:8082/api/courses';

  constructor(private http: HttpClient) {
  }

  listCourses(): Observable<CourseDto[]> {
    return this.http.get<CourseDto[]>(this.baseUrl);
  }

  listEnrolledStudents(courseId: number): Observable<StudentDto[]> {
    return this.http.get<StudentDto[]>(`${this.baseUrl}/${courseId}/students`);
  }

}
