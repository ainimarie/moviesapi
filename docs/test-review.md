# Test review

Reviewed after step 8 (commit `69bd36c`) against the `AGENTS.md` testing rules: real client or business scenarios, clear names, no duplicates or framework-only checks, and an integration test that covers the main flow. The tests were read, not run.

**Scope:** `MovieApiIntegrationTest`, `MovieControllerTest`, `MovieServiceTest`, `MovieSeederTest`, `MovieRepositoryTest`.

**Overall:** every test covers a real scenario, and none only re-asserts the mock setup. `MovieApiIntegrationTest` covers the main flow over real HTTP: list, search, search without parameters (400), add a movie that then shows up in the list and search, an invalid add that saves nothing, and the OpenAPI document.

## Findings

Status: *Open* = not decided yet.

| # | Where | Finding | Suggested fix | Status |
|---|-------|---------|---------------|--------|
| T1 | `MovieControllerTest.returnsProblemDetailWhenSearchIsRejected` | Almost the same as the integration test's `rejectsSearchWithoutParameters`, and it stubs the exception it then checks. | Optional cut, or keep it as a fast check that `GlobalExceptionHandler` turns `BadRequestException` into a 400 `ProblemDetail`. | Open |
| T2 | `MovieControllerTest.createsMovieFromJsonAndReturns201` | The `id` and `title` checks look like they only echo the mock. They actually catch a wrong JSON binding, because the stub returns `null` when the request doesn't match, but that isn't clear to a reader. | Add `then(movieService).should().createMovie(expectedRequest)`, so the test says what it checks. | Open |
| T3 | `MovieRepositoryTest.findsAllMoviesSortedByTitle` | The test also checks that genres and actors are loaded in the same query, but the name doesn't say so. | Rename to `findsAllMoviesSortedByTitleWithGenresAndActorsLoaded`. | Open |
| T4 | `MovieControllerTest.rejectsOutOfRangeNumbers` | `rating` is only checked with `.exists()`, while `year` and `ageLimit` check the exact message. | Check `"must be less than or equal to 5"`. | Open |
| T5 | `MovieControllerTest`, `postMovie` helper | The helper sits between two tests. | Move it below the last test, as in the other test classes. | Open |

## Not found

- No framework-only tests: the OpenAPI test checks the app's own title and `ageLimit` description, and the repository test checks the app's own `@EntityGraph`.
- `MovieServiceTest.combinesTermAndGenre` and the integration test's `searchesByTermAndGenre` use the same input, but they test different layers, so that's not a duplicate to remove.

## Coming up

- The `rating` decimals fix ([code-review.md](code-review.md), finding 4) needs its own test: 4.9 becomes 5, or is stored as 4.9.
