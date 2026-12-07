package com.example.library.repository;

import com.example.library.model.Loan;
import java.util.List;
import java.util.Optional;

public interface LoanRepository {
    Loan save(Loan loan);
    List<Loan> findActiveByMember(int memberId);
    Optional<Loan> findActiveByBook(int bookId);
    List<Loan> findAll();
}
