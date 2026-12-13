package fi.ainimarie.moviesapi.movie;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = """
        A movie. Seeded movies are kept as they are in the seed file, so some hold values \
        that POST would reject (age limits 8 and 15, genre typos such as "Familty"). \
        There is no update endpoint yet.""")
public record MovieResponse(
        Long id,
        String title,
        int year,
        List<String> genres,
        @Schema(description = "Usually a KAVI rating; seeded movies may also have 8 or 15") Integer ageLimit,
        Integer rating,
        PersonResponse director,
        List<PersonResponse> actors,
        String synopsis) {

    static MovieResponse from(Movie movie) {
        return new MovieResponse(movie.getId(), movie.getTitle(), movie.getYear(), movie.getGenres(),
                movie.getAgeLimit(), movie.getRating(), PersonResponse.from(movie.getDirector()),
                movie.getActors().stream().map(PersonResponse::from).toList(), movie.getSynopsis());
    }
}
