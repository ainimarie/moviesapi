package fi.ainimarie.moviesapi.movie;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MovieService {

    private final MovieRepository movieRepository;

    MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    @Transactional(readOnly = true)
    public List<MovieResponse> findAllMovies() {
        return movieRepository.findAllByOrderByTitleAsc().stream()
                .map(MovieResponse::from)
                .toList();
    }
}
