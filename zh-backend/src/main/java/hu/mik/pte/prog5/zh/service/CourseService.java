package hu.mik.pte.prog5.zh.service;

import hu.mik.pte.prog5.zh.dto.CourseDTO;
import hu.mik.pte.prog5.zh.dto.SaveCourseDTO;
import hu.mik.pte.prog5.zh.dto.StudentDTO;
import hu.mik.pte.prog5.zh.entity.Course;
import hu.mik.pte.prog5.zh.entity.Student;
import hu.mik.pte.prog5.zh.repository.CourseRepository;
import hu.mik.pte.prog5.zh.repository.StudentRepository;
import hu.mik.pte.prog5.zh.mapper.CourseMapper;
import hu.mik.pte.prog5.zh.mapper.StudentMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CourseService {

    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;
    private final CourseMapper mapper;
    private final StudentMapper studentMapper;

    public CourseService(CourseRepository courseRepository, StudentRepository studentRepository, CourseMapper mapper, StudentMapper studentMapper) {
        this.courseRepository = courseRepository;
        this.studentRepository = studentRepository;
        this.mapper = mapper;
        this.studentMapper = studentMapper;
    }

    public List<CourseDTO> listAllCourses() {
        return courseRepository.findAllByArchivedFalse().stream()
                .map(mapper::toDto)
                .toList();
    }

    public CourseDTO loadCourse(Long id) {
        return mapper.toDto(requireCourse(id));
    }

    @Transactional
    public CourseDTO createCourse(SaveCourseDTO dto) {
        Course course = mapper.toEntity(dto);
        return mapper.toDto(courseRepository.save(course));
    }

    @Transactional
    public CourseDTO updateCourse(Long id, SaveCourseDTO dto) {
        Course course = requireCourse(id);
        mapper.update(dto, course);
        return mapper.toDto(courseRepository.save(course));
    }

    @Transactional
    public void deleteCourse(Long id) {
        Course course = requireCourse(id);
        course.setArchived(true);
        courseRepository.save(course);
    }

    public List<StudentDTO> listEnrolledStudents(Long courseId) {
        return requireCourse(courseId).getStudents().stream()
                .map(studentMapper::toDto)
                .sorted(Comparator.comparing(StudentDTO::name, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(StudentDTO::id))
                .toList();
    }

    @Transactional
    public void enrollStudent(Long studentId, Long courseId) {
        Course course = requireCourse(courseId);
        course.getStudents().add(requireStudent(studentId));
    }

    @Transactional
    public void dropStudent(Long studentId, Long courseId) {
        Course course = requireCourse(courseId);
        course.getStudents().remove(requireStudent(studentId));
    }

    private Course requireCourse(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));
    }

    private Student requireStudent(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));
    }
}
