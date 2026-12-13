# AI log

How AI was used while building this project, written as the work happens. The agent writes the code; I write
the spec, the plan and the rules in AGENTS.md, review every diff, ask for changes or reject them, and make the
decisions and commits.

## Planning and setup

Brainstormed with Claude in the browser (a separate environment from the IDE) before writing any code, and
created the first drafts of the project documents there.

| Topic | What the AI did | What I decided / did |
|-------|-----------------|----------------------|
| Versions | Confirmed Java 25 is the current LTS and supported by recent Spring Boot | Chose Java 25 and a current Spring Boot, after the developers said they prefer fairly new versions |
| API docs | Suggested springdoc with Swagger UI | Added OpenAPI to the stack, so the API documents itself |
| Structure | Reviewed my agent's proposal of a folder per feature and request/response files | Kept package by feature (`movie/`) and separate DTOs |
| DTOs | Explained PUT (full replace) vs. PATCH (partial update) | One `MovieRequest` shared by POST and PUT, one `MovieResponse`; PATCH left for later |
| AGENTS.md | Adapted my practice AGENTS.md to this project and fixed rule conflicts (e.g. the secrets rule blocking the test profile) | Reviewed the changes, chose the package and handler names |
| settings.json | Narrowed the secret-file denies and added an "ask" rule for `git add` | Asked for PowerShell rules too, since the team's shell is unknown |
| README | Drafted it with Mermaid diagrams | Cut the architecture part down and made the wording impersonal |
| AI notes | Moved "How I used AI" to `docs/ai-notes.md` | Made it describe agent-driven coding honestly |
| Agent rules and Git setup | Added a naming rule to `AGENTS.md` and renamed abbreviated names in its examples. Moved the AI log rule to `CLAUDE.local.md` and changed it to batch logging with more detail. Extended `.gitignore` (env files, local settings, `WORKLOG.md`, H2 `data/`) and planned two initial commits. | Committed `CLAUDE.local.md` so reviewers can see it, with a note on why. Chose commits directly to `main` with no branches, since it's a solo assignment. Doing the Git commands myself. |

## Implementation

| Topic | What the AI did | What I decided / did |
|-------|-----------------|----------------------|
| Spec review against the seed data | Checked `movies-compact.json` (20 movies; fields `name, year, genres, ageLimit, rating, actors, director, synopsis`; ratings 2–5; mixed age limits `0, 7, 8, 12, 15, 16, 18`; 10 last names with leading spaces; genre typo `"Familty"`). Rewrote `docs/spec.md` sections 1–5: a reusable `Person` record, storage as embedded director plus element collections, validation rules, and search on `q` (title, director, actors) plus `genre`. Argued against a `role` field on `Person`, since the field name already says the role. | Mapped `name` to `title`. Asked for one `Person` reused for the director and actors, and accepted no `role` field after checking that a person who both directs and acts (Jim Henson in the seed) just appears in both places. Asked for widely used age limits (KAVI `0, 7, 12, 16, 18`). Split search into a general term and a genre filter. Decided that whitespace is cleaned in code, but wrong years and genre typos are left for a person to review. |
| Docs and repo housekeeping | Fixed the base package in `AGENTS.md` (`org.demo` to `fi.ainimarie`). Added OpenAPI to-dos under plan step 10 (document the allowed `ageLimit` and `rating` values, and seed values the API rejects). Added a "seed data is cleaned, not corrected" bullet to README Key decisions. Converted `mvnw.cmd` to CRLF and added `* text=auto` to `.gitattributes` after Git line-ending warnings. | Decided where to-dos go (plan sub-items for current scope, README for later). Asked to document the typo decision in the README. Approved the line-ending fixes. |
| Spec review: people as their own table | Explained how a `person` table with details such as birth date would work: a `movie_credit` join table carries the role (`DIRECTOR`, `ACTOR`) and actor order, instead of a role on the person. Pointed out that the API would then need to refer to existing people, either by `personId` or by find-or-create on the name. Added the design to README "Future improvements". | Kept the embedded `Person` for now, since the assignment doesn't need person details. Chose `personId` over name matching, so two people with the same name stay separate. |
| Plan review and test database | Reviewed `docs/plan.md` against `AGENTS.md` and found the clashes: tests and error handling came after the endpoints, `WebConfig` and a test database were missing, and the spec mapping was wrong. Reordered the plan and added testing rules to `AGENTS.md`. Added `src/test/resources/application-test.properties` (in-memory H2) and `@ActiveProfiles("test")` on the context test, then ran it to confirm it uses `jdbc:h2:mem:movies-test`. | Unit tests in every step, with the integration test last. Run tests after each bigger logic change. Error handling is done per endpoint step: write and review the code first, then add error handling and review it again. OpenAPI moved to the last coding step, and springdoc is added by me. The name of the field that lists invalid fields in a 400 is decided in the error-handling step. |
| Config and scope fixes | Set `spring.jpa.open-in-view=false` and explained why: lazy loading outside the service hides N+1 queries and holds a connection for the whole request. Moved the dev database back to `./data/movies` and updated `AGENTS.md`, the README and the property comments to match. Removed `PUT`, which was in the first drafts, from `docs/spec.md`, `docs/plan.md` and the README. Had added "replacing" to the README intro to match those drafts. | Chose `open-in-view=false`. Kept the dev database in the project folder, since a fixed path only matters for production. Limited scope to the assignment (list, search, add). Made updating movies the first future improvement, because seed data errors can't be fixed through the API without it. |
| Step 2: entity and migration | Proposed the code for review first, then wrote `V1__create_movie_tables.sql` (`movie`, `movie_genre`, `movie_actor`), the `Movie` entity, a `Person` record as `@Embeddable` and `MovieRepository`. Used `release_year` because `YEAR` is reserved in H2, and `@OrderColumn` on both lists to keep actor order and avoid `MultipleBagFetchException` later. Wrote two `@DataJpaTest` tests (all fields round-trip with order kept; only required fields). The first run failed until `@Autowired` was added to the test constructor. | Approved the proposed code and test cases before they were written. Reviewed and committed. |

## What I would do differently

- **Cross-model review:** at work I review changes with a couple of different models (for example Claude and GitHub Copilot) and look at where they disagree. Copilot isn't available on my personal machine, so here reviews used Claude models only (switching with `/model`).
