# Movies API

A small REST API for listing, searching and adding movies. Built with Java 25 and Spring Boot.

The initial data comes from `movies-compact.json` and is stored in an H2 database (file mode), so the data stays between restarts.

> **TODO (draft notes):** Lines marked `TODO` are placeholders. Fill them in or delete them as the code takes shape. Remove this note before you hand it in.

---

## Contents

- [Tech stack](#tech-stack)
- [How to run](#how-to-run)
- [API](#api)
- [Architecture](#architecture)
- [Key decisions](#key-decisions)
- [Testing](#testing)
- [How I used AI](#how-i-used-ai)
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
| Tests | JUnit 5, Mockito, MockMvc |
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

The easiest way to try the API is Swagger UI (link above). The examples below use `curl`.

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/api/movies` | List all movies (summary fields) |
| `GET` | `/api/movies/search?q={term}` | Find movies that match a search term |
| `POST` | `/api/movies` | Add a new movie |

TODO: check paths and parameter names against the controller. Add a row if you add `GET /api/movies/{id}`.

### List all movies

```bash
curl http://localhost:8080/api/movies
```

Example response (`200 OK`):

```json
[
  {
    "id": 1,
    "title": "TODO",
    "year": 0
  }
]
```

TODO: which fields does the list show? The assignment says "relevant details", so say here what you chose and why (for example: id, title, year, genres). Is the list paginated?

### Search movies

```bash
curl "http://localhost:8080/api/movies/search?q=matrix"
```

- **Fields searched:** TODO (for example title only, or title + director + actors)
- **Matching:** TODO (for example case-insensitive "contains")
- **Empty or missing term:** TODO (`400 Bad Request` or return everything?)
- **No matches:** `200 OK` with an empty list `[]`

### Add a movie

```bash
curl -X POST http://localhost:8080/api/movies \
  -H "Content-Type: application/json" \
  -d '{
        "title": "TODO",
        "year": 0
      }'
```

Responses:

| Status | When |
|--------|------|
| `201 Created` | The movie was saved. The body contains the new movie with its `id`. No `Location` header yet (see Future improvements). |
| `400 Bad Request` | Validation failed, for example the title is blank |
| `409 Conflict` | TODO: only if you treat duplicates (same title + year?) as a conflict |

TODO: list the required and optional fields of `MovieRequest`.

### Errors

All errors go through `GlobalExceptionHandler` and have the same shape:

```json
TODO: paste a real error response here (for example ProblemDetail: type, title, status, detail)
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
    C->>S: search("matrix")
    S->>R: TODO: query method
    R-->>S: List<Movie>
    S-->>C: List<MovieResponse>
    C-->>Client: 200 OK
```

**Startup:** Flyway creates the schema, then a seeder loads `movies-compact.json` only if the movie table is empty, so restarts don't create duplicates. TODO: seeder class name.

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
| `MovieApiIntegrationTest` | `@SpringBootTest` + `RestTestClient`, real HTTP | The whole app with the seed data: list, search, POST, and the 400 `ProblemDetail` responses |
| `MovieControllerTest` | `@WebMvcTest` + MockMvc, mocked service | URL and JSON field names, validation rules and the `errors` map, `ProblemDetail` format |
| `MovieServiceTest` | `@DataJpaTest` with the seeder | Search matching (title, director, actors, genre, escaping), creating movies, trimming |
| `MovieSeederTest` | `@DataJpaTest` | All 20 movies seeded once, whitespace trimmed, content errors kept |
| `MovieRepositoryTest` | `@DataJpaTest` | Sort order, and that genres and actors load in the same query |

Tests use an in-memory H2 database, never the dev database in `./data`.

---

## How I used AI

The code was written by an AI agent (Claude Code), with me reviewing it and making the decisions. The details are in [docs/ai-log.md](docs/ai-log.md).

---

## Future improvements

Left out on purpose to keep the scope small:

- **First priority: updating movies** with `PUT /api/movies/{id}` (full replace, reusing `MovieRequest`). The seed data has errors that need a person to fix them: typos (`"Familty"`), wrong years and age limits outside KAVI (`8`, `15`). Without an update endpoint, they can only be fixed directly in the database.
- **High priority: `GET /api/movies/{id}`.** With it, `POST` could return a `Location` header pointing to the new movie, as REST convention expects. Today `POST` returns `201` and the movie in the body.
- `PATCH /api/movies/{id}` for partial updates and `DELETE /api/movies/{id}`
- **Paging and sorting** for `GET /api/movies` and search, with Spring Data's `Pageable` (`?page=0&size=20&sort=title`). Watch out for one Hibernate catch: the list query loads genres and actors in the same query (`@EntityGraph`), and Hibernate can't page that in SQL, since one movie spans several rows. It loads every movie and cuts out the page in memory instead (warning `HHH90003004`), which defeats the point. Instead, load a page of movie ids first, then fetch those movies with their genres and actors.
- Better search (more fields, full-text search)
- People as their own table: a `person` table (with details such as birth date) and a `movie_credit` join table with the role (`DIRECTOR`, `ACTOR`) and actor order. Requests refer to people by `personId`, so two people with the same name stay separate. This replaces the embedded `Person` value, where the same name is stored once per movie.
- PostgreSQL with Testcontainers for integration tests
- Authentication for write operations
- Docker image and a CI pipeline (GitHub Actions)
- TODO: anything else that comes up while building
