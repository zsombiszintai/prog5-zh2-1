package hu.mik.pte.prog5.jpa_demo.service;

import hu.mik.pte.prog5.jpa_demo.model.Author;
import hu.mik.pte.prog5.jpa_demo.model.AuthorProfile;
import hu.mik.pte.prog5.jpa_demo.model.Book;
import hu.mik.pte.prog5.jpa_demo.model.Genre;
import hu.mik.pte.prog5.jpa_demo.repository.AuthorProfileRepository;
import hu.mik.pte.prog5.jpa_demo.repository.AuthorRepository;
import hu.mik.pte.prog5.jpa_demo.repository.BookRepository;
import hu.mik.pte.prog5.jpa_demo.repository.GenreRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class LibraryServiceImpl implements LibraryService {

    private final AuthorRepository authorRepository;
    private final AuthorProfileRepository authorProfileRepository;
    private final BookRepository bookRepository;
    private final GenreRepository genreRepository;

    public LibraryServiceImpl(AuthorRepository authorRepository, AuthorProfileRepository authorProfileRepository, BookRepository bookRepository, GenreRepository genreRepository) {
        this.authorRepository = authorRepository;
        this.authorProfileRepository = authorProfileRepository;
        this.bookRepository = bookRepository;
        this.genreRepository = genreRepository;
    }

    @Override
    public List<Author> findAllAuthors() {
        return this.authorRepository.findAll();
    }

    @Override
    @Transactional
    public Author createAuthor(String name) {
        var author = new Author(name);
        this.authorRepository.persist(author);
        return author;
    }

    @Override
    @Transactional
    public void renameAuthor(long authorId, String name) {
        var author = this.getAuthorById(authorId);
        author.setName(name);
    }

    private Author getAuthorById(long id) {
        return this.authorRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Author not found with id:" + id));
    }

    @Override
    @Transactional
    public void deleteAuthor(long authorId) {
        this.authorProfileRepository.deleteById(authorId);
        this.authorRepository.remove(this.getAuthorById(authorId));
    }

    @Override
    public long countBooksOfAuthor(long authorId) {
        return this.bookRepository.countByAuthorId(authorId);
    }

    @Override
    public Optional<AuthorProfile> findProfileOfAuthor(long authorId) {
        return authorProfileRepository.findById(authorId);
    }

    @Override
    public List<Book> findAllBooks() {
        return this.bookRepository.findAll();
//        return this.bookRepository.findAll(Sort.by("id"));
//        return this.bookRepository.findAllWithAuthor();
    }

    @Override
    public List<Book> findBooksOfAuthor(long authorId) {
        return this.bookRepository.findByAuthorIdOrderByPublishedYear(authorId);
    }

    @Override
    @Transactional
    public Book createBook(String title, Integer publishedYear, long authorId, List<Long> genreIds) {
        List<Genre> genres = this.genreRepository.findAllById(genreIds);

        if (genres.size() != Set.copyOf(genreIds).size()) {
            throw new IllegalStateException("Genre missing in list:" + genreIds);
        }

        var book = new Book(title, publishedYear, this.getAuthorById(authorId));
        book.getGenres().addAll(genres);

        return this.bookRepository.save(book);
    }

    @Override
    @Transactional
    public void deleteBook(long bookId) {
        this.bookRepository.deleteById(bookId);
    }

    @Override
    public List<Genre> findAllGenres() {
        return this.genreRepository.findAll();
    }

    @Override
    public List<Genre> findGenresOfBook(long bookId) {
        return this.genreRepository.findByBookId(bookId);
    }

    @Override
    @Transactional
    public void addGenreToBook(long bookId, long genreId) {
        this.getBook(bookId).getGenres().add(this.getGenre(genreId));
    }

    private Book getBook(long id) {
        return this.bookRepository.findById(id)
                .orElseThrow(
                        () -> new IllegalArgumentException("Book not found with id:" + id)
                );
    }

    private Genre getGenre(long id) {
        return this.genreRepository.findById(id)
                .orElseThrow(
                        () -> new IllegalArgumentException("Genre not found with id:" + id)
                );
    }

    @Override
    @Transactional
    public void removeGenreFromBook(long bookId, long genreId) {
        this.getBook(bookId).getGenres().remove(this.getGenre(genreId));
    }

    private static UnsupportedOperationException notImplemented() {
        return new UnsupportedOperationException("Not implemented yet");
    }
}
