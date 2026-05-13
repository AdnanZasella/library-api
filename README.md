# Library API

A RESTful library management API built with Spring Boot — developed as a multi-part exam project focusing on correct architecture, testability, and robustness under load.

---

## Tech Stack

| Technology | Purpose |
|---|---|
| Spring Boot 3.5 | Framework |
| Spring Data JPA | ORM / Repository layer |
| H2 Database | In-memory database |
| Hibernate Validator | Input validation |
| OpenAPI / Swagger | API documentation |
| Lombok | Boilerplate reduction |
| JUnit 5 + TestRestTemplate | Integration testing |

---

## Architecture

```
Controller → Service → Repository
```

- No business logic in controllers
- Repositories are only accessed from services
- Entities are never exposed directly — DTOs are used throughout
- Global exception handling with correct HTTP status codes

---

## API Endpoints

### Books — v1

| Method | Endpoint | Description | Status |
|---|---|---|---|
| `POST` | `/api/v1/books` | Create a book | `201 Created` |
| `GET` | `/api/v1/books` | Get all books | `200 OK` |
| `GET` | `/api/v1/books/{id}` | Get book by ID | `200 / 404` |

### Books — v2

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/v2/books` | Get all books with `available` field, wrapped in `{ data, version }` |

### Authors

| Method | Endpoint | Description | Status |
|---|---|---|---|
| `POST` | `/api/v1/authors` | Create an author | `201 Created` |
| `GET` | `/api/v1/authors/{id}` | Get author by ID | `200 / 404` |
| `GET` | `/api/v1/authors/{id}/books` | Get all books by author | `200 / 404` |

### Loans

| Method | Endpoint | Description | Status |
|---|---|---|---|
| `POST` | `/api/v1/loans` | Create a loan | `201 / 400 / 404` |
| `GET` | `/api/v1/loans` | Get all loans | `200 OK` |

**Business rule:** A book can only have one active loan. Attempting to loan an already-loaned book returns `400 Bad Request`.

---

## Data Model

```
Author (1) ──── (N) Book (1) ──── (1) Loan
```

- `Author` has a `@OneToMany` relationship to `Book`
- `Book` has a `@ManyToOne` back to `Author`
- `Loan` has a `@OneToOne` relationship with `Book`
- `loanDate` is set automatically on creation
- `returnDate` can be null (active loan)

---

## Running the Application

```bash
./mvnw spring-boot:run
```

| Resource | URL |
|---|---|
| Swagger UI | http://localhost:8080/swagger-ui.html |
| H2 Console | http://localhost:8080/h2-console |

---

## Testing

```bash
./mvnw test
```

Integration tests use `@SpringBootTest` with `TestRestTemplate` and cover:

- Create Author + Book
- Create Loan
- Attempt to loan an already-loaned book → `400`
- Fetch resources that don't exist → `404`

Each test is independent — the database is cleared between tests.

---

## Concurrency

The system handles race conditions where multiple users attempt to loan the same book simultaneously.

**Solution:** Optimistic locking via `@Version` on the `Book` entity. Concurrent requests all proceed, but only one succeeds — the others receive an `OptimisticLockException` and their transactions are rolled back. This avoids the queue bottleneck of pessimistic locking.

Verified with a concurrency test using `ExecutorService` simulating 100 simultaneous loan requests — only one loan is created.

---

## Scalability Reflection

**Under high load**, requests queue up against the server. Spring Boot handles them via a thread pool — if all threads are busy, requests wait or time out.

**The bottleneck** is typically the database. Each `POST /api/v1/loans` requires at least two database calls — one to fetch the book and one to save the loan. Under many concurrent users, this becomes significant.

**Optimistic locking** reduces database pressure by avoiding row-level locks. Threads compete without waiting, and only one wins per conflict.

**Caching** (e.g. Redis) would benefit endpoints like `GET /api/v1/books`, where the same data is read frequently but changes rarely — serving responses directly from cache without hitting the database.
