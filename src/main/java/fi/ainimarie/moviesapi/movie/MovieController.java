package fi.ainimarie.moviesapi.movie;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/movies")
class MovieController {

    private final MovieService movieService;

    MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @Operation(summary = "List all movies, sorted by title")
    @GetMapping
    List<MovieResponse> findAllMovies() {
        return movieService.findAllMovies();
    }

    @Operation(summary = "Search by title, director or actor, and/or by genre")
    @ApiResponse(responseCode = "200", description = "Matching movies, sorted by title")
    @ApiResponse(responseCode = "400", description = "Neither q nor genre given",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @GetMapping("/search")
    List<MovieResponse> searchMovies(
            @Parameter(description = "Matches title, director and actors, ignoring case")
            @RequestParam(name = "q", required = false) String searchTerm,
            @Parameter(description = "Exact genre, ignoring case")
            @RequestParam(required = false) String genre) {
        return movieService.searchMovies(searchTerm, genre);
    }

    @Operation(summary = "Add a movie")
    @ApiResponse(responseCode = "201", description = "The saved movie, with its new id")
    @ApiResponse(responseCode = "400", description = "Invalid fields, listed in errors",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    MovieResponse createMovie(@Valid @RequestBody MovieRequest request) {
        return movieService.createMovie(request);
    }
}
