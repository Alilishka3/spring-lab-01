package kz.iitu.springlab.lab13;

import kz.iitu.springlab.catalog.BookData;
import kz.iitu.springlab.catalog.BookService;
import kz.iitu.springlab.web.dto.BookResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.security.test.context.support.WithMockUser;

import static org.assertj.core.api.Assertions.assertThat;

/** Lab 13, task 1: the DTO is cached by id, and the update path evicts it. */
@SpringBootTest
class BookCacheTest {

    @Autowired
    private BookService books;

    @Autowired
    private CacheManager cacheManager;

    private Cache cache;
    private long id;

    @BeforeEach
    void setUp() {
        cache = cacheManager.getCache("books");
        assertThat(cache).isNotNull();
        cache.clear();
        id = books.find(null, org.springframework.data.domain.PageRequest.of(0, 1)).getContent().getFirst().getId();
    }

    @Test
    void secondReadIsServedFromTheCacheAndHoldsTheDto() {
        BookResponse first = books.byId(id);
        BookResponse second = books.byId(id);

        assertThat(second).isSameAs(first);                                  // no second query, same object
        assertThat(cache.get(id)).isNotNull();
        assertThat(cache.get(id).get()).isInstanceOf(BookResponse.class);    // the DTO, never the entity
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateEvictsTheEntry() {
        BookResponse before = books.byId(id);
        assertThat(cache.get(id)).isNotNull();

        books.update(id, new BookData(before.title(), before.author(), before.year(), before.genre(), before.isbn()));

        assertThat(cache.get(id)).isNull();
    }
}
