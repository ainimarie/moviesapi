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

    @Transactional(readOnly = true)
    public List<MovieResponse> searchMovies(String searchTerm, String genre) {
        return movieRepository.searchMovies(toContainsPattern(searchTerm), toLowerCaseOrNull(genre)).stream()
                .map(MovieResponse::from)
                .toList();
    }

    // "Downey_" -> "%downey\_%": % and _ from the client are matched literally, not as wildcards.
    private static String toContainsPattern(String searchTerm) {
        if (searchTerm == null || searchTerm.isBlank()) {
            return null;
        }
        String escaped = searchTerm.strip().toLowerCase()
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escaped + "%";
    }

    private static String toLowerCaseOrNull(String value) {
        return value == null || value.isBlank() ? null : value.strip().toLowerCase();
    }
}
