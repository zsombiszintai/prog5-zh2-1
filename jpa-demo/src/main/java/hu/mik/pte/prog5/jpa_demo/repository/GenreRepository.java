package hu.mik.pte.prog5.jpa_demo.repository;

import hu.mik.pte.prog5.jpa_demo.model.Genre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface GenreRepository extends JpaRepository<Genre, Long> {

    @Query("select g from Book b join b.genres g where b.id = :bookId")
    List<Genre> findByBookId(@Param("bookId") long bookId);

}
