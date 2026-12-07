package com.example.library.exception;

public class BookNotAvailableException extends LibraryException {
    public BookNotAvailableException(String title) {
        super("\"" + title + "\" is already checked out.");
    }
}
