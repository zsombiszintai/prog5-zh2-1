package hu.mik.pte.prog5.jpa_demo.repository;

import hu.mik.pte.prog5.jpa_demo.model.Author;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class AuthorRepository {
    private final EntityManager entityManager;

    public AuthorRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public List<Author> findAll() {
        return this.entityManager.createQuery("select a from Author a order by a.id", Author.class)
                .getResultList();
    }
    public Optional<Author> findById(long id){
        return Optional.ofNullable(this.entityManager.find(Author.class,id));
    }
    public void persist(Author author){
        this.entityManager.persist(author);
    }
    public void remove(Author author){
        this.entityManager.remove(author);
    }
}
