package hu.mik.pte.prog5zh.iu8fd2.mapper;

import hu.mik.pte.prog5zh.iu8fd2.dto.SaveStudentDTO;
import hu.mik.pte.prog5zh.iu8fd2.dto.StudentDTO;
import hu.mik.pte.prog5zh.iu8fd2.entity.Student;
import org.springframework.stereotype.Component;

@Component
public class StudentMapper {

    public StudentDTO toDto(Student student){
      return new StudentDTO(student.getId(), student.getName(), student.getEmail());
    }

    public Student toEntity(SaveStudentDTO dto){
        Student student = new Student();
        update(dto, student);
        return student;
    }

    public void update(SaveStudentDTO dto, Student student){
            student.setName(dto.name());
            student.setEmail(dto.email());
    }

    public SaveStudentDTO toSaveDto(StudentDTO dto){
        return new SaveStudentDTO(dto.name(), dto.email());
    }
}
