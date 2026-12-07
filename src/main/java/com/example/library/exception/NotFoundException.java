package com.example.library.exception;

public class NotFoundException extends LibraryException {
    public NotFoundException(String what, int id) {
        super(what + " #" + id + " not found.");
    }
}
