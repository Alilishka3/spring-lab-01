package kz.iitu.springlab.catalog;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Lab 8: an interface we never implement. Spring Data builds a proxy at start-up;
 * save/findById/findAll come from SimpleJpaRepository, the rest is parsed from the method names.
 */
public interface BookRepository extends JpaRepository<Book, Long> {

    // ---- Task 3.1: five derived queries ----

    List<Book> findByGenre(Genre genre);

    List<Book> findByTitleContainingIgnoreCase(String fragment);

    List<Book> findByYearBetweenOrderByYearDesc(int from, int to);

    List<Book> findTop3ByGenreOrderByYearDesc(Genre genre);

    long countByAuthorName(String name);                       // a nested property: author.name

    // ---- Task 3.2: what a method name cannot express ----

    @Query("""
           select b from Book b
           where b.genre = :genre and b.year >= :year
           order by b.title""")
    List<Book> search(@Param("genre") Genre genre, @Param("year") int year);

    @Modifying(clearAutomatically = true)
    @Query("update Book b set b.archived = true where b.year < :year")
    int archiveOlderThan(@Param("year") int year);             // @Transactional on the caller

    // ---- Task 3.4: the cure for N+1, in two forms ----

    @Query("select b from Book b join fetch b.author")
    List<Book> findAllWithAuthor();

    @EntityGraph(attributePaths = "author")
    List<Book> findWithAuthorByGenre(Genre genre);

    /** The API search endpoint (lab 5, variant 1): the same predicate, with the author fetched. */
    @EntityGraph(attributePaths = {"author", "publisher"})
    List<Book> findWithAuthorByTitleContainingIgnoreCaseOrderByTitle(String fragment);

    // ---- Task 4: paging and sorting; author and publisher are to-one, so the graph is safe to page ----

    @EntityGraph(attributePaths = {"author", "publisher"})
    Page<Book> findByGenre(Genre genre, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"author", "publisher"})
    Page<Book> findAll(Pageable pageable);

    /** Task 4.3: the same page as a Slice — no count query, it asks for size + 1 rows instead. */
    @EntityGraph(attributePaths = {"author", "publisher"})
    Slice<Book> findSliceBy(Pageable pageable);

    // ---- one book with everything the details page shows (open-in-view is off) ----

    @EntityGraph(attributePaths = {"author", "publisher", "tags"})
    Optional<Book> findDetailedById(Long id);

    // ---- duplicate check for create/update ----

    boolean existsByTitleIgnoreCaseAndAuthorNameIgnoreCase(String title, String author);

    boolean existsByTitleIgnoreCaseAndAuthorNameIgnoreCaseAndIdNot(String title, String author, Long id);

    // ---- Variant 1: a derived query by publisher name ----

    @EntityGraph(attributePaths = {"author", "publisher"})
    List<Book> findByPublisherNameOrderByYear(String name);
}
