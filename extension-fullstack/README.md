# Library Management System — Full-Stack Extension

> **This is an optional layer built on top of the core LLD assignment.**
> The graded deliverable is the pure-Java project in `../library-management-system`,
> which demonstrates the OOP, SOLID, and design-pattern work the brief asks for
> (and which explicitly says *"Don't worry about persistence, databases, or external
> APIs at this stage"*). This folder adds a REST API, PostgreSQL persistence, Docker,
> and a React frontend so the same domain can be run as a real application.

A three-tier application:

| Tier | Stack |
|------|-------|
| Frontend | React 18 + Vite + React Router (custom CSS, no UI framework) |
| Backend | Spring Boot 3.3 · Spring Web · Spring Data JPA · Bean Validation · SLF4J |
| Database | PostgreSQL 16 (H2 in-memory available for quick local runs) |
| Packaging | Docker + Docker Compose (db + backend + frontend) |

---

## Run it — Option A: Docker (everything, one command)

Requires Docker Desktop.

```bash
cd extension-fullstack
docker compose up --build
```

Then open:
- **Frontend:** http://localhost:3000
- **API:** http://localhost:8080/api/books
- **Postgres:** localhost:5432 (db `library`, user `library`, password `library`)

The backend seeds a few books, patrons, and loans on first start so the UI isn't empty.

Stop and wipe the database volume:
```bash
docker compose down -v
```

## Run it — Option B: Local dev (no Docker)

**Backend** (uses an in-memory H2 database via the `local` profile — no Postgres needed):
```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

**Frontend** (Vite dev server, proxies `/api` to the backend on :8080):
```bash
cd frontend
npm install
npm run dev
```
Open http://localhost:5173.

To run the backend against a real Postgres instead, start one and use the default
profile (it reads `SPRING_DATASOURCE_*` env vars, defaulting to `localhost:5432`).

---

## REST API

Base path: `/api`

### Books
| Method | Path | Body | Description |
|--------|------|------|-------------|
| GET | `/books` | — | List all books |
| GET | `/books?q=clean` | — | Search title / author / ISBN / genre |
| GET | `/books/{isbn}` | — | Fetch one book |
| POST | `/books` | `BookRequest` | Add a book |
| PUT | `/books/{isbn}` | `BookUpdateRequest` | Update a book |
| DELETE | `/books/{isbn}` | — | Remove a book (blocked if copies are on loan) |

### Patrons
| Method | Path | Body | Description |
|--------|------|------|-------------|
| GET | `/patrons` | — | List patrons |
| GET | `/patrons/{id}` | — | Fetch one patron |
| POST | `/patrons` | `PatronRequest` | Register a patron |
| PUT | `/patrons/{id}` | `PatronRequest` | Update a patron |
| GET | `/patrons/{id}/history` | — | Borrowing history |

### Lending
| Method | Path | Body | Description |
|--------|------|------|-------------|
| GET | `/loans` | — | All loans |
| POST | `/loans/checkout` | `CheckoutRequest` | Check a book out (decrements availability) |
| POST | `/loans/{loanId}/return` | — | Return a loan (restores availability) |

### Example

```bash
# Add a book
curl -X POST http://localhost:8080/api/books \
  -H 'Content-Type: application/json' \
  -d '{"isbn":"978-1","title":"Refactoring","author":"Martin Fowler","publicationYear":2018,"genre":"Programming","totalCopies":2}'

# Check it out to a patron
curl -X POST http://localhost:8080/api/loans/checkout \
  -H 'Content-Type: application/json' \
  -d '{"isbn":"978-1","patronId":"PAT-xxxxxxxx"}'
```

Validation errors and domain errors return a consistent JSON shape:
```json
{ "timestamp": "...", "status": 409, "error": "Conflict", "message": "Book with ISBN 978-1 already exists" }
```

---

## Architecture

```
frontend (React/nginx :3000)
        │  HTTP /api/*
        ▼
backend (Spring Boot :8080)
   Controller → Service → JpaRepository
        │ JDBC
        ▼
PostgreSQL :5432
```

Backend layering:
- **controller/** — thin REST endpoints, validation, status codes
- **service/** — business rules (inventory math, duplicate checks, loan lifecycle), `@Transactional`, logging
- **repository/** — Spring Data JPA interfaces
- **entity/** — JPA `@Entity` mappings (Book, Patron, Loan)
- **dto/** — request/response records (the API never leaks entities)
- **mapper/** — entity ⇄ DTO conversion
- **exception/** — typed exceptions + `@RestControllerAdvice` global handler

Inventory is tracked with `totalCopies` / `availableCopies` counters: checkout decrements,
return increments, and a book can't be deleted while copies are out.

---

## Notes

- This extension intentionally simplifies the per-copy / multi-branch / reservation model
  from the core LLD project down to availability counters, which is the right granularity
  for a REST + relational schema. The core project remains the reference design.
- CORS is open to the Vite dev server and the Docker frontend origin.
- No secrets are committed; database credentials come from environment variables
  (with local-dev defaults).
