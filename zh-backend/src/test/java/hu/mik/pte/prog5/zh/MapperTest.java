package hu.mik.pte.prog5.zh;

import hu.mik.pte.prog5.zh.dto.SaveCourseDTO;
import hu.mik.pte.prog5.zh.dto.StudentDTO;
import hu.mik.pte.prog5.zh.entity.Student;
import hu.mik.pte.prog5.zh.mapper.CourseMapper;
import hu.mik.pte.prog5.zh.mapper.StudentMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MapperTest {
    @Test
    void renamePreservesCourseState() {
        var mapper = new CourseMapper();
        var course = mapper.toEntity(new SaveCourseDTO("Java"));
        assertFalse(course.getArchived());
        assertEquals("Java", course.getName());
        course.setId(7L);
        course.setArchived(true);
        var student = new Student();
        course.getStudents().add(student);

        mapper.update(new SaveCourseDTO("JPA"), course);
        var result = mapper.toDto(course);
        assertEquals(7L, result.id());
        assertEquals("JPA", result.name());
        assertTrue(course.getArchived());
        assertTrue(course.getStudents().contains(student));
    }

    @Test
    void studentIdComesFromEntity() {
        var mapper = new StudentMapper();
        var input = new StudentDTO(99L, "Anna", "anna@example.org");
        var student = mapper.toEntity(mapper.toSaveDto(input));
        assertNull(student.getId());
        student.setId(2L);
        var result = mapper.toDto(student);
        assertEquals(2L, result.id());
        assertEquals(input.name(), result.name());
        assertEquals(input.email(), result.email());
    }
}
