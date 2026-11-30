package kz.iitu.springlab.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import kz.iitu.springlab.catalog.Book;
import kz.iitu.springlab.catalog.BookService;
import kz.iitu.springlab.catalog.Genre;
import kz.iitu.springlab.web.dto.BookMapper;
import kz.iitu.springlab.web.dto.BookRequest;
import kz.iitu.springlab.web.dto.BookResponse;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@Tag(name = "Books", description = "The catalogue of books")
@RestController
@RequestMapping("/api/books")
public class BookApiController {

    private final BookService service;
    private final BookMapper mapper;

    public BookApiController(BookService service, BookMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @Operation(summary = "One page of the catalogue, optionally of one genre (lab 8, task 4)",
            description = "page starts at 0; size defaults to 5; sort=property,asc|desc, e.g. sort=year,desc")
    @GetMapping                                                          // 200, or 400 on a bad sort
    public Page<BookResponse> list(
            @Parameter(description = "Only books of this genre", example = "PROGRAMMING")
            @RequestParam(required = false) Genre genre,
            @ParameterObject @PageableDefault(size = 5, sort = "title") Pageable pageable) {
        return service.find(genre, pageable).map(mapper::toResponse);
    }

    @Operation(summary = "The same request as a Slice: no total, no count query (lab 8, task 4.3)")
    @GetMapping("/slice")
    public Slice<BookResponse> slice(
            @ParameterObject @PageableDefault(size = 5, sort = "title") Pageable pageable) {
        return service.findSlice(pageable).map(mapper::toResponse);
    }

    @Operation(summary = "Books of one publisher (lab 8, variant 1)")
    @GetMapping("/by-publisher")                                         // 200, [] if nothing
    public List<BookResponse> byPublisher(
            @Parameter(description = "Exact publisher name", example = "Addison-Wesley")
            @RequestParam String name) {
        return mapper.toResponseList(service.findByPublisher(name));
    }

    @Operation(summary = "Search by a fragment of the title (lab 5, variant 1)")
    @GetMapping("/search")                                               // 200, [] if nothing
    public List<BookResponse> search(@RequestParam(defaultValue = "") String title) {
        return mapper.toResponseList(service.searchByTitle(title));
    }

    @Operation(summary = "Find a book by its identifier")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The book was found"),
            @ApiResponse(responseCode = "404", description = "No book with this id",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/{id}")                                                 // 200 or 404
    public BookResponse find(
            @Parameter(description = "Identifier of the book", example = "42")
            @PathVariable long id) {
        return service.byId(id);                                         // lab 13: served from the cache
    }

    @Operation(summary = "Create a book")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Created; the Location header holds the new URI"),
            @ApiResponse(responseCode = "400", description = "The body breaks a validation rule"),
            @ApiResponse(responseCode = "409", description = "The same title by the same author exists")
    })
    @PostMapping                                                         // 201 + Location
    public ResponseEntity<BookResponse> create(@Valid @RequestBody BookRequest request) {
        Book saved = service.create(mapper.toData(request));
        return ResponseEntity
                .created(URI.create("/api/books/" + saved.getId()))
                .body(mapper.toResponse(saved));
    }

    @Operation(summary = "Replace a book")
    @PutMapping("/{id}")                                                 // 200 or 404
    public BookResponse update(@PathVariable long id,
                               @Valid @RequestBody BookRequest request) {
        return mapper.toResponse(service.update(id, mapper.toData(request)));
    }

    @Operation(summary = "Delete a book")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Deleted"),
            @ApiResponse(responseCode = "404", description = "No book with this id (also on a repeated DELETE)")
    })
    @DeleteMapping("/{id}")                                              // 204 or 404
    public ResponseEntity<Void> delete(@PathVariable long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
