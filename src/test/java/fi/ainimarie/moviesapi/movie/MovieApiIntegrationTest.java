package fi.ainimarie.moviesapi.movie;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.client.RestTestClient;

/**
 * Runs the whole app on a random port with the seeded in-memory database,
 * and calls the API over real HTTP, as a client would.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@ActiveProfiles("test")
class MovieApiIntegrationTest {

    private static final int MOVIES_IN_SEED_FILE = 20;

    private final RestTestClient restTestClient;

    @Autowired
    MovieApiIntegrationTest(RestTestClient restTestClient) {
        this.restTestClient = restTestClient;
    }

    @Test
    void listsAllSeededMoviesSortedByTitle() {
        restTestClient.get().uri("/api/movies").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(MOVIES_IN_SEED_FILE)
                .jsonPath("$[0].title").isEqualTo("2001: A Space Odyssey")
                .jsonPath("$[?(@.title == 'Avengers: Endgame')].actors[0].lastName").isEqualTo("Downey Jr.");
    }

    @Test
    void searchesByTermAndGenre() {
        restTestClient.get()
                .uri(uriBuilder -> uriBuilder.path("/api/movies/search")
                        .queryParam("q", "harrison ford")
                        .queryParam("genre", "drama")
                        .build())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(1)
                .jsonPath("$[0].title").isEqualTo("Blade Runner 2049");
    }

    @Test
    void rejectsSearchWithoutParameters() {
        restTestClient.get().uri("/api/movies/search").exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.status").isEqualTo(400)
                .jsonPath("$.detail").isEqualTo("Give a search term (q), a genre, or both.");
    }

    // Adds a movie, so the app and its database are rebuilt afterwards for the other tests.
    @Test
    @DirtiesContext(methodMode = DirtiesContext.MethodMode.AFTER_METHOD)
    void createsMovieThatAppearsInListAndSearch() {
        restTestClient.post().uri("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {
                          "title": "Heat",
                          "year": 1995,
                          "genres": ["Crime", "Drama"],
                          "director": {"firstName": "Michael", "lastName": "Mann"},
                          "actors": [{"firstName": "Al", "lastName": "Pacino"}]
                        }
                        """)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isNotEmpty()
                .jsonPath("$.title").isEqualTo("Heat");

        restTestClient.get().uri("/api/movies").exchange()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(MOVIES_IN_SEED_FILE + 1);

        restTestClient.get().uri("/api/movies/search?q=pacino").exchange()
                .expectBody()
                .jsonPath("$[0].title").isEqualTo("Heat")
                .jsonPath("$[0].director.lastName").isEqualTo("Mann");
    }

    @Test
    void servesOpenApiDocs() {
        restTestClient.get().uri("/v3/api-docs").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.info.title").isEqualTo("Movies API")
                .jsonPath("$.paths['/api/movies']").exists()
                .jsonPath("$.components.schemas.MovieRequest.properties.ageLimit.type").isEqualTo("integer")
                .jsonPath("$.components.schemas.MovieRequest.properties.ageLimit.description")
                .isEqualTo("Finnish KAVI age rating: 0, 7, 12, 16 or 18. 0 = S (all ages).");
    }

    @Test
    void rejectsInvalidMovieWithFieldErrors() {
        restTestClient.post().uri("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {"title": "  ", "year": 1995}
                        """)
                .exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.errors.title").isEqualTo("must not be blank");

        restTestClient.get().uri("/api/movies").exchange()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(MOVIES_IN_SEED_FILE);
    }
}
