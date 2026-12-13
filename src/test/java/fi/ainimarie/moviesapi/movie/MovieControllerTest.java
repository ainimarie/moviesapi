package fi.ainimarie.moviesapi.movie;

import fi.ainimarie.moviesapi.common.BadRequestException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Year;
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
    void rejectsBlankTitleAndNamesTheField() throws Exception {
        postMovie("""
                {"title": "  ", "year": 1995}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors.title").value("must not be blank"));

        then(movieService).shouldHaveNoInteractions();
    }

    @Test
    void rejectsMissingYear() throws Exception {
        postMovie("""
                {"title": "Heat"}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.year").value("must not be null"));

        then(movieService).shouldHaveNoInteractions();
    }

    @Test
    void rejectsOutOfRangeNumbers() throws Exception {
        postMovie("""
                {"title": "Heat", "year": 1800, "ageLimit": 15, "rating": 6}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.year").value("must be between 1888 and next year"))
                .andExpect(jsonPath("$.errors.ageLimit").value("must be one of 0, 7, 12, 16, 18"))
                .andExpect(jsonPath("$.errors.rating").exists());

        then(movieService).shouldHaveNoInteractions();
    }

    @Test
    void rejectsBlankGenreAndMissingActor() throws Exception {
        postMovie("""
                {"title": "Heat", "year": 1995, "genres": [" "], "actors": [null]}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors['genres[0]']").value("must not be blank"))
                .andExpect(jsonPath("$.errors['actors[0]']").value("must not be null"));

        then(movieService).shouldHaveNoInteractions();
    }

    @Test
    void rejectsBlankPersonNames() throws Exception {
        postMovie("""
                {"title": "Heat", "year": 1995, "director": {"firstName": " ", "lastName": ""}}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors['director.firstName']").value("must not be blank"))
                .andExpect(jsonPath("$.errors['director.lastName']").value("must not be blank"));

        then(movieService).shouldHaveNoInteractions();
    }

    @Test
    void acceptsBoundaryValues() throws Exception {
        int nextYear = Year.now().getValue() + 1;

        postMovie("""
                {"title": "Oldest", "year": 1888, "ageLimit": 0, "rating": 1}
                """).andExpect(status().isCreated());
        postMovie("""
                {"title": "Newest", "year": %d, "ageLimit": 18, "rating": 5}
                """.formatted(nextYear)).andExpect(status().isCreated());
    }

    private ResultActions postMovie(String json) throws Exception {
        return mockMvc.perform(post("/api/movies").contentType(MediaType.APPLICATION_JSON).content(json));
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
