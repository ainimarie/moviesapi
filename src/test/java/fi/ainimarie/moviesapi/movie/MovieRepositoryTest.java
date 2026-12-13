package fi.ainimarie.moviesapi.movie;

import jakarta.persistence.PersistenceUnitUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class MovieRepositoryTest {

    private final MovieRepository movieRepository;
    private final TestEntityManager testEntityManager;

    @Autowired
    MovieRepositoryTest(MovieRepository movieRepository, TestEntityManager testEntityManager) {
        this.movieRepository = movieRepository;
        this.testEntityManager = testEntityManager;
    }

    @Test
    void savesAndLoadsMovieWithAllFields() {
        Movie movie = new Movie(
                "Aliens", 1986, 16, 5, "Ripley returns to the planet.",
                new Person("James", "Cameron"),
                List.of("Sci-fi", "Action"),
                List.of(new Person("Sigourney", "Weaver"),
                        new Person("Michael", "Biehn"),
                        new Person("Bill", "Paxton")));

        Long id = movieRepository.save(movie).getId();
        clearPersistenceContext();
        Movie loaded = movieRepository.findById(id).orElseThrow();

        assertThat(loaded.getTitle()).isEqualTo("Aliens");
        assertThat(loaded.getYear()).isEqualTo(1986);
        assertThat(loaded.getAgeLimit()).isEqualTo(16);
        assertThat(loaded.getRating()).isEqualTo(5);
        assertThat(loaded.getSynopsis()).isEqualTo("Ripley returns to the planet.");
        assertThat(loaded.getDirector()).isEqualTo(new Person("James", "Cameron"));
        assertThat(loaded.getGenres()).containsExactly("Sci-fi", "Action");
        assertThat(loaded.getActors()).containsExactly(
                new Person("Sigourney", "Weaver"),
                new Person("Michael", "Biehn"),
                new Person("Bill", "Paxton"));
    }

    @Test
    void findsAllMoviesSortedByTitle() {
        movieRepository.save(movieWithActor("Tolkien", new Person("Nicholas", "Hoult")));
        movieRepository.save(movieWithActor("Aliens", new Person("Sigourney", "Weaver")));
        movieRepository.save(movieWithActor("Ad Astra", new Person("Brad", "Pitt")));
        clearPersistenceContext();

        List<Movie> movies = movieRepository.findAllByOrderByTitleAsc();

        assertThat(movies).extracting(Movie::getTitle).containsExactly("Ad Astra", "Aliens", "Tolkien");
        PersistenceUnitUtil persistenceUnitUtil =
                testEntityManager.getEntityManager().getEntityManagerFactory().getPersistenceUnitUtil();
        assertThat(movies).allSatisfy(movie -> {
            assertThat(persistenceUnitUtil.isLoaded(movie, "actors")).isTrue();
            assertThat(persistenceUnitUtil.isLoaded(movie, "genres")).isTrue();
        });
    }

    private Movie movieWithActor(String title, Person actor) {
        return new Movie(title, 2019, null, null, null, null, List.of("Drama"), List.of(actor));
    }

    // Writes pending changes and empties the first-level cache,
    // so the next read really comes from the database.
    private void clearPersistenceContext() {
        testEntityManager.flush();
        testEntityManager.clear();
    }
}
