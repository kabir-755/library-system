package com.example.library.service;

import com.example.library.exception.BookNotAvailableException;
import com.example.library.exception.MemberLimitExceededException;
import com.example.library.exception.NotFoundException;
import com.example.library.model.Book;
import com.example.library.model.Loan;
import com.example.library.model.Member;
import com.example.library.repository.BookRepository;
import com.example.library.repository.LoanRepository;
import com.example.library.repository.MemberRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/** All business rules live here, independent of how data is stored or displayed. */
public class LibraryService {
    public static final int MAX_LOANS_PER_MEMBER = 3;
    public static final int LOAN_PERIOD_DAYS = 14;
    public static final double FINE_PER_DAY = 0.25;

    private final BookRepository books;
    private final MemberRepository members;
    private final LoanRepository loans;
    private final Clock clock; // injected so tests can control "today"

    public LibraryService(BookRepository books, MemberRepository members,
                          LoanRepository loans, Clock clock) {
        this.books = books;
        this.members = members;
        this.loans = loans;
        this.clock = clock;
    }

    public LibraryService(BookRepository books, MemberRepository members, LoanRepository loans) {
        this(books, members, loans, Clock.systemDefaultZone());
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    public Book addBook(String title, String author) {
        return books.save(new Book(title, author));
    }

    public Member registerMember(String name) {
        return members.save(new Member(name));
    }

    public Loan checkOut(int bookId, int memberId) {
        Book book = books.findById(bookId)
                .orElseThrow(() -> new NotFoundException("Book", bookId));
        Member member = members.findById(memberId)
                .orElseThrow(() -> new NotFoundException("Member", memberId));

        if (!book.isAvailable()) {
            throw new BookNotAvailableException(book.getTitle());
        }
        if (loans.findActiveByMember(memberId).size() >= MAX_LOANS_PER_MEMBER) {
            throw new MemberLimitExceededException(member.getName(), MAX_LOANS_PER_MEMBER);
        }

        book.setAvailable(false);
        books.save(book);
        LocalDate now = today();
        return loans.save(new Loan(bookId, memberId, now, now.plusDays(LOAN_PERIOD_DAYS)));
    }

    /** Returns the book and gives back the fine owed (0.0 if on time). */
    public double returnBook(int bookId) {
        Book book = books.findById(bookId)
                .orElseThrow(() -> new NotFoundException("Book", bookId));
        Loan loan = loans.findActiveByBook(bookId)
                .orElseThrow(() -> new NotFoundException("Active loan for book", bookId));

        loan.markReturned(today());
        loans.save(loan);
        book.setAvailable(true);
        books.save(book);
        return calculateFine(loan, today());
    }

    public double calculateFine(Loan loan, LocalDate asOf) {
        return loan.daysOverdue(asOf) * FINE_PER_DAY;
    }

    /** Case-insensitive match on title or author. */
    public List<Book> search(String query) {
        String q = query.toLowerCase(Locale.ROOT).trim();
        return books.findAll().stream()
                .filter(b -> b.getTitle().toLowerCase(Locale.ROOT).contains(q)
                          || b.getAuthor().toLowerCase(Locale.ROOT).contains(q))
                .collect(Collectors.toList());
    }

    public List<Book> listBooks() { return books.findAll(); }
    public List<Member> listMembers() { return members.findAll(); }

    public List<Loan> activeLoansFor(int memberId) {
        members.findById(memberId).orElseThrow(() -> new NotFoundException("Member", memberId));
        return loans.findActiveByMember(memberId);
    }

    public List<Loan> overdueLoans() {
        return loans.findAll().stream()
                .filter(l -> l.isActive() && l.daysOverdue(today()) > 0)
                .collect(Collectors.toList());
    }
}
