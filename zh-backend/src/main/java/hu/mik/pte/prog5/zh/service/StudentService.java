package hu.mik.pte.prog5.zh.service;

import hu.mik.pte.prog5.zh.dto.StudentDTO;
import hu.mik.pte.prog5.zh.dto.SaveStudentDTO;
import hu.mik.pte.prog5.zh.entity.Student;
import hu.mik.pte.prog5.zh.repository.CourseRepository;
import hu.mik.pte.prog5.zh.repository.StudentRepository;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class StudentService {

    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;
    private final ModelMapper mapper;

    public StudentService(CourseRepository courseRepository, StudentRepository studentRepository, ModelMapper mapper) {
        this.courseRepository = courseRepository;
        this.studentRepository = studentRepository;
        this.mapper = mapper;
    }

    public List<StudentDTO> listAllStudents() {
        return studentRepository.findAll().stream()
                .map(entity -> mapper.map(entity, StudentDTO.class))
                .toList();
    }

    public StudentDTO loadStudent(Long id) {
        return mapper.map(requireStudent(id), StudentDTO.class);
    }

    @Transactional
    public StudentDTO createStudent(SaveStudentDTO dto) {
        Student student = mapper.map(dto, Student.class);
        return mapper.map(studentRepository.save(student), StudentDTO.class);
    }

    @Transactional
    public StudentDTO updateStudent(Long id, SaveStudentDTO dto) {
        Student student = requireStudent(id);
        mapper.map(dto, student);
        return mapper.map(studentRepository.save(student), StudentDTO.class);
    }

    @Transactional
    public void deleteStudent(Long id) {
        Student student = requireStudent(id);
        for (var course : courseRepository.findAllByStudents_Id(id)) {
            course.getStudents().remove(student);
        }
        courseRepository.flush();
        studentRepository.deleteById(id);
    }

    private Student requireStudent(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));
    }
}
