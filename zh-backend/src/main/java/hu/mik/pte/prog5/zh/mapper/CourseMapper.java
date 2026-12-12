package hu.mik.pte.prog5.zh.mapper;

import hu.mik.pte.prog5.zh.dto.CourseDTO;
import hu.mik.pte.prog5.zh.dto.SaveCourseDTO;
import hu.mik.pte.prog5.zh.entity.Course;
import org.springframework.stereotype.Component;

@Component
public class CourseMapper {
    public CourseDTO toDto(Course course) {
        return new CourseDTO(course.getId(), course.getName());
    }

    public Course toEntity(SaveCourseDTO dto) {
        Course course = new Course();
        update(dto, course);
        return course;
    }

    public void update(SaveCourseDTO dto, Course course) {
        course.setName(dto.name());
    }
}
