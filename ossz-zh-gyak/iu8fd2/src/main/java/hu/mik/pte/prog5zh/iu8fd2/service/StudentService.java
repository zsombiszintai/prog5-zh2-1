package hu.mik.pte.prog5zh.iu8fd2.service;

import hu.mik.pte.prog5zh.iu8fd2.dto.StudentDTO;
import hu.mik.pte.prog5zh.iu8fd2.dto.SaveStudentDTO;
import hu.mik.pte.prog5zh.iu8fd2.entity.Student;
import hu.mik.pte.prog5zh.iu8fd2.mapper.CourseMapper;
import hu.mik.pte.prog5zh.iu8fd2.mapper.StudentMapper;
import hu.mik.pte.prog5zh.iu8fd2.mapper.StudentMapper;
import hu.mik.pte.prog5zh.iu8fd2.repository.CourseRepository;
import hu.mik.pte.prog5zh.iu8fd2.repository.StudentRepository;
import hu.mik.pte.prog5zh.iu8fd2.repository.StudentRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final StudentMapper studentMapper;

    public StudentService(StudentRepository studentRepository, CourseRepository courseRepository, StudentMapper studentMapper){
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.studentMapper = studentMapper;
    }

    public List<StudentDTO> listAllStudents(){
        return studentRepository.findAll().stream()
                .map(studentMapper::toDto).toList();
    }

    public StudentDTO loadStudent(Long id){
       return studentMapper.toDto(requireStudent(id));
    }

    @Transactional
    public StudentDTO createStudent(SaveStudentDTO dto){
        Student student = studentMapper.toEntity(dto);
        return studentMapper.toDto(studentRepository.save(student));
    }

    @Transactional
    public StudentDTO updateStudent(Long id, SaveStudentDTO dto){
        Student student = requireStudent(id);
        studentMapper.update(dto,student);
        return studentMapper.toDto(studentRepository.save(student));
    }

    @Transactional
    public void deleteStudent(Long id){
        Student student = requireStudent(id);
        for(var course : courseRepository.findAllByStudents_Id(id)){
            course.getStudents().remove(student);
        }
        courseRepository.flush();
        studentRepository.deleteById(id);
    }

    private Student requireStudent(Long id) {
        return studentRepository.findById(id).
                orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
