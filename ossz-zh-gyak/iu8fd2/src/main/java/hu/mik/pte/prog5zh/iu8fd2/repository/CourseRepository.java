package hu.mik.pte.prog5zh.iu8fd2.repository;

import hu.mik.pte.prog5zh.iu8fd2.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findAllByArchivedFalse();

    List<Course> findAllByStudents_Id(Long studentId);
}
