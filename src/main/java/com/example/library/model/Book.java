package com.example.library.model;

public class Book {
    private int id;
    private final String title;
    private final String author;
    private boolean available = true;

    public Book(String title, String author) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be empty.");
        }
        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("Author cannot be empty.");
        }
        this.title = title.trim();
        this.author = author.trim();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    @Override
    public String toString() {
        return String.format("#%d \"%s\" by %s [%s]", id, title, author,
                available ? "available" : "checked out");
    }
}
