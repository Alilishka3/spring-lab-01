package kz.iitu.springlab.lab8;

import jakarta.persistence.EntityManagerFactory;
import kz.iitu.springlab.catalog.Book;
import kz.iitu.springlab.catalog.BookRepository;
import kz.iitu.springlab.catalog.Genre;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Tasks 3.3 and 3.4: calls every repository method once and counts the SQL statements
 * Hibernate prepared for it (hibernate.generate_statistics = true).
 * The console shows the same statements, because show-sql is on.
 */
@Service
public class QueryLabService {

    private static final Logger log = LoggerFactory.getLogger(QueryLabService.class);

    private final BookRepository books;
    private final Statistics statistics;

    public QueryLabService(BookRepository books, EntityManagerFactory emf) {
        this.books = books;
        this.statistics = emf.unwrap(SessionFactory.class).getStatistics();
    }

    /** Task 3.3: the five derived queries and the JPQL search, each measured on its own. */
    @Transactional(readOnly = true)
    public List<QueryRun> runQueries() {
        List<QueryRun> runs = new ArrayList<>();
        runs.add(measure("findByGenre(PROGRAMMING)", () -> books.findByGenre(Genre.PROGRAMMING)));
        runs.add(measure("findByTitleContainingIgnoreCase(\"clean\")", () -> books.findByTitleContainingIgnoreCase("clean")));
        runs.add(measure("findByYearBetweenOrderByYearDesc(2000, 2010)", () -> books.findByYearBetweenOrderByYearDesc(2000, 2010)));
        runs.add(measure("findTop3ByGenreOrderByYearDesc(PROGRAMMING)", () -> books.findTop3ByGenreOrderByYearDesc(Genre.PROGRAMMING)));
        runs.add(measure("countByAuthorName(\"Robert Martin\")", () -> books.countByAuthorName("Robert Martin")));
        runs.add(measure("search(PROGRAMMING, 2010) [JPQL]", () -> books.search(Genre.PROGRAMMING, 2010)));
        runs.add(measure("findByPublisherNameOrderByYear(\"Addison-Wesley\") [variant 1]",
                () -> books.findByPublisherNameOrderByYear("Addison-Wesley")));
        return runs;
    }

    /** Task 3.2: the bulk update — one UPDATE statement, no entities loaded. */
    @Transactional
    @CacheEvict(cacheNames = "books", allEntries = true)   // lab 13: a bulk UPDATE changes many cached DTOs
    public QueryRun archiveOlderThan(int year) {
        return measure("archiveOlderThan(" + year + ") [bulk]", () -> books.archiveOlderThan(year));
    }

    /**
     * Task 3.4: load every book and print its author's name.
     * Without the fetch join each distinct author is a separate SELECT: 1 + N statements.
     */
    @Transactional(readOnly = true)
    public NPlusOneRun nPlusOne(boolean fetchJoin) {
        String mode = fetchJoin ? "findAllWithAuthor() — join fetch" : "findAll() — lazy author";
        log.info("===== N+1 exercise: {} =====", mode);
        statistics.clear();
        List<Book> all = fetchJoin ? books.findAllWithAuthor() : books.findAll();
        List<String> lines = new ArrayList<>();
        for (Book book : all) {
            String line = book.getTitle() + " — " + book.getAuthor().getName();
            log.info("[N+1] {}", line);
            lines.add(line);
        }
        long statements = statistics.getPrepareStatementCount();
        log.info("===== {}: {} books, {} SQL statements =====", mode, all.size(), statements);
        return new NPlusOneRun(mode, all.size(), statements, lines);
    }

    private QueryRun measure(String method, Supplier<Object> call) {
        log.info("===== {} =====", method);
        statistics.clear();
        Object result = call.get();
        long statements = statistics.getPrepareStatementCount();
        Map<String, Object> shown = new LinkedHashMap<>();
        long rows;
        if (result instanceof Collection<?> c) {
            rows = c.size();
            shown.put("titles", c.stream().map(o -> ((Book) o).getTitle() + " (" + ((Book) o).getYear() + ")").toList());
        } else {
            rows = ((Number) result).longValue();
            shown.put("value", result);
        }
        log.info("===== {}: {} row(s), {} SQL statement(s) =====", method, rows, statements);
        return new QueryRun(method, rows, statements, shown);
    }

    public record QueryRun(String method, long rows, long sqlStatements, Map<String, Object> result) { }

    public record NPlusOneRun(String mode, int books, long sqlStatements, List<String> lines) { }
}
