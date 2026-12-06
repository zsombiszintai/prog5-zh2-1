package hu.mik.pte.prog5.jpa_demo.repository;

import hu.mik.pte.prog5.jpa_demo.model.Book;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface BookRepository extends JpaRepository<Book,Long> {

    long countByAuthorId(long authorId);
    List<Book> findByAuthorIdOrderByPublishedYear(long authorId);

    @Query("select b from Book b join fetch b.author order by b.id")
    List<Book> findAllWithAuthor();

    @Override
    @EntityGraph(attributePaths = "author")
    List<Book> findAll();


}
