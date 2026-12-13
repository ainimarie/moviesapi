# How I used AI

I built this project with Claude Code (the CLI and the JetBrains plugin). The agent wrote the code. I made the decisions, set the rules it works under, and reviewed every change before keeping it.

## Who did what

| Me | The agent |
|----|-----------|
| Chose the stack and the design (REST, H2 file mode, Flyway, package by feature, DTOs) | Wrote the code, migrations and tests |
| Wrote the spec and plan in `docs/` | Proposed changes as diffs for review |
| Wrote the rules in `AGENTS.md` | Followed those rules |
| Reviewed every diff, asked for changes, and rejected the ones I didn't agree with | Explained code and concepts when I asked |
| Approved the planned test cases before they were written | Ran the build and tests |
| Made every commit myself | Never commits or pushes |

I only kept code that I understand and can explain.

## How the agent is set up

- **[AGENTS.md](../AGENTS.md):** the rules the agent follows in this repo: stack, layering, conventions, testing rules, and what it may not do (for example commit, add dependencies without asking, or read secret files). `CLAUDE.md` points to it.
- **`.claude/settings.json`:** enforces some of those rules with permissions.
- **[ai-log.md](ai-log.md):** a log per session of what the agent did and what I decided or changed.
- **Commits:** small and in Conventional Commits format, so the history shows how the project was built.

## Examples

TODO: 2 or 3 concrete cases, for example "the agent suggested X, I changed it to Y because Z", or a diff you rejected and why.
