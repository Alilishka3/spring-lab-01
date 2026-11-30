package kz.iitu.springlab.catalog;

import kz.iitu.springlab.service.BookNotFoundException;
import kz.iitu.springlab.service.DuplicateTitleException;
import kz.iitu.springlab.web.dto.BookMapper;
import kz.iitu.springlab.web.dto.BookResponse;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Lab 8: the in-memory map is gone; every call goes through BookRepository to PostgreSQL. */
@Service
@Transactional(readOnly = true)
@CacheConfig(cacheNames = "books")             // lab 13, task 1: one cache, keyed by the book id
public class BookService {

    private final BookRepository repository;
    private final AuthorRepository authors;
    private final BookMapper mapper;

    public BookService(BookRepository repository, AuthorRepository authors, BookMapper mapper) {
        this.repository = repository;
        this.authors = authors;
        this.mapper = mapper;
    }

    /**
     * Lab 13, variant 1: the cached read. The cache holds the immutable DTO, never the JPA entity:
     * an entity outside its persistence context would throw LazyInitializationException on a hit and
     * would be shared and mutable between requests. A missing book throws, so nothing is cached for it;
     * "unless" also keeps a null out of the cache.
     */
    @Cacheable(key = "#id", unless = "#result == null")
    public BookResponse byId(long id) {
        return mapper.toResponse(get(id));
    }

    /** Task 4: one page of the catalogue, optionally of one genre; sorting comes from the request. */
    public Page<Book> find(Genre genre, Pageable pageable) {
        return genre == null
                ? repository.findAll(pageable)
                : repository.findByGenre(genre, pageable);
    }

    /** Task 4.3: the same request as a Slice — no total, no count query. */
    public Slice<Book> findSlice(Pageable pageable) {
        return repository.findSliceBy(pageable);
    }

    /** Catalogue page: author, title fragment and genre combined; every argument is optional. */
    public List<Book> search(String author, String title, Genre genre) {
        String authorNeedle = author == null ? "" : author.trim().toLowerCase(Locale.ROOT);
        String titleNeedle = title == null ? "" : title.trim().toLowerCase(Locale.ROOT);
        return repository.findAllWithAuthor().stream()              // one statement, no N+1
                .filter(b -> b.getAuthor().getName().toLowerCase(Locale.ROOT).contains(authorNeedle))
                .filter(b -> b.getTitle().toLowerCase(Locale.ROOT).contains(titleNeedle))
                .filter(b -> genre == null || genre == b.getGenre())
                .sorted(Comparator.comparing(Book::getId))
                .toList();
    }

    /** Lab 5, variant 1: case-insensitive search by a fragment of the title — now a derived query. */
    public List<Book> searchByTitle(String fragment) {
        return repository.findWithAuthorByTitleContainingIgnoreCaseOrderByTitle(
                fragment == null ? "" : fragment.trim());
    }

    /** Variant 1 (lab 8): the books of one publisher. */
    public List<Book> findByPublisher(String name) {
        return repository.findByPublisherNameOrderByYear(name);
    }

    public long count() {
        return repository.count();
    }

    public Book get(long id) {
        return repository.findDetailedById(id).orElseThrow(() -> new BookNotFoundException(id));
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")           // lab 10: checked on every call, whichever controller makes it
    public Book create(BookData data) {
        if (repository.existsByTitleIgnoreCaseAndAuthorNameIgnoreCase(data.title(), data.author())) {
            throw new DuplicateTitleException(data.title());
        }
        Book book = new Book(data.title(), data.genre(), data.year(), data.isbn());
        authorNamed(data.author()).addBook(book);                       // sets both sides
        return repository.save(book);
    }

    /**
     * PUT semantics. There is no save() here: the book is managed inside the transaction,
     * so Hibernate notices the changes and writes them at flush (and bumps the version).
     */
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")           // lab 10: checked on every call, whichever controller makes it
    @CacheEvict(key = "#id")                    // lab 13: every write path evicts
    public Book update(long id, BookData data) {
        Book book = get(id);                                            // 404 if absent
        if (repository.existsByTitleIgnoreCaseAndAuthorNameIgnoreCaseAndIdNot(data.title(), data.author(), id)) {
            throw new DuplicateTitleException(data.title());
        }
        book.setTitle(data.title());
        book.setYear(data.year());
        book.setGenre(data.genre());
        book.setIsbn(data.isbn());
        if (!book.getAuthor().getName().equalsIgnoreCase(data.author())) {
            authorNamed(data.author()).addBook(book);                   // the owning side moves author_id
        }
        return book;
    }

    /** A second DELETE of the same id is answered with 404: the row is gone. */
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")           // lab 10: checked on every call, whichever controller makes it
    @CacheEvict(key = "#id")                    // lab 13: every write path evicts
    public void delete(long id) {
        Book book = repository.findById(id).orElseThrow(() -> new BookNotFoundException(id));
        repository.delete(book);
    }

    private Author authorNamed(String name) {
        return authors.findByNameIgnoreCase(name.trim())
                .orElseGet(() -> authors.save(new Author(name.trim(), null)));
    }
}
