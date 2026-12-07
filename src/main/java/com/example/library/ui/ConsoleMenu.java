package com.example.library.ui;

import com.example.library.exception.LibraryException;
import com.example.library.model.Book;
import com.example.library.model.Loan;
import com.example.library.service.LibraryService;

import java.util.List;
import java.util.Scanner;

public class ConsoleMenu {
    private final LibraryService service;
    private final Scanner in = new Scanner(System.in);

    public ConsoleMenu(LibraryService service) {
        this.service = service;
    }

    public void run() {
        boolean running = true;
        while (running) {
            printMenu();
            String choice = in.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> addBook();
                    case "2" -> registerMember();
                    case "3" -> listBooks();
                    case "4" -> search();
                    case "5" -> checkOut();
                    case "6" -> returnBook();
                    case "7" -> showMemberLoans();
                    case "8" -> showOverdue();
                    case "0" -> running = false;
                    default -> System.out.println("Unknown option.");
                }
            } catch (LibraryException | IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        System.out.println("Goodbye!");
    }

    private void printMenu() {
        System.out.println("""

                ===== Library System =====
                1) Add book
                2) Register member
                3) List books
                4) Search books
                5) Check out a book
                6) Return a book
                7) Show a member's loans
                8) Show overdue loans
                0) Exit""");
        System.out.print("> ");
    }

    private String prompt(String label) {
        System.out.print(label + ": ");
        return in.nextLine();
    }

    private int promptInt(String label) {
        try {
            return Integer.parseInt(prompt(label).trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Please enter a whole number.");
        }
    }

    private void addBook() {
        Book b = service.addBook(prompt("Title"), prompt("Author"));
        System.out.println("Added: " + b);
    }

    private void registerMember() {
        System.out.println("Registered: " + service.registerMember(prompt("Name")));
    }

    private void listBooks() {
        List<Book> books = service.listBooks();
        if (books.isEmpty()) System.out.println("No books yet.");
        books.forEach(System.out::println);
    }

    private void search() {
        List<Book> results = service.search(prompt("Search"));
        if (results.isEmpty()) System.out.println("No matches.");
        results.forEach(System.out::println);
    }

    private void checkOut() {
        Loan loan = service.checkOut(promptInt("Book id"), promptInt("Member id"));
        System.out.println("Checked out. Due " + loan.getDueDate());
    }

    private void returnBook() {
        double fine = service.returnBook(promptInt("Book id"));
        System.out.println(fine > 0
                ? String.format("Returned late. Fine owed: $%.2f", fine)
                : "Returned. No fine.");
    }

    private void showMemberLoans() {
        List<Loan> loans = service.activeLoansFor(promptInt("Member id"));
        if (loans.isEmpty()) System.out.println("No active loans.");
        loans.forEach(System.out::println);
    }

    private void showOverdue() {
        List<Loan> overdue = service.overdueLoans();
        if (overdue.isEmpty()) System.out.println("Nothing overdue.");
        overdue.forEach(System.out::println);
    }
}
