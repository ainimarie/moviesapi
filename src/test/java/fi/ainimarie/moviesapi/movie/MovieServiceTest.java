package fi.ainimarie.moviesapi.movie;

import fi.ainimarie.moviesapi.common.BadRequestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

import java.io.IOException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Tests the service and the search query together on the real seed data.
 */
@DataJpaTest
@Import({MovieSeeder.class, MovieService.class})
class MovieServiceTest {

    private final MovieSeeder movieSeeder;
    private final MovieService movieService;
    private final TestEntityManager testEntityManager;

    @Autowired
    MovieServiceTest(MovieSeeder movieSeeder, MovieService movieService, TestEntityManager testEntityManager) {
        this.movieSeeder = movieSeeder;
        this.movieService = movieService;
        this.testEntityManager = testEntityManager;
    }

    @BeforeEach
    void seedDatabase() throws IOException {
        movieSeeder.run(new DefaultApplicationArguments());
    }

    @Test
    void searchesTitleIgnoringCase() {
        assertThat(titlesFor("AVENGERS", null)).containsExactly("Avengers: Endgame");
        assertThat(titlesFor("avengers", null)).containsExactly("Avengers: Endgame");
    }

    @Test
    void searchesDirectorName() {
        assertThat(titlesFor("russo", null)).containsExactly("Avengers: Endgame");
    }

    @Test
    void searchesActorFullName() {
        assertThat(titlesFor("robert downey", null)).containsExactly("Avengers: Endgame");
    }

    @Test
    void returnsEachMovieOnceWhenSeveralActorsMatch() {
        // Saving Private Ryan has two matching actors: Tom Hanks and Tom Sizemore
        assertThat(titlesFor("tom", null)).containsExactly("Ad Astra", "Saving Private Ryan");
    }

    @Test
    void filtersByExactGenre() {
        assertThat(titlesFor(null, "sci-fi"))
                .containsExactly("2001: A Space Odyssey", "Aliens", "Avengers: Endgame", "Predator");
        assertThat(titlesFor(null, "sci")).isEmpty();
    }

    @Test
    void combinesTermAndGenre() {
        assertThat(titlesFor("harrison ford", "drama")).containsExactly("Blade Runner 2049");
    }

    @Test
    void matchesWildcardCharactersLiterally() {
        assertThat(titlesFor("%", null)).isEmpty();
    }

    @Test
    void rejectsSearchWithoutTermOrGenre() {
        assertThatThrownBy(() -> movieService.searchMovies(null, null))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> movieService.searchMovies("  ", ""))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void searchesByGenreWhenTermIsBlank() {
        assertThat(titlesFor("  ", "sci-fi"))
                .containsExactly("2001: A Space Odyssey", "Aliens", "Avengers: Endgame", "Predator");
    }

    @Test
    void createsMovieThatAppearsInList() {
        MovieRequest request = new MovieRequest("Heat", 1995, List.of("Crime", "Drama"), 16, 5,
                new PersonRequest("Michael", "Mann"),
                List.of(new PersonRequest("Al", "Pacino"), new PersonRequest("Robert", "De Niro")),
                "A detective hunts a crew of thieves.");

        MovieResponse created = movieService.createMovie(request);
        // Empty Hibernate's cache, so the list below is read from the database, not from memory
        testEntityManager.flush();
        testEntityManager.clear();

        assertThat(created.id()).isNotNull();
        assertThat(movieService.findAllMovies()).contains(created);
    }

    @Test
    void createsMovieWithOnlyTitleAndYear() {
        MovieRequest request = new MovieRequest("Heat", 1995, null, null, null, null, null, null);

        MovieResponse created = movieService.createMovie(request);

        assertThat(created.ageLimit()).isNull();
        assertThat(created.rating()).isNull();
        assertThat(created.director()).isNull();
        assertThat(created.synopsis()).isNull();
        assertThat(created.genres()).isEmpty();
        assertThat(created.actors()).isEmpty();
    }

    @Test
    void trimsStringsInRequest() {
        MovieRequest request = new MovieRequest("  Heat  ", 1995, List.of(" Crime "), null, null,
                null, List.of(new PersonRequest(" Al", "Pacino ")), "   ");

        MovieResponse created = movieService.createMovie(request);

        assertThat(created.title()).isEqualTo("Heat");
        assertThat(created.genres()).containsExactly("Crime");
        assertThat(created.actors()).containsExactly(new PersonResponse("Al", "Pacino"));
        assertThat(created.synopsis()).isNull();
    }

    private List<String> titlesFor(String searchTerm, String genre) {
        return movieService.searchMovies(searchTerm, genre).stream()
                .map(MovieResponse::title)
                .toList();
    }
}
