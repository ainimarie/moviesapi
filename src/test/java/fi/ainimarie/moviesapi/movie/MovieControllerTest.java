package fi.ainimarie.moviesapi.movie;

import fi.ainimarie.moviesapi.common.BadRequestException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MovieController.class)
class MovieControllerTest {

    private final MockMvc mockMvc;

    @MockitoBean
    private MovieService movieService;

    @Autowired
    MovieControllerTest(MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }

    @Test
    void listsAllMoviesUnderApiPrefix() throws Exception {
        given(movieService.findAllMovies()).willReturn(List.of(new MovieResponse(
                1L, "Aliens", 1986, List.of("Sci-fi"), 16, 5,
                new PersonResponse("James", "Cameron"),
                List.of(new PersonResponse("Sigourney", "Weaver")),
                "Ripley returns to the planet.")));

        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Aliens"))
                .andExpect(jsonPath("$[0].year").value(1986))
                .andExpect(jsonPath("$[0].director.firstName").value("James"))
                .andExpect(jsonPath("$[0].actors[0].lastName").value("Weaver"));
    }

    @Test
    void passesSearchParametersToService() throws Exception {
        mockMvc.perform(get("/api/movies/search").param("q", "russo").param("genre", "Drama"))
                .andExpect(status().isOk());

        then(movieService).should().searchMovies("russo", "Drama");
    }

    @Test
    void createsMovieFromJsonAndReturns201() throws Exception {
        MovieRequest expectedRequest = new MovieRequest("Heat", 1995, List.of("Crime"), 16, 5,
                new PersonRequest("Michael", "Mann"), List.of(new PersonRequest("Al", "Pacino")),
                "A detective hunts a crew of thieves.");
        given(movieService.createMovie(expectedRequest)).willReturn(new MovieResponse(
                21L, "Heat", 1995, List.of("Crime"), 16, 5, new PersonResponse("Michael", "Mann"),
                List.of(new PersonResponse("Al", "Pacino")), "A detective hunts a crew of thieves."));

        mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Heat",
                                  "year": 1995,
                                  "genres": ["Crime"],
                                  "ageLimit": 16,
                                  "rating": 5,
                                  "director": {"firstName": "Michael", "lastName": "Mann"},
                                  "actors": [{"firstName": "Al", "lastName": "Pacino"}],
                                  "synopsis": "A detective hunts a crew of thieves."
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(21))
                .andExpect(jsonPath("$.title").value("Heat"));
    }

    @Test
    void returnsProblemDetailWhenSearchIsRejected() throws Exception {
        given(movieService.searchMovies(null, null))
                .willThrow(new BadRequestException("Give a search term (q), a genre, or both."));

        mockMvc.perform(get("/api/movies/search"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("Give a search term (q), a genre, or both."));
    }
}
