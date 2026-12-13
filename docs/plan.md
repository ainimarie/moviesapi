# Plan

Work through one step at a time. Tick a step only when it works and is committed.
Endpoint details and acceptance checks are in [spec.md](spec.md). Spec section 1 (Data) covers steps 2–3 and the validation in steps 5–6. Sections 2–4 (one per endpoint) match steps 4–6.

**Each endpoint step:** write the code → review → add validation and error handling → review → unit tests pass → commit.
The shared error handling (`GlobalExceptionHandler`, `ProblemDetail` format) is set up in step 5. The name of the field that lists invalid fields is decided in step 6, where validation first produces field errors.

- [x] 1. Project setup: Spring Initializr (Java 25), dependencies, in-memory test database, app starts
- [x] 2. `Movie` entity, `Person` embeddable and Flyway migration (`@DataJpaTest`)
- [x] 3. Seed the database from `movies-compact.json` on startup, trimming strings
- [x] 4. `common/WebConfig` (`/api` prefix) and `GET /api/movies`: list all movies
- [x] 5. `GET /api/movies/search`
  - [x] Search by `q` and `genre`
  - [x] 400 when both are missing or blank (`GlobalExceptionHandler`, `ProblemDetail`)
- [x] 6. `POST /api/movies`: add a movie, then validation (400)
  - [x] `Location` header: left out, since `GET /api/movies/{id}` is out of scope (see README "Future improvements")
  - [x] Invalid fields: an `errors` map from field path to message (see spec "Errors")
  - [x] Validation tests for inputs that crashed with a 500: `"genres": [" "]`, `"actors": [null]`, a director or actor with blank names, a missing `title` or `year`
- [x] 7. Integration test: one `@SpringBootTest` covering the main flows end to end
  - [x] Include `GET /api/movies/search` with no parameters returning a 400 `ProblemDetail` (the unit tests only cover the service and the handler separately)
- [x] 8. OpenAPI / Swagger UI (springdoc)
  - [x] Describe allowed values in the schema: `ageLimit` (KAVI: 0 = S, 7, 12, 16, 18), `rating` (1–5)
  - [x] Note that seed data may hold values the API rejects (`ageLimit` 8/15, genre typos), and that there is no update endpoint yet
- [ ] 9. README and AI log final pass
