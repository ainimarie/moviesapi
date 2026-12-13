package fi.ainimarie.moviesapi.movie;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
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

    @GetMapping
    List<MovieResponse> findAllMovies() {
        return movieService.findAllMovies();
    }

    @GetMapping("/search")
    List<MovieResponse> searchMovies(@RequestParam(name = "q", required = false) String searchTerm,
                                     @RequestParam(required = false) String genre) {
        return movieService.searchMovies(searchTerm, genre);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    MovieResponse createMovie(@Valid @RequestBody MovieRequest request) {
        return movieService.createMovie(request);
    }
}
