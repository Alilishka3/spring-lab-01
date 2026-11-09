package kz.iitu.springlab.catalog;

import jakarta.persistence.*;

import java.util.Objects;

/** A tag knows nothing about books: the many-to-many is owned by Book and stored in book_tag. */
@Entity
@Table(name = "tag")
public class Tag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String name;

    protected Tag() { }

    public Tag(String name) {
        this.name = name;
    }

    public Long getId() { return id; }
    public String getName() { return name; }

    /** Tags live in a HashSet, so equality is by the natural key, not by the generated id. */
    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Tag other && Objects.equals(name, other.name));
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(name);
    }

    @Override
    public String toString() {
        return "Tag{" + name + '}';
    }
}
