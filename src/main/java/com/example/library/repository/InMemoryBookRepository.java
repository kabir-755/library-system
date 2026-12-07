package com.example.library.repository;

import com.example.library.model.Book;
import java.util.*;

public class InMemoryBookRepository implements BookRepository {
    private final Map<Integer, Book> books = new LinkedHashMap<>();
    private int nextId = 1;

    @Override
    public Book save(Book book) {
        if (book.getId() == 0) {
            book.setId(nextId++);
        }
        books.put(book.getId(), book);
        return book;
    }

    @Override
    public Optional<Book> findById(int id) {
        return Optional.ofNullable(books.get(id));
    }

    @Override
    public List<Book> findAll() {
        return new ArrayList<>(books.values());
    }
}
