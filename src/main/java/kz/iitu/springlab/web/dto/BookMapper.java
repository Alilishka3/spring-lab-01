package kz.iitu.springlab.web.dto;

import kz.iitu.springlab.catalog.Book;
import kz.iitu.springlab.catalog.BookData;
import org.springframework.stereotype.Component;

import java.util.List;

/** The one place that knows both shapes. */
@Component
public class BookMapper {

    public BookData toData(BookRequest request) {
        return new BookData(request.title().trim(), request.author().trim(),
                request.year(), request.genre(), blankToNull(request.isbn()));
    }

    /** Reads author and publisher: the repository methods behind the API fetch them with an entity graph. */
    public BookResponse toResponse(Book book) {
        return new BookResponse(book.getId(), book.getTitle(),
                book.getAuthor() != null ? book.getAuthor().getName() : null,
                book.getPublisher() != null ? book.getPublisher().getName() : null,
                book.getYear(), book.getGenre(), book.getIsbn(), book.isArchived(), book.getCreatedAt());
    }

    public List<BookResponse> toResponseList(List<Book> books) {
        return books.stream().map(this::toResponse).toList();
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
