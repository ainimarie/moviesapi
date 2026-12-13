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
| | | |

## What I would do differently

- **Cross-model review:** at work I review changes with a couple of different models (for example Claude and GitHub Copilot) and look at where they disagree. Copilot isn't available on my personal machine, so here reviews used Claude models only (switching with `/model`).
