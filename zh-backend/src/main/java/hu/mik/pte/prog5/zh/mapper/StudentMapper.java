package hu.mik.pte.prog5.zh.mapper;

import hu.mik.pte.prog5.zh.dto.StudentDTO;
import hu.mik.pte.prog5.zh.dto.SaveStudentDTO;
import hu.mik.pte.prog5.zh.entity.Student;
import org.springframework.stereotype.Component;

@Component
public class StudentMapper {
    public StudentDTO toDto(Student student) {
        StudentDTO dto = new StudentDTO();
        dto.setId(student.getId());
        dto.setName(student.getName());
        dto.setEmail(student.getEmail());
        return dto;
    }

    public Student toEntity(SaveStudentDTO dto) {
        Student student = new Student();
        update(dto, student);
        return student;
    }

    public void update(SaveStudentDTO dto, Student student) {
        student.setName(dto.getName());
        student.setEmail(dto.getEmail());
    }

    public SaveStudentDTO toSaveDto(StudentDTO dto) {
        SaveStudentDTO save = new SaveStudentDTO();
        save.setName(dto.getName());
        save.setEmail(dto.getEmail());
        return save;
    }
}
