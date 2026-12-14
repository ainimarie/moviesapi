# Movies API

A small REST API for listing, searching and adding movies. Built with Java 25 and Spring Boot.

The initial data comes from `movies-compact.json` and is stored in an H2 database (file mode), so the data stays between restarts.

---

## Contents

- [Tech stack](#tech-stack)
- [How to run](#how-to-run)
- [API](#api)
- [Architecture](#architecture)
- [Key decisions](#key-decisions)
- [Testing](#testing)
- [How I used AI](#how-i-used-ai)
- [Known issues](#known-issues)
- [Future improvements](#future-improvements)

---

## Tech stack

| Area | Choice |
|------|--------|
| Language | Java 25 |
| Framework | Spring Boot 4.2 (Web MVC) |
| Persistence | Spring Data JPA (Hibernate), H2 in file mode |
| Schema | Flyway migrations |
| Validation | Bean Validation (`@Valid`, `@NotBlank`, ...) |
| API docs | springdoc OpenAPI + Swagger UI |
| Tests | JUnit 6, Mockito, MockMvc |
| Build | Maven (wrapper included) |

---

## How to run

**Requirements:** JDK 25. You don't need Maven installed, because the project includes the Maven wrapper.

Commands below are for Windows (PowerShell). On macOS/Linux use `./mvnw` instead of `.\mvnw.cmd`.

```powershell
# Run the app
.\mvnw.cmd spring-boot:run

# Run the tests
.\mvnw.cmd test

# Full build (compile + tests)
.\mvnw.cmd clean verify
```

When the app is running:

| What | URL |
|------|-----|
| API base | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |
| H2 console | http://localhost:8080/h2-console (JDBC URL `jdbc:h2:file:./data/movies`, empty user and password) |

**Database file:** `data/movies.mv.db` in the project folder. The path is relative to the working directory, so start the app from the project root (IntelliJ and the Maven wrapper do this by default). Delete the file to start over with a fresh database; the seed data is loaded again on the next start.

---

## API

Swagger UI (link above) is the full reference: every endpoint, field, allowed value and example. It's generated from the code, so it stays up to date. You can also send requests from there.

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/api/movies` | List all movies, sorted by title |
| `GET` | `/api/movies/search?q={term}&genre={genre}` | Search title, director and actors (`q`) and filter by genre. At least one is required. |
| `POST` | `/api/movies` | Add a movie. Returns `201` with the saved movie. |

### Errors

Errors are `ProblemDetail` responses (`application/problem+json`) from `GlobalExceptionHandler`. A failed validation adds an `errors` map from field to message:

```json
{
  "detail": "Some fields are invalid.",
  "status": 400,
  "title": "Bad Request",
  "errors": {
    "year": "must be between 1888 and next year",
    "title": "must not be blank",
    "rating": "must be less than or equal to 5"
  }
}
```

---

## Architecture

Code is organized **by feature**: everything about movies is in the `movie` package, and shared code is in `common`: error handling and `WebConfig`, which adds the `/api` prefix to every controller. Requests go Controller → Service → Repository, and JPA entities never leave the service layer.

```mermaid
flowchart LR
    Client([API client]) -- JSON --> C[MovieController]
    C -- MovieRequest --> S[MovieService]
    S -- Movie entity --> R[MovieRepository]
    R --> DB[(H2 file DB)]
    S -. MovieResponse .-> C
```

```mermaid
sequenceDiagram
    actor Client
    participant C as MovieController
    participant S as MovieService
    participant R as MovieRepository
    Client->>C: GET /api/movies/search?q=matrix
    C->>S: searchMovies("matrix", null)
    S->>R: searchMovies("%matrix%", null)
    R-->>S: List<Movie>
    S-->>C: List<MovieResponse>
    C-->>Client: 200 OK
```

**Startup:** Flyway creates the schema, then a seeder loads `movies-compact.json` only if the movie table is empty, so restarts don't create duplicates. The seeder is `MovieSeeder`.

### Key decisions

- **REST:** the use cases map directly to HTTP methods and are easy to try in Swagger UI.
- **H2 in file mode:** runs with one command and no install, and data survives restarts. The database lives in the project folder (`./data`), so run the app from the project root. Not meant for production, which would use a fixed path.
- **Flyway + `ddl-auto=validate`:** the schema is versioned SQL, and Hibernate only checks it.
- **One `MovieRequest` and one `MovieResponse` record:** separate request and response records keep the API independent of the entity. A future `PUT` can reuse `MovieRequest`.
- **Package by feature:** a new feature is a new package next to `movie`.
- **Seed data is cleaned, not corrected:** the seeder trims whitespace but keeps content as is. Typos (`"Familty"`), wrong years and non-standard age limits (`8`, `15`) need a person to review them. There is no update endpoint yet, see Future improvements.

### Adding a feature

Follow the `movie` package: a new Flyway migration, then entity, repository, request/response records, service, controller and tests. Conventions are in [AGENTS.md](AGENTS.md).

---

## Testing

```powershell
.\mvnw.cmd test                              # all tests
.\mvnw.cmd test -Dtest=MovieServiceTest      # one class
```

| Test class | Type | What it checks |
|------------|------|----------------|
| `MovieApiIntegrationTest` | `@SpringBootTest` + `RestTestClient`, real HTTP | The whole app with the seed data: list, search, POST, the 400 `ProblemDetail` responses, and the OpenAPI document |
| `MovieControllerTest` | `@WebMvcTest` + MockMvc, mocked service | URL and JSON field names, validation rules and the `errors` map, `ProblemDetail` format |
| `MovieServiceTest` | `@DataJpaTest` with the seeder | Search matching (title, director, actors, genre, escaping), creating movies, trimming |
| `MovieSeederTest` | `@DataJpaTest` | All 20 movies seeded once, whitespace trimmed, content errors kept |
| `MovieRepositoryTest` | `@DataJpaTest` | Sort order, and that genres and actors load in the same query |

Tests use an in-memory H2 database, never the dev database in `./data`.

---

## How I used AI

The code was written by an AI agent (Claude Code), with me reviewing it and making the decisions. The details are in [docs/ai-log.md](docs/ai-log.md).

---

## Known issues

Found in a code review and not fixed yet. All findings, with suggested fixes and status, are in [docs/code-review.md](docs/code-review.md).

- **The H2 console is always on** (`spring.h2.console.enabled=true` in `application.properties`). That's fine for local development, but it should move to a dev profile before the app is deployed anywhere.
- **The title sort depends on case.** H2 compares text by case, so a title that starts with a lowercase letter sorts after `Z`. Movies with the same title also come back in no fixed order. Fix: `ORDER BY LOWER(m.title), m.id`.
- **Lowercasing uses the JVM's default locale** (`MovieService`). On a Turkish-locale JVM, `"I"` becomes `"ı"`, and the search no longer matches the database's `LOWER`. Fix: `toLowerCase(Locale.ROOT)`.
- **The release year check uses the server's clock and time zone** (`Year.now()` in `ReleaseYear`), so tests can't control it. Fix: inject a `Clock`.
- **The seeder skips validation.** Seed values that are too long for a column would make startup fail with a generic database error.

---

## Future improvements

Left out on purpose to keep the scope small:

- **First priority: updating movies** with `PUT /api/movies/{id}` (full replace, reusing `MovieRequest`). The seed data has errors that need a person to fix them: typos (`"Familty"`), wrong years and age limits outside KAVI (`8`, `15`). Without an update endpoint, they can only be fixed directly in the database.
- **High priority: `GET /api/movies/{id}`.** With it, `POST` could return a `Location` header pointing to the new movie, as REST convention expects. Today `POST` returns `201` and the movie in the body.
- `PATCH /api/movies/{id}` for partial updates and `DELETE /api/movies/{id}`
- **Paging and sorting** for `GET /api/movies` and search, with Spring Data's `Pageable` (`?page=0&size=20&sort=title`). The list query joins genres and actors, which Hibernate can only page in memory (`HHH90003004`), so load a page of movie ids first, then those movies (see [docs/code-review.md](docs/code-review.md), finding 5).
- Better search (more fields, full-text search)
- People as their own table: a `person` table (with details such as birth date) and a `movie_credit` join table with the role (`DIRECTOR`, `ACTOR`) and actor order. Requests refer to people by `personId`, so two people with the same name stay separate. This replaces the embedded `Person` value, where the same name is stored once per movie.
- PostgreSQL with Testcontainers for integration tests
- Authentication for write operations
- Docker image and a CI pipeline (GitHub Actions)
