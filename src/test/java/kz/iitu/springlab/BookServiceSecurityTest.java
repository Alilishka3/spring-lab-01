package kz.iitu.springlab;

import kz.iitu.springlab.catalog.BookService;
import kz.iitu.springlab.service.BookNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.test.context.support.WithMockUser;

import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Lab 10, task 3.2: the @PreAuthorize rule on BookService works without any URL and any controller.
 * This is the case a URL rule would miss: code that calls the service directly.
 * Needs the springlab database running, like the application itself.
 */
@SpringBootTest
class BookServiceSecurityTest {

    @Autowired
    BookService books;

    @Test
    void nobodyLoggedInCannotDelete() {
        assertThrows(AuthenticationCredentialsNotFoundException.class, () -> books.delete(999_999));
    }

    @Test
    @WithMockUser(roles = "USER")
    void userCannotDelete() {
        assertThrows(AccessDeniedException.class, () -> books.delete(999_999));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminPassesTheCheck() {
        // the security check passes; the book does not exist, so the service itself answers
        assertThrows(BookNotFoundException.class, () -> books.delete(999_999));
    }
}
