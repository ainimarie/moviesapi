# Spec: Movies API

A REST API for listing, searching and adding movies. JSON in and out. The data is seeded from `movies-compact.json` (20 movies).

## 1. Data

### Seeding

On startup, if the `movie` table is empty, load every movie from `movies-compact.json`. If it is not empty, do nothing (no duplicates on restart).

- JSON `name` maps to `title`. All other fields keep their JSON names.
- Trim every string (title, genres, names, synopsis). The seed has leading spaces in last names, e.g. `" Downey Jr."`.
- Do **not** correct content. Wrong years, typos (`"Familty"`) and non-standard age limits (`8`, `15`) are loaded as they are. A person has to review them; the API has no update endpoint yet (see README "Future improvements").
- The seed is not validated against the `MovieRequest` rules, so seeded movies may hold values the API would reject.

### `Person`

Reused for the director and the actors. There is no `role` field: the field name (`director` or `actors`) is the role.

| Field | Type | Rule |
|-------|------|------|
| `firstName` | string | required, not blank, max 100 chars |
| `lastName` | string | required, not blank, max 100 chars |

### `MovieRequest` (body for `POST`)

All strings are trimmed before validation, and a blank string becomes `null` (so a blank optional `synopsis` is saved as `null`, and a blank `title` fails `@NotBlank`).

| Field | Type | Rule |
|-------|------|------|
| `title` | string | required, not blank, max 255 chars |
| `year` | int | required, 1888 to next year |
| `genres` | list of strings | optional (default `[]`), each not blank, max 50 chars |
| `ageLimit` | int | optional, one of `0, 7, 12, 16, 18` (Finnish KAVI ratings, `0` = S / all ages) |
| `rating` | int | optional, 1 to 5 |
| `director` | `Person` | optional |
| `actors` | list of `Person` | optional (default `[]`), order is kept |
| `synopsis` | string | optional, max 2000 chars |

### `MovieResponse`

`id` plus all `MovieRequest` fields. Used by every endpoint.

### Storage

- `movie` table: scalar fields, plus `director_first_name` and `director_last_name` (`Person` as `@Embeddable`).
- `movie_actor` table: `@ElementCollection` of `Person`, with an order column.
- `movie_genre` table: `@ElementCollection` of strings.

### Errors

Errors use `ProblemDetail` JSON (`type`, `title`, `status`, `detail`, `instance`). A 400 for validation also has an `errors` map from field path to message, with one message per field:

```json
{ "type": "about:blank", "title": "Bad Request", "status": 400,
  "detail": "Some fields are invalid.", "instance": "/api/movies",
  "errors": { "title": "must not be blank", "actors[0].lastName": "must not be blank" } }
```

## 2. `GET /api/movies`: list all

- **Request:** no parameters.
- **Response:** `200 OK`, a JSON array of `MovieResponse`, sorted by title. No pagination (see README "Future improvements").
- **Checks:**
  - With the seed data loaded, the list has 20 movies.
  - Every item has an `id`, `title` and `year`.
  - No string has leading or trailing spaces (e.g. Robert Downey Jr.'s `lastName` is `"Downey Jr."`).

## 3. `GET /api/movies/search?q={term}&genre={genre}`: search

- **Request:** both parameters are optional, but at least one must be given. When both are given, a movie must match both (AND).
  - `q`: case-insensitive "contains" on the title, the director's first, last or full name, and any actor's first, last or full name ("Robert Downey" matches).
  - `genre`: case-insensitive exact match on one of the movie's genres.
- **Response:** `200 OK`, an array of `MovieResponse` sorted by title, with no duplicates. No matches gives `[]`.
- **Validation:** both missing or blank gives `400`.
- **Checks:**
  - `q=AVENGERS` and `q=avengers` return the same movies.
  - `q=russo` finds Avengers: Endgame by its director.
  - `q=johansson` finds movies by actor.
  - `genre=sci-fi` returns only movies with the genre `Sci-fi`.
  - `q=zzzz-no-such-movie` returns `200` and `[]`.
  - No parameters, or `q=` alone, returns `400`.

## 4. `POST /api/movies`: add

- **Request:** `MovieRequest`.
- **Response:** `201 Created`, the saved `MovieResponse` with its new `id`. No `Location` header, since `GET /api/movies/{id}` is out of scope.
- **Validation:** rules from section 1, otherwise `400`.
- **Checks:**
  - A valid body returns `201`, and the new movie then shows up in `GET /api/movies`.
  - A body with only `title` and `year` returns `201`, with `null` and `[]` for the optional fields.
  - A blank `title` returns `400`, and the error names the `title` field.
  - A missing `year` returns `400`.
  - `ageLimit: 15` returns `400`.
  - `rating: 6` returns `400`.
  - `"  Title  "` is saved as `"Title"`.

## Out of scope

Updating movies (`PUT`, `PATCH`), `GET /api/movies/{id}`, `DELETE`, pagination, duplicate detection (`409`), auth, fixing seed data automatically. Listed in README "Future improvements".
