![Tests](https://github.com/kabir-755/library-system/actions/workflows/tests.yml/badge.svg)

# Library Management System

A console-based library system in Java demonstrating object-oriented design,
custom exceptions, a repository pattern, and unit testing with JUnit 5.

## Features
- Add books, register members, search by title/author
- Check out and return books with business rules:
  - max 3 active loans per member
  - 14-day loan period
  - $0.25/day overdue fine
- Custom exceptions (`BookNotAvailableException`, `MemberLimitExceededException`, `NotFoundException`)
- Repository interfaces separate business logic from storage
- Injectable `Clock` so date-dependent logic (due dates, fines) is fully testable

## Requirements
- JDK 17+
- Maven 3.8+

## Run
```bash
mvn compile exec:java
```

## Test
```bash
mvn test
```

## Architecture
```
model/        Book, Member, Loan (plain domain objects, encapsulated state)
exception/    LibraryException and specific subclasses
repository/   Interfaces + in-memory implementations
service/      LibraryService: all business rules
ui/           ConsoleMenu: input/output only, no business logic
```

`LibraryService` depends only on repository *interfaces*, so the storage layer
can be swapped (in-memory -> SQLite/JDBC) without touching the business logic.

## Next steps
- [ ] SQLite persistence via JDBC (`JdbcBookRepository`, etc.)
- [ ] JavaFX GUI or Spring Boot REST API
- [ ] Reservations / waitlists
- [ ] UML class diagram in `docs/`
