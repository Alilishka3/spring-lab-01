package kz.iitu.springlab.web.dto;

import kz.iitu.springlab.catalog.Genre;

import java.time.Instant;

/** What the contract promises to return. The entity itself never leaves the service layer's reach. */
public record BookResponse(
        Long id,
        String title,
        String author,
        String publisher,
        int year,
        Genre genre,
        String isbn,
        boolean archived,
        Instant createdAt) { }
