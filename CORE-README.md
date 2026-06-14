# Library Management System (Java · LLD)

A console-based **Library Management System** built to demonstrate Object-Oriented
design, **SOLID** principles, and classic **design patterns**. Per the assignment
brief, there is **no database or external API** — state lives in in-memory Java
collections behind repository interfaces, so a persistent store can be dropped in
later without touching business logic.

---

## Table of Contents
1. [Features](#features)
2. [Tech Stack](#tech-stack)
3. [Build & Run](#build--run)
4. [Architecture](#architecture)
5. [Class Diagram](#class-diagram)
6. [Design Patterns](#design-patterns)
7. [SOLID Principles](#solid-principles)
8. [Sample Output](#sample-output)
9. [Testing](#testing)
10. [Future Extensions](#future-extensions)

---

## Features

### Core requirements
- **Book management** — add / update / remove books; search by **title, author, ISBN, or genre**.
- **Patron management** — register / update members; track per-patron **borrowing history**.
- **Lending** — **checkout** and **return** of physical copies with due dates.
- **Inventory** — availability tracked per physical **copy**, so available vs. borrowed counts are always exact.

### Optional extensions (all implemented)
- **Multi-branch support** — copies belong to branches; copies can be **transferred** between branches.
- **Reservation system** — patrons queue (FIFO) for unavailable books and are **notified** when a copy frees up.
- **Recommendation system** — pluggable algorithms: **genre-based, author-based, popularity-based**.

---

## Tech Stack
| Concern | Choice |
|---|---|
| Language | Java 21 |
| Build | Maven |
| Logging | SLF4J + Logback |
| Testing | JUnit 5 |
| Persistence | In-memory (`HashMap`-backed repositories) — by design |

---

## Build & Run

```bash
# Build (compiles, runs tests, produces a runnable fat-jar)
mvn clean package

# Run the end-to-end demo
java -jar target/library-management-system.jar
#   ── or ──
mvn -q exec:java
```

> The build pulls SLF4J/Logback/JUnit from Maven Central, so the first build needs internet access.

---

## Architecture

A layered design with dependencies pointing **inward toward abstractions**:

```
app/          → composition root (LibraryContext) + LibraryDemo entry point
service/      → business logic interfaces  ──┐
service/impl/ → business logic implementations │ depend on
repository/   → persistence interfaces  ◄──────┘ (interfaces, not impls)
repository/impl/ → in-memory implementations
model/        → domain entities (Book, Patron, BookCopy, Loan, Reservation, Branch)
search/       → SearchStrategy family          (Strategy pattern)
recommendation/ → RecommendationStrategy family (Strategy pattern)
observer/     → availability publish/subscribe  (Observer pattern)
factory/      → strategy factories              (Factory pattern)
exception/    → typed domain exceptions
util/         → IdGenerator
```

The key design decision is **modelling inventory at the copy level**: a `Book` is a
catalogue entry (one per ISBN), while each physical `BookCopy` has its own status
and branch. This single choice makes accurate inventory counts, multi-branch
transfers, and per-copy reservations all fall out naturally.

---

## Class Diagram

```mermaid
classDiagram
    direction LR

    class Book {
        -String isbn
        -String title
        -String author
        -int publicationYear
        -String genre
    }
    class BookCopy {
        -String copyId
        -String isbn
        -String branchId
        -CopyStatus status
    }
    class Patron {
        -String patronId
        -String name
        -String email
        -List~String~ borrowingHistory
    }
    class Branch {
        -String branchId
        -String name
    }
    class Loan {
        -String loanId
        -String copyId
        -String patronId
        -LocalDate dueDate
        -LocalDate returnDate
    }
    class Reservation {
        -String reservationId
        -String isbn
        -String patronId
        -ReservationStatus status
        -String heldCopyId
    }

    Book "1" o-- "many" BookCopy : has copies
    Branch "1" o-- "many" BookCopy : houses
    Patron "1" --> "many" Loan : borrows
    BookCopy "1" --> "0..1" Loan : checked out as
    Patron "1" --> "many" Reservation : reserves

    %% ---- Services depend on repository + strategy abstractions ----
    class BookService {
        <<interface>>
    }
    class LendingService {
        <<interface>>
    }
    class ReservationService {
        <<interface>>
    }
    class RecommendationService {
        <<interface>>
    }

    class SearchStrategy {
        <<interface>>
        +search(books, query)
    }
    class RecommendationStrategy {
        <<interface>>
        +recommend(borrowed, catalogue, limit)
    }
    class AvailabilitySubject {
        <<interface>>
        +subscribe(o)
        +notifyBookAvailable(e)
    }
    class AvailabilityObserver {
        <<interface>>
        +onBookAvailable(e)
    }
    class Repository~T,ID~ {
        <<interface>>
        +save(t)
        +findById(id)
        +findAll()
    }

    BookService ..> SearchStrategy : uses (Strategy)
    RecommendationService ..> RecommendationStrategy : uses (Strategy)
    ReservationService --|> AvailabilitySubject
    AvailabilitySubject o-- AvailabilityObserver : notifies (Observer)
    BookService ..> Repository : depends on (DIP)
    LendingService ..> ReservationService : triggers on return
```

*(GitHub renders Mermaid automatically.)*

---

## Design Patterns

Four patterns are used; the two required by the brief are **Strategy** and **Observer**.

### 1. Strategy — *search & recommendations*
`SearchStrategy` and `RecommendationStrategy` each define a family of interchangeable
algorithms. New behaviours (fuzzy search, year-based search, ML recommendations) are
added as **new classes**, never by editing existing code.
- `search/` → `TitleSearchStrategy`, `AuthorSearchStrategy`, `IsbnSearchStrategy`, `GenreSearchStrategy`
- `recommendation/` → `GenreBased…`, `AuthorBased…`, `PopularityBased…`

### 2. Observer — *reservation notifications*
`ReservationServiceImpl` is the **subject** (`AvailabilitySubject`). Notification
channels implement `AvailabilityObserver` and subscribe to it. When a reserved book
is returned, every subscribed channel is notified with a `BookAvailableEvent`.
- Observers: `EmailNotificationObserver`, `SmsNotificationObserver` — adding a push/Slack
  channel needs zero changes to the reservation logic.

### 3. Factory — *strategy creation*
`SearchStrategyFactory` and `RecommendationStrategyFactory` return the right strategy
for an enum, so callers never `new` a concrete strategy.

### 4. Repository — *persistence abstraction*
A generic `Repository<T, ID>` interface decouples services from storage. The current
implementations are `HashMap`-backed; a JDBC/JPA implementation would slot in at the
composition root only.

---

## SOLID Principles

| Principle | Where it shows up |
|---|---|
| **S**ingle Responsibility | Each service owns one concern (lending ≠ reservations ≠ recommendations); models hold data + invariants only. |
| **O**pen/Closed | New search / recommendation / notification behaviours are added as new classes — existing code is untouched. |
| **L**iskov Substitution | Any `SearchStrategy`, `AvailabilityObserver`, or `Repository` implementation is interchangeable wherever the interface is expected. |
| **I**nterface Segregation | Small focused interfaces (`LoanRepository`, `AvailabilityObserver`) rather than one fat “LibraryManager”. |
| **D**ependency Inversion | Services depend on repository/strategy **interfaces**; concrete wiring happens once in `LibraryContext` (the composition root). |

---

## Sample Output

Running the demo exercises every feature. Highlights:

```
==================== 6. RESERVATION + OBSERVER notifications ====================
Patron Carol reserved ISBN 978-0 (queue position 1)
Return: copy COPY-1 (ISBN 978-0) returned by patron PAT-2
Copy COPY-1 held for next reservation RES-1 (patron Carol)
EMAIL -> Carol <carol@example.com>: Good news! 'Clean Code' is now available...
SMS   -> Carol: 'Clean Code' is ready for pickup.
Patron PAT-3 claimed held copy COPY-1 for ISBN 978-0
```

---

## Testing

```bash
mvn test
```

JUnit 5 tests cover the highest-value flows:
- `LendingServiceTest` — checkout reduces availability, fails when unavailable, return restores it and records history.
- `ReservationObserverTest` — observers are notified exactly once; only the queued patron can claim the held copy.
- `SearchAndRecommendationTest` — all four search dimensions; genre recommendations exclude already-read books.

---

## Future Extensions

The repository abstraction and composition root were chosen so the system can grow
without rewrites:
- **Persistence**: implement `*Repository` against PostgreSQL (JDBC/JPA) and swap them in `LibraryContext`.
- **REST API**: wrap the existing services in Spring Boot controllers (the service layer is already framework-agnostic).
- **Web frontend**: a thin SPA over the REST API.

These are deliberately **out of scope** for this LLD assignment, which focuses on
OOP, SOLID, and design patterns.

---

## License
MIT
