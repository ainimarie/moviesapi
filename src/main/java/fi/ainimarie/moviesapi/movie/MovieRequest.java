package fi.ainimarie.moviesapi.movie;

import java.util.List;

/**
 * Body for {@code POST /api/movies}. Strings are stripped when the record is created,
 * so validation sees the stripped values. A blank string becomes {@code null}.
 */
public record MovieRequest(String title, Integer year, List<String> genres, Integer ageLimit,
                           Integer rating, PersonRequest director, List<PersonRequest> actors,
                           String synopsis) {

    public MovieRequest {
        title = stripToNull(title);
        synopsis = stripToNull(synopsis);
        genres = genres == null ? List.of() : genres.stream().map(MovieRequest::stripToNull).toList();
        actors = actors == null ? List.of() : actors;
    }

    Movie toMovie() {
        return new Movie(title, year, ageLimit, rating, synopsis,
                director == null ? null : director.toPerson(),
                genres, actors.stream().map(PersonRequest::toPerson).toList());
    }

    // "  Aliens " -> "Aliens", "   " -> null
    static String stripToNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
}
