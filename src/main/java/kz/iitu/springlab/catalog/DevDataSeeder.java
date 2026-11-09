package kz.iitu.springlab.catalog;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Task 2.2: seed data for development — 3 authors, 8 books, 4 tags, 3 publishers (variant 1).
 * Bloch and Martin own three books each; "Effective Java" and "Clean Code" carry two tags.
 * Runs in the default and dev profiles, never in prod; skips itself if the table is not empty.
 */
@Component
@Profile({"default", "dev"})
@Order(1)
public class DevDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DevDataSeeder.class);

    private final AuthorRepository authors;
    private final PublisherRepository publishers;
    private final TagRepository tags;
    private final BookRepository books;
    private final TransactionTemplate tx;

    public DevDataSeeder(AuthorRepository authors, PublisherRepository publishers,
                         TagRepository tags, BookRepository books, TransactionTemplate tx) {
        this.authors = authors;
        this.publishers = publishers;
        this.tags = tags;
        this.books = books;
        this.tx = tx;
    }

    @Override
    public void run(String... args) {
        if (books.count() > 0) {
            return;
        }
        tx.executeWithoutResult(status -> seed());
        log.info("[SEED] {} authors, {} publishers, {} tags, {} books",
                authors.count(), publishers.count(), tags.count(), books.count());
    }

    private void seed() {
        Tag java = tags.save(new Tag("java"));
        Tag classic = tags.save(new Tag("classic"));
        Tag craft = tags.save(new Tag("craftsmanship"));
        Tag epic = tags.save(new Tag("epic"));

        Publisher addison = publishers.save(new Publisher("Addison-Wesley", "Boston"));
        Publisher prentice = publishers.save(new Publisher("Prentice Hall", "Upper Saddle River"));
        Publisher allen = publishers.save(new Publisher("Allen & Unwin", "London"));

        Author bloch = new Author("Joshua Bloch", "USA");
        Author martin = new Author("Robert Martin", "USA");
        Author tolkien = new Author("J. R. R. Tolkien", "United Kingdom");

        Book effectiveJava = book(bloch, addison, "Effective Java", Genre.PROGRAMMING, 2018, "9780134685991");
        effectiveJava.addTag(java);
        effectiveJava.addTag(classic);
        book(bloch, addison, "Java Puzzlers", Genre.PROGRAMMING, 2005, "9780321336781").addTag(java);
        book(bloch, addison, "Java Concurrency in Practice", Genre.PROGRAMMING, 2006, "9780321349606").addTag(java);

        Book cleanCode = book(martin, prentice, "Clean Code", Genre.PROGRAMMING, 2008, "9780132350884");
        cleanCode.addTag(craft);
        cleanCode.addTag(classic);
        book(martin, prentice, "The Clean Coder", Genre.PROGRAMMING, 2011, "9780137081073").addTag(craft);
        book(martin, prentice, "Clean Architecture", Genre.PROGRAMMING, 2017, "9780134494166").addTag(craft);

        book(tolkien, allen, "The Hobbit", Genre.FANTASY, 1937, "9780547928227").addTag(epic);
        book(tolkien, allen, "The Fellowship of the Ring", Genre.FANTASY, 1954, "9780547928210").addTag(epic);

        authors.save(bloch);                     // CascadeType.ALL persists the books with their authors
        authors.save(martin);
        authors.save(tolkien);
    }

    private static Book book(Author author, Publisher publisher, String title, Genre genre, int year, String isbn) {
        Book book = new Book(title, genre, year, isbn);
        author.addBook(book);
        publisher.addBook(book);
        return book;
    }
}
