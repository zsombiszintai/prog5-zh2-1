package hu.mik.pte.prog5zh.iu8fd2.repository;

import hu.mik.pte.prog5zh.iu8fd2.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student,Long> {
}
