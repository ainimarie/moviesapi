package fi.ainimarie.moviesapi.movie;

import fi.ainimarie.moviesapi.common.BadRequestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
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

    @Autowired
    MovieServiceTest(MovieSeeder movieSeeder, MovieService movieService) {
        this.movieSeeder = movieSeeder;
        this.movieService = movieService;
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

    private List<String> titlesFor(String searchTerm, String genre) {
        return movieService.searchMovies(searchTerm, genre).stream()
                .map(MovieResponse::title)
                .toList();
    }
}
