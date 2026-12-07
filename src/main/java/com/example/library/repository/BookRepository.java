package com.example.library.repository;

import com.example.library.model.Book;
import java.util.List;
import java.util.Optional;

public interface BookRepository {
    Book save(Book book);                 // assigns an id if the book is new
    Optional<Book> findById(int id);
    List<Book> findAll();
}
