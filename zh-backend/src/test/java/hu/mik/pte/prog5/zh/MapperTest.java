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
        var input = new SaveCourseDTO();
        input.setName("Java");
        var course = mapper.toEntity(input);
        assertFalse(course.getArchived());
        assertEquals("Java", course.getName());
        course.setId(7L);
        course.setArchived(true);
        var student = new Student();
        course.getStudents().add(student);

        input.setName("JPA");
        mapper.update(input, course);
        var result = mapper.toDto(course);
        assertEquals(7L, result.getId());
        assertEquals("JPA", result.getName());
        assertTrue(course.getArchived());
        assertTrue(course.getStudents().contains(student));
    }

    @Test
    void studentIdComesFromEntity() {
        var mapper = new StudentMapper();
        var input = new StudentDTO();
        input.setId(99L);
        input.setName("Anna");
        input.setEmail("anna@example.org");
        var student = mapper.toEntity(mapper.toSaveDto(input));
        assertNull(student.getId());
        student.setId(2L);
        var result = mapper.toDto(student);
        assertEquals(2L, result.getId());
        assertEquals(input.getName(), result.getName());
        assertEquals(input.getEmail(), result.getEmail());
    }
}
