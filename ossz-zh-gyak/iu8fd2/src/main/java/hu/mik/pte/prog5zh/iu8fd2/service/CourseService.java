package hu.mik.pte.prog5zh.iu8fd2.service;

import hu.mik.pte.prog5zh.iu8fd2.dto.CourseDTO;
import hu.mik.pte.prog5zh.iu8fd2.dto.SaveCourseDTO;
import hu.mik.pte.prog5zh.iu8fd2.entity.Course;
import hu.mik.pte.prog5zh.iu8fd2.mapper.CourseMapper;
import hu.mik.pte.prog5zh.iu8fd2.mapper.StudentMapper;
import hu.mik.pte.prog5zh.iu8fd2.repository.CourseRepository;
import hu.mik.pte.prog5zh.iu8fd2.repository.StudentRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;
    private final CourseMapper courseMapper;
    private final StudentMapper studentMapper;

    public CourseService(CourseRepository courseRepository,StudentRepository studentRepository, CourseMapper courseMapper, StudentMapper studentMapper){
        this.courseRepository = courseRepository;
        this.studentRepository = studentRepository;
        this.courseMapper = courseMapper;
        this.studentMapper = studentMapper;
    }

    public List<CourseDTO> listAllCourses(){
        return courseRepository.findAllByArchivedFalse().stream()
                .map(courseMapper::toDto).toList();
    }

    public CourseDTO loadCourse(Long id){
       return courseMapper.toDto(requireCourse(id));
    }

    @Transactional
    public CourseDTO createCourse(SaveCourseDTO dto){
        Course course = courseMapper.toEntity(dto);
        return courseMapper.toDto(courseRepository.save(course));
    }

    @Transactional
    public CourseDTO updateCourse(Long id, SaveCourseDTO dto){
        Course course = requireCourse(id);
        courseMapper.update(dto,course);
        return courseMapper.toDto(courseRepository.save(course));
    }

    @Transactional
    public void deleteCourse(Long id){
        Course course = requireCourse(id);
        course.setArchived(true);
        courseRepository.save(course);
    }

    private Course requireCourse(Long id) {
        return courseRepository.findById(id).
                orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
