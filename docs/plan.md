# Plan

Work through one step at a time. Tick a step only when it works and is committed.
Endpoint details and acceptance checks are in [spec.md](spec.md) (steps 3–8 map to its sections 1–5).

- [ ] 1. Project setup: Spring Initializr (Java 25), dependencies, app starts
- [ ] 2. `Movie` entity and Flyway migration
- [ ] 3. Seed the database from `movies-compact.json` on startup
- [ ] 4. `GET /api/movies`: list all movies
- [ ] 5. `GET /api/movies/search`: search by a search term
- [ ] 6. `POST /api/movies`: add a movie with validation
- [ ] 7. `PUT /api/movies/{id}`: replace a movie
- [ ] 8. Error handling (400, 404)
- [ ] 9. Tests
- [ ] 10. OpenAPI / Swagger UI
  - [ ] Describe allowed values in the schema: `ageLimit` (KAVI: 0 = S, 7, 12, 16, 18), `rating` (1–5)
  - [ ] Note that seed data may hold values the API rejects (`ageLimit` 8/15, genre typos); fix them with `PUT`
- [ ] 11. README and AI log final pass
