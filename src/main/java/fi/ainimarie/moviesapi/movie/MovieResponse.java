package fi.ainimarie.moviesapi.movie;

import java.util.List;

public record MovieResponse(Long id, String title, int year, List<String> genres, Integer ageLimit,
                            Integer rating, PersonResponse director, List<PersonResponse> actors,
                            String synopsis) {

    static MovieResponse from(Movie movie) {
        return new MovieResponse(movie.getId(), movie.getTitle(), movie.getYear(), movie.getGenres(),
                movie.getAgeLimit(), movie.getRating(), PersonResponse.from(movie.getDirector()),
                movie.getActors().stream().map(PersonResponse::from).toList(), movie.getSynopsis());
    }
}
