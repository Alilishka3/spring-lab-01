package kz.iitu.springlab.catalog;

/** What the web layer hands to the service to create or replace a book: plain values, no entity. */
public record BookData(String title, String author, int year, Genre genre, String isbn) { }
