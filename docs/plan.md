# Plan

Work through one step at a time. Tick a step only when it works and is committed.
Endpoint details and acceptance checks are in [spec.md](spec.md). Spec section 1 (Data) covers steps 2–3 and the validation in steps 5–6. Sections 2–4 (one per endpoint) match steps 4–6.

**Each endpoint step:** write the code → review → add validation and error handling → review → unit tests pass → commit.
The shared error handling (`GlobalExceptionHandler`, `ProblemDetail` format, the name of the field that lists invalid fields) is set up the first time it's needed, in step 5.

- [x] 1. Project setup: Spring Initializr (Java 25), dependencies, in-memory test database, app starts
- [x] 2. `Movie` entity, `Person` embeddable and Flyway migration (`@DataJpaTest`)
- [x] 3. Seed the database from `movies-compact.json` on startup, trimming strings
- [x] 4. `common/WebConfig` (`/api` prefix) and `GET /api/movies`: list all movies
- [ ] 5. `GET /api/movies/search`: search by `q` and `genre`, then 400 for missing parameters
- [ ] 6. `POST /api/movies`: add a movie, then validation (400)
  - [ ] Decide on the `Location` header: `GET /api/movies/{id}` is out of scope, so the link would return 404
- [ ] 7. Integration test: one `@SpringBootTest` covering the main flows end to end
- [ ] 8. OpenAPI / Swagger UI (springdoc)
  - [ ] Describe allowed values in the schema: `ageLimit` (KAVI: 0 = S, 7, 12, 16, 18), `rating` (1–5)
  - [ ] Note that seed data may hold values the API rejects (`ageLimit` 8/15, genre typos), and that there is no update endpoint yet
- [ ] 9. README and AI log final pass
