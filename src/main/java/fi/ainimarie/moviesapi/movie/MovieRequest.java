package fi.ainimarie.moviesapi.movie;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Body for {@code POST /api/movies}. Strings are stripped when the record is created,
 * so validation sees the stripped values. A blank string becomes {@code null}.
 */
public record MovieRequest(
        @NotBlank @Size(max = 255) String title,
        @NotNull @ReleaseYear
        @Schema(description = "1888 (the first known film, Roundhay Garden Scene) to next year", example = "1995")
        Integer year,
        List<@NotBlank @Size(max = 50) String> genres,
        @KaviAgeLimit
        @Schema(description = "Finnish KAVI age rating: 0, 7, 12, 16 or 18. 0 = S (all ages).", example = "12")
        Integer ageLimit,
        @Min(1) @Max(5) Integer rating,
        @Valid PersonRequest director,
        List<@NotNull @Valid PersonRequest> actors,
        @Size(max = 2000) String synopsis) {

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

    static String stripToNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
}
