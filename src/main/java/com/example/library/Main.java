package com.example.library;

import com.example.library.repository.InMemoryBookRepository;
import com.example.library.repository.InMemoryLoanRepository;
import com.example.library.repository.InMemoryMemberRepository;
import com.example.library.service.LibraryService;
import com.example.library.ui.ConsoleMenu;

public class Main {
    public static void main(String[] args) {
        LibraryService service = new LibraryService(
                new InMemoryBookRepository(),
                new InMemoryMemberRepository(),
                new InMemoryLoanRepository());

        // Demo data so you can try the menu right away
        service.addBook("Clean Code", "Robert C. Martin");
        service.addBook("Effective Java", "Joshua Bloch");
        service.addBook("Introduction to Algorithms", "Thomas H. Cormen");
        service.addBook("The Pragmatic Programmer", "Andrew Hunt");
        service.registerMember("Alex");

        new ConsoleMenu(service).run();
    }
}
