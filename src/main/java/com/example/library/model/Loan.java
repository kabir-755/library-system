package com.example.library.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Loan {
    private int id;
    private final int bookId;
    private final int memberId;
    private final LocalDate checkoutDate;
    private final LocalDate dueDate;
    private LocalDate returnDate; // null while still on loan

    public Loan(int bookId, int memberId, LocalDate checkoutDate, LocalDate dueDate) {
        this.bookId = bookId;
        this.memberId = memberId;
        this.checkoutDate = checkoutDate;
        this.dueDate = dueDate;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getBookId() { return bookId; }
    public int getMemberId() { return memberId; }
    public LocalDate getCheckoutDate() { return checkoutDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public boolean isActive() { return returnDate == null; }

    public void markReturned(LocalDate date) {
        this.returnDate = date;
    }

    /** Days past the due date as of the given date (0 if not overdue). */
    public long daysOverdue(LocalDate asOf) {
        LocalDate end = (returnDate != null) ? returnDate : asOf;
        return Math.max(0, ChronoUnit.DAYS.between(dueDate, end));
    }

    @Override
    public String toString() {
        return String.format("Loan #%d: book #%d, member #%d, due %s%s",
                id, bookId, memberId, dueDate, isActive() ? "" : " (returned " + returnDate + ")");
    }
}
