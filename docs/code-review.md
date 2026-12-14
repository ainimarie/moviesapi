# Code review: whole codebase

Reviewed after step 8 (commit `69bd36c`) in two ways: by an agent reading the whole codebase, and by the automated `/code-review high src`. No tests or app runs. I went through the findings and chose which ones go into the README "Known issues" and "Future improvements" sections.

**Scope:** all of `src/main` (Java, `application.properties`, `V1__create_movie_tables.sql`), `src/test/resources/application-test.properties`, and the test class and method names.
`movies-compact.json` was not checked. The tests are reviewed separately in [test-review.md](test-review.md).

**Overall:** the code follows the `AGENTS.md` conventions (layering, record DTOs, constructor injection, shared exceptions, `/api` prefix in `WebConfig`). The validation, `LIKE` escaping and `ProblemDetail` handling hold up.

## Findings

Most important first.

- **Found by:** *Agent read-through* = the review agent reading the whole codebase, *`/code-review high`* = the automated review, *Both* = found by both.
- **Status:** *Known issue* = listed in the README "Known issues" section and not fixed yet. *Accepted* = reviewed and kept as it is. *To fix* = to be fixed in a later change.

| # | Severity | Where | Finding | Suggested fix | Found by | Status |
|---|----------|-------|---------|---------------|----------|--------|
| 1 | Security (config) | `application.properties:10` | `spring.h2.console.enabled=true` is in the base config, and the credentials default to empty. The console can open any JDBC URL, so any deployment built from this config exposes arbitrary SQL and file access. | Move it to an `application-dev.properties` profile and leave it off in the base file. | Both | Known issue (on purpose: the app only runs locally) |
| 2 | Correctness | `MovieRepository.java:13`, `:27` | The title sort depends on case: H2 compares `VARCHAR` values by case, so a title that starts with a lowercase letter sorts after `Z`. Movies with the same title also come back in no fixed order. | `ORDER BY LOWER(m.title), m.id`, and the same in a `@Query` that replaces `findAllByOrderByTitleAsc`. | Both | Known issue |
| 3 | Correctness | `MovieService.java:47`, `:55` | `toLowerCase()` uses the JVM's default locale. On a Turkish or Azeri locale, `"I"` becomes `"ı"`, and the search (`q` and `genre`) no longer matches the database's `LOWER`. Example: `q=INDIANA` builds `%ındiana%` and returns nothing. | `toLowerCase(Locale.ROOT)` | Both | Known issue |
| 4 | Correctness | `MovieRequest.java:21`, `:25`, `:26` | Jackson's `ACCEPT_FLOAT_AS_INT` coercion runs before Bean Validation and cuts decimals off without an error. `POST {"title":"X","year":1995.9,"rating":4.9,"ageLimit":12.7}` returns 201 with year 1995, rating 4 and ageLimit 12. | `year`, `ageLimit`: none needed. `rating`: round to the nearest whole number (4.9 → 5), or accept decimal ratings (new Flyway migration for the column type, `BigDecimal` with `@DecimalMin`/`@DecimalMax`). | `/code-review high` | `year`, `ageLimit`: Accepted, whole numbers are expected, so 1995.9 → 1995 is fine. `rating`: To fix, 4.9 must not become 4. |
| 5 | Performance | `MovieRepository.java:12`, `:17` | `@EntityGraph({"genres", "actors"})` joins two collections, so each movie returns genres × actors rows. `@OrderColumn` keeps the result correct. It becomes a problem with paging (`HHH90003004`, paging in memory). | Load a page of ids first, then fetch those movies, or use `@BatchSize`. | Agent read-through | Covered by the paging note in README "Future improvements" |
| 6 | Nit (testability) | `ReleaseYear.java:37` | `Year.now()` uses the system clock and time zone, so tests can't control it. | Inject a `Clock` bean through the validator's constructor (Spring builds constraint validators as beans). | Agent read-through | Known issue |
| 7 | Nit | `MovieSeeder.java:41` | The seeder saves without validation. That's on purpose: seed data is kept as it is, as `MovieResponse` documents. Seed values too long for a column would still make startup fail with a generic database error. | Accept this for a fixed seed file, or check the lengths and log the movies that fail. | Agent read-through | Known issue |

## Not found

- No `AGENTS.md` convention violations.
- No N+1 queries: both read queries use `@EntityGraph`, and `open-in-view=false`.
- The `LIKE` input escapes `%`, `_` and `\`, and the query declares `ESCAPE '\'`.
- The earlier 500 cases (blank genre, `null` actor, blank names, missing title or year) are rejected with 400 and covered by tests.

## For the next reviewer

Points worth checking independently:

- How Hibernate renders `CONCAT` on H2 (`||` or `CONCAT()`), and whether a director with only one name stored can still be found by search. Only the seeder can store a partial director, so check `movies-compact.json`.
- Whether Jackson 3 accepts a `null` `year` in the seed file (`int` in `SeedMovie`) or fails.
