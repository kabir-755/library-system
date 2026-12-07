package com.example.library;

import com.example.library.exception.BookNotAvailableException;
import com.example.library.exception.MemberLimitExceededException;
import com.example.library.exception.NotFoundException;
import com.example.library.model.Book;
import com.example.library.model.Loan;
import com.example.library.model.Member;
import com.example.library.repository.*;
import com.example.library.service.LibraryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

class LibraryServiceTest {
    private static final LocalDate START = LocalDate.of(2026, 11, 1);

    private BookRepository books;
    private MemberRepository members;
    private LoanRepository loans;
    private LibraryService service;
    private Member alex;

    private static Clock clockOn(LocalDate date) {
        return Clock.fixed(date.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
    }

    private LibraryService serviceOn(LocalDate date) {
        return new LibraryService(books, members, loans, clockOn(date));
    }

    @BeforeEach
    void setUp() {
        books = new InMemoryBookRepository();
        members = new InMemoryMemberRepository();
        loans = new InMemoryLoanRepository();
        service = serviceOn(START);
        alex = service.registerMember("Alex");
    }

    @Test
    void checkOutMarksBookUnavailableAndSetsDueDate() {
        Book book = service.addBook("Clean Code", "Robert C. Martin");
        Loan loan = service.checkOut(book.getId(), alex.getId());

        assertFalse(book.isAvailable());
        assertEquals(START.plusDays(LibraryService.LOAN_PERIOD_DAYS), loan.getDueDate());
    }

    @Test
    void cannotCheckOutAlreadyBorrowedBook() {
        Book book = service.addBook("Clean Code", "Robert C. Martin");
        Member sam = service.registerMember("Sam");
        service.checkOut(book.getId(), alex.getId());

        assertThrows(BookNotAvailableException.class,
                () -> service.checkOut(book.getId(), sam.getId()));
    }

    @Test
    void memberCannotExceedLoanLimit() {
        for (int i = 0; i < LibraryService.MAX_LOANS_PER_MEMBER; i++) {
            Book b = service.addBook("Book " + i, "Author");
            service.checkOut(b.getId(), alex.getId());
        }
        Book extra = service.addBook("One too many", "Author");

        assertThrows(MemberLimitExceededException.class,
                () -> service.checkOut(extra.getId(), alex.getId()));
    }

    @Test
    void unknownBookOrMemberThrowsNotFound() {
        Book book = service.addBook("Clean Code", "Robert C. Martin");
        assertThrows(NotFoundException.class, () -> service.checkOut(999, alex.getId()));
        assertThrows(NotFoundException.class, () -> service.checkOut(book.getId(), 999));
    }

    @Test
    void returnOnTimeHasNoFineAndFreesTheBook() {
        Book book = service.addBook("Clean Code", "Robert C. Martin");
        service.checkOut(book.getId(), alex.getId());

        double fine = serviceOn(START.plusDays(10)).returnBook(book.getId());

        assertEquals(0.0, fine);
        assertTrue(book.isAvailable());
    }

    @Test
    void returnLateChargesPerDayFine() {
        Book book = service.addBook("Clean Code", "Robert C. Martin");
        service.checkOut(book.getId(), alex.getId());

        // 4 days past the 14-day loan period
        double fine = serviceOn(START.plusDays(LibraryService.LOAN_PERIOD_DAYS + 4))
                .returnBook(book.getId());

        assertEquals(4 * LibraryService.FINE_PER_DAY, fine, 0.0001);
    }

    @Test
    void returningABookThatIsNotOnLoanThrows() {
        Book book = service.addBook("Clean Code", "Robert C. Martin");
        assertThrows(NotFoundException.class, () -> service.returnBook(book.getId()));
    }

    @Test
    void overdueLoansListsOnlyLateActiveLoans() {
        Book b1 = service.addBook("Late Book", "A");
        Book b2 = service.addBook("Fresh Book", "B");
        service.checkOut(b1.getId(), alex.getId());

        LibraryService later = serviceOn(START.plusDays(20));
        later.checkOut(b2.getId(), alex.getId());

        assertEquals(1, later.overdueLoans().size());
        assertEquals(b1.getId(), later.overdueLoans().get(0).getBookId());
    }

    @Test
    void searchMatchesTitleOrAuthorCaseInsensitively() {
        service.addBook("Effective Java", "Joshua Bloch");
        service.addBook("Clean Code", "Robert C. Martin");

        assertEquals(1, service.search("JAVA").size());
        assertEquals(1, service.search("martin").size());
        assertTrue(service.search("python").isEmpty());
    }

    @Test
    void blankTitleIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.addBook("  ", "Someone"));
    }
}
