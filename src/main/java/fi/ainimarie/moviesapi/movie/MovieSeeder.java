package fi.ainimarie.moviesapi.movie;

import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/**
 * Loads the movies from {@code movies-compact.json} on startup when the database is empty.
 * Strings are trimmed, but content errors (typos, wrong years) are kept for a person to review.
 */
@Component
class MovieSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(MovieSeeder.class);
    private static final String SEED_FILE = "movies-compact.json";

    private final MovieRepository movieRepository;
    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    MovieSeeder(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    @Override
    public void run(@NonNull ApplicationArguments arguments) throws IOException {
        if (movieRepository.count() > 0) {
            return;
        }
        try (InputStream seedFile = new ClassPathResource(SEED_FILE).getInputStream()) {
            List<SeedMovie> seedMovies = jsonMapper.readValue(seedFile, new TypeReference<>() {});
            movieRepository.saveAll(seedMovies.stream().map(SeedMovie::toMovie).toList());
            log.info("Seeded {} movies from {}", seedMovies.size(), SEED_FILE);
        }
    }

    /** Shape of a movie in the seed file. */
    record SeedMovie(String name, int year, List<String> genres, Integer ageLimit, Integer rating,
                     List<Person> actors, Person director, String synopsis) {

        Movie toMovie() {
            return new Movie(trim(name), year, ageLimit, rating, trim(synopsis), trim(director),
                    nullToEmpty(genres).stream().map(MovieSeeder::trim).toList(),
                    nullToEmpty(actors).stream().map(MovieSeeder::trim).toList());
        }
    }

    private static String trim(String value) {
        return value == null ? null : value.strip();
    }

    private static Person trim(Person person) {
        return person == null ? null : new Person(trim(person.firstName()), trim(person.lastName()));
    }

    private static <T> List<T> nullToEmpty(List<T> list) {
        return list == null ? List.of() : list;
    }
}
