package fi.ainimarie.moviesapi.movie;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.io.IOException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(MovieSeeder.class)
class MovieSeederTest {

    private static final int MOVIES_IN_SEED_FILE = 20;

    private final MovieSeeder movieSeeder;
    private final MovieRepository movieRepository;

    @Autowired
    MovieSeederTest(MovieSeeder movieSeeder, MovieRepository movieRepository) {
        this.movieSeeder = movieSeeder;
        this.movieRepository = movieRepository;
    }

    @Test
    void seedsAllMoviesIntoEmptyDatabase() throws IOException {
        runSeeder();

        assertThat(movieRepository.count()).isEqualTo(MOVIES_IN_SEED_FILE);
    }

    @Test
    void doesNotSeedAgainWhenMoviesExist() throws IOException {
        runSeeder();
        runSeeder();

        assertThat(movieRepository.count()).isEqualTo(MOVIES_IN_SEED_FILE);
    }

    @Test
    void trimsWhitespaceInSeedNames() throws IOException {
        runSeeder();

        Movie avengers = findByTitle("Avengers: Endgame");

        assertThat(avengers.getActors()).contains(new Person("Robert", "Downey Jr."));
    }

    @Test
    void keepsContentErrorsAsTheyAre() throws IOException {
        runSeeder();

        List<Movie> movies = movieRepository.findAll();

        assertThat(movies).anySatisfy(movie -> assertThat(movie.getGenres()).contains("Familty"));
        assertThat(movies).anySatisfy(movie -> assertThat(movie.getAgeLimit()).isEqualTo(15));
    }

    private void runSeeder() throws IOException {
        movieSeeder.run(new DefaultApplicationArguments());
    }

    private Movie findByTitle(String title) {
        return movieRepository.findAll().stream()
                .filter(movie -> movie.getTitle().equals(title))
                .findFirst()
                .orElseThrow();
    }
}
