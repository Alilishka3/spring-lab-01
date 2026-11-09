package kz.iitu.springlab.catalog;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Variant 1: a Publisher entity with @OneToMany to books.
 * Like Author it is the inverse side; the foreign key publisher_id lives in the book table.
 */
@Entity
@Table(name = "publisher")
public class Publisher {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(length = 60)
    private String city;

    @OneToMany(mappedBy = "publisher")
    private List<Book> books = new ArrayList<>();

    protected Publisher() { }

    public Publisher(String name, String city) {
        this.name = name;
        this.city = city;
    }

    public void addBook(Book book) {
        books.add(book);
        book.setPublisher(this);
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getCity() { return city; }
    public List<Book> getBooks() { return books; }

    @Override
    public String toString() {
        return "Publisher{id=" + id + ", name='" + name + "'}";
    }
}
