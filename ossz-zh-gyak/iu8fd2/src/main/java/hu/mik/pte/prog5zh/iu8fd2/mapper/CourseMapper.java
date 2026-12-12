package hu.mik.pte.prog5zh.iu8fd2.mapper;

import hu.mik.pte.prog5zh.iu8fd2.dto.CourseDTO;
import hu.mik.pte.prog5zh.iu8fd2.dto.SaveCourseDTO;
import hu.mik.pte.prog5zh.iu8fd2.entity.Course;
import org.springframework.stereotype.Component;

@Component
public class CourseMapper {

    public CourseDTO toDto(Course course){
      return new CourseDTO(course.getId(), course.getName());
    }

    public Course toEntity(SaveCourseDTO dto){
        Course course = new Course();
        update(dto, course);
        return course;
    }

    public void update(SaveCourseDTO dto, Course course){
            course.setName(dto.name());
    }
}
