package kz.iitu.springlab.catalog;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

/**
 * Lab 8: the book is now an entity. It cannot stay a record: JPA needs a no-argument
 * constructor, a non-final class it can proxy, and mutable fields it can set on load.
 * Book is the owning side of all three associations: the foreign keys live in its table
 * (author_id, publisher_id) and it declares the join table book_tag.
 */
@Entity
@Table(name = "book")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Genre genre;

    private int year;

    @Column(length = 13)
    private String isbn;                          // kept from lab 6 (variant 1: ISBN constraint)

    private boolean archived;

    @Column(name = "created_at", updatable = false)
    private Instant createdAt = Instant.now();

    @Version
    private long version;

    // the owning side of book–author: this column is the foreign key
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id")
    private Author author;

    // variant 1: the owning side of book–publisher
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "publisher_id")
    private Publisher publisher;

    // the owning side of book–tag: it declares the join table
    @ManyToMany
    @JoinTable(name = "book_tag",
               joinColumns = @JoinColumn(name = "book_id"),
               inverseJoinColumns = @JoinColumn(name = "tag_id"))
    private Set<Tag> tags = new HashSet<>();

    protected Book() { }                          // JPA needs this one

    public Book(String title, Genre genre, int year) {
        this.title = title;
        this.genre = genre;
        this.year = year;
    }

    public Book(String title, Genre genre, int year, String isbn) {
        this(title, genre, year);
        this.isbn = isbn;
    }

    public void addTag(Tag tag) {
        tags.add(tag);
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public Genre getGenre() { return genre; }
    public int getYear() { return year; }
    public String getIsbn() { return isbn; }
    public boolean isArchived() { return archived; }
    public Instant getCreatedAt() { return createdAt; }
    public long getVersion() { return version; }
    public Author getAuthor() { return author; }
    public Publisher getPublisher() { return publisher; }
    public Set<Tag> getTags() { return tags; }

    // setters only for the fields a user may change
    public void setTitle(String title) { this.title = title; }
    public void setGenre(Genre genre) { this.genre = genre; }
    public void setYear(int year) { this.year = year; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public void setArchived(boolean archived) { this.archived = archived; }

    // package-private: called by Author.addBook / Publisher.addBook, which keep both sides in step
    void setAuthor(Author author) { this.author = author; }
    void setPublisher(Publisher publisher) { this.publisher = publisher; }

    /** No associations here: printing them over a bidirectional link would recurse. */
    @Override
    public String toString() {
        return "Book{id=" + id + ", title='" + title + "', genre=" + genre + ", year=" + year + '}';
    }
}
