package hu.mik.pte.prog5.jpa_demo.repository;

import hu.mik.pte.prog5.jpa_demo.model.AuthorProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthorProfileRepository extends JpaRepository<AuthorProfile,Long> {


}
