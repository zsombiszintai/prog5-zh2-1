package hu.mik.pte.prog5.zh.repository;

import hu.mik.pte.prog5.zh.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Long> {
}
