# AGENTS.md

## Project
- Spring Boot 4.2, Java 25, Maven (use the wrapper).
- Base package: `fi.ainimarie.moviesapi`
- Stack: Web MVC (REST), Spring Data JPA, H2 (file mode), Flyway, Bean Validation, springdoc OpenAPI (Swagger UI).

## Commands (Windows)
- Build: `.\mvnw.cmd clean verify`
- Run: `.\mvnw.cmd spring-boot:run`
- Test: `.\mvnw.cmd test`

## Code conventions
- Follow clean code naming: names say what something is or does, no abbreviations or single letters (except loop indexes).
  - Fields/params name their type or role: `movieService`, `movieRepository`, `request`, not `service`, `repo`, `req`.
  - Methods are verbs that describe the action: `findById`, `createMovie`, not `get`, `handle`, `doIt`.
  - Booleans read as questions: `isWatched`, `hasRating`.
  - Prefer a clear long name over a comment explaining a short one.
- Organize packages by feature: `movie/MovieController`, `movie/MovieService`, `movie/MovieRepository`.
- The `/api` prefix is added centrally in `common/WebConfig` (`addPathPrefix` limited to the base package). Controllers map only their own path, e.g. `@RequestMapping("/movies")` → `/api/movies`. Never write `/api` in a controller.
- Layering: Controller → Service → Repository. A controller never calls a repository directly.
  ```java
  // Wrong: controller talks to the repository
  @GetMapping("/{id}") Movie findById(@PathVariable Long id) { return movieRepository.findById(id).orElseThrow(); }

  // Right: controller → service → repository
  @GetMapping("/{id}") MovieResponse findById(@PathVariable Long id) { return movieService.findById(id); }
  ```
- Use constructor injection only. No `@Autowired` on fields.
- Use Java `record`s for DTOs, with separate request and response records. Don't expose JPA entities from controllers.
- Validate input with `@Valid` and constraints such as `@NotBlank` on request records.
- Throw the shared exceptions from `common` (`BadRequestException` → 400). When a 404 or 409 is first needed, add `NotFoundException` or `ConflictException` to `common` and map it in `GlobalExceptionHandler`. Don't create feature-specific exception classes. `GlobalExceptionHandler` never imports from feature packages.
- Change the schema only through new Flyway migrations (`V{n}__description.sql`). Never edit a migration that has already been applied. Set `spring.jpa.hibernate.ddl-auto=validate`.

```java
// DTO + validation
public record CreateMovieRequest(@NotBlank String title) {}

@RestController
@RequestMapping("/movies")
class MovieController {
    private final MovieService movieService;
    MovieController(MovieService movieService) { this.movieService = movieService; }

    @PostMapping
    MovieResponse createMovie(@Valid @RequestBody CreateMovieRequest request) {
        return movieService.createMovie(request);
    }
}
```

## Testing
- Use `@WebMvcTest` for controllers, `@DataJpaTest` for repositories, and `@SpringBootTest` only for full-flow tests.
- Add or update tests with every behavior change. Each plan step gets its unit tests (`@WebMvcTest`, `@DataJpaTest`, plain service tests). The end-to-end integration test (`@SpringBootTest`) is written last, as its own plan step.
- Run the tests after each bigger logic change, not only before committing. Run a single test class when that's enough.
- Tests never use the dev database (`./data/movies`). `@SpringBootTest` classes use `@ActiveProfiles("test")`, which switches to an in-memory H2 (`src/test/resources/application-test.properties`). `@DataJpaTest` uses an in-memory database by default.
- Before writing tests, list the planned test cases for review: name, scenario (given/when/then) and why it matters. Write them only after approval.
- Test real scenarios a client or the business would hit. No tests that only re-assert the mock setup or test the framework itself.

## Rules
- Make small, focused changes. Don't touch unrelated code.
- Ask before adding dependencies.
- Show proposed code changes for review before writing them to files.
- Never commit. Staging (`git add`) is allowed only after asking first.

## Plan
- Follow `docs/plan.md`. Work on one step at a time and don't start the next step until the current one is reviewed.
- When a step is done, tick its checkbox (`- [x]`). If the plan changes, update the file and mention it.

## Git
- Commit messages follow Conventional Commits: `type(scope): summary`
  - Types: `feat`, `fix`, `refactor`, `test`, `docs`, `chore`, `build`
  - Scope = feature package or area: `movie`, `common`, `db`, `deps`
  - Summary: imperative, lowercase, no period, max 72 chars
  - Body (optional): bullet list of what changed and why
  ```
  feat(movie): add search by title
  fix(db): correct title column length in V1 migration
  docs: add run instructions to README
  ```
- One logical change per commit. Code and its tests go in the same commit.
- Run `.\mvnw.cmd test` before committing. Don't commit failing tests.
- Don't commit generated or local files (`target/`, `.idea/`, `.env*`, `.claude/settings.local.json`, `data/`, `WORKLOG.md`).
- Branches: solo assignment, so commit directly to `main`. Keep `main` buildable: one plan step per commit, with passing tests.
  (In a team project, use `feat/<short-name>` or `fix/<short-name>` branches and pull requests.)
- Never rewrite pushed history (`push --force`, `rebase` of shared branches).
- Agents: never commit or push. Stage only after asking, then propose a commit message in this format.

## Scope and secrets
- Stay inside this project folder. Don't read or change files outside it.
- Never read or print secret files: `.env*`, `application-prod*.properties` / `application-prod*.yml`, keystores (`*.jks`, `*.p12`), keys (`*.pem`, `*.key`). `application.properties` and `application-test.properties` are fine to read.
- Don't hardcode secrets. Read them from environment variables:
  ```properties
  # application.properties
  api.key=${API_KEY}
  ```
- These rules are enforced in `.claude/settings.json`. Don't try to work around a blocked action. Ask instead.

## Token usage
- Search (grep/glob) before reading. Read only the files and line ranges you need.
- Don't re-read files you already have in context.
- Don't run the full build or tests when a single test class is enough: `.\mvnw.cmd test -Dtest=MovieServiceTest`.
- Don't spawn subagents unless asked.
- Show only the changed code, not whole files.
