package com.example.library.repository;

import com.example.library.model.Loan;
import java.util.*;
import java.util.stream.Collectors;

public class InMemoryLoanRepository implements LoanRepository {
    private final Map<Integer, Loan> loans = new LinkedHashMap<>();
    private int nextId = 1;

    @Override
    public Loan save(Loan loan) {
        if (loan.getId() == 0) {
            loan.setId(nextId++);
        }
        loans.put(loan.getId(), loan);
        return loan;
    }

    @Override
    public List<Loan> findActiveByMember(int memberId) {
        return loans.values().stream()
                .filter(l -> l.isActive() && l.getMemberId() == memberId)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Loan> findActiveByBook(int bookId) {
        return loans.values().stream()
                .filter(l -> l.isActive() && l.getBookId() == bookId)
                .findFirst();
    }

    @Override
    public List<Loan> findAll() {
        return new ArrayList<>(loans.values());
    }
}
