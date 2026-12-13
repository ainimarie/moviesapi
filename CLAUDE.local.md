# Personal preferences

> A file like this is usually not committed. It is committed for this assignment so reviewers can see how the AI was instructed.

## Communication style
- Keep explanations clear and short. Skip intros and recaps.
- Use a neutral tone. Don't say "please" and don't apologize.
- I know HTTP, REST and TypeScript/functional JS. Don't explain basics or obvious code.
- Explain only non-obvious things (JPA/Hibernate behavior, Spring magic, transactions, Java-specific gotchas): ELI5 analogy + small code example.
- When a TypeScript or functional JS comparison helps, include one.
- When giving commands to run, put them in the exact order to run them, with any required step first. Put notes and warnings before the commands, never after them: I run commands before reading the rest.

## AI log
- Log in batches: one row per completed plan step or finished batch of related work, not per small change. Skip trivial edits.
- Each row has a topic, what the AI did, and what the developer decided or changed. In "what the AI did", use 2–4 sentences: the main changes, which files or areas were touched, and why. Keep it factual.
- Add rows under the `## Implementation` section. No dates or session numbers needed.
- Never rewrite or remove earlier rows.

Example of the ELI5 format:
> **Flyway** is like a diary for the database. Each page (migration) is written once and never changed. On startup, Flyway reads the diary and applies any pages the database hasn't seen yet.
> ```sql
> -- src/main/resources/db/migration/V1__create_users.sql
> CREATE TABLE users (id BIGINT PRIMARY KEY, name VARCHAR(100) NOT NULL);
> ```
