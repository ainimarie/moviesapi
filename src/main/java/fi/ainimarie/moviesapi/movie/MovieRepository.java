package fi.ainimarie.moviesapi.movie;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface MovieRepository extends JpaRepository<Movie, Long> {

    // Loads genres and actors in the same query, so mapping to responses needs no extra queries.
    @EntityGraph(attributePaths = {"genres", "actors"})
    List<Movie> findAllByOrderByTitleAsc();

    // A null pattern searches all titles and names, and a null genre allows all genres.
    // MovieService builds the escaped LIKE pattern.
    @EntityGraph(attributePaths = {"genres", "actors"})
    @Query("""
            SELECT m FROM Movie m
            WHERE (:lowerCaseLikePattern IS NULL
                   OR LOWER(m.title) LIKE :lowerCaseLikePattern ESCAPE '\\'
                   OR LOWER(CONCAT(m.director.firstName, ' ', m.director.lastName)) LIKE :lowerCaseLikePattern ESCAPE '\\'
                   OR EXISTS (SELECT 1 FROM m.actors a
                              WHERE LOWER(CONCAT(a.firstName, ' ', a.lastName)) LIKE :lowerCaseLikePattern ESCAPE '\\'))
              AND (:lowerCaseGenre IS NULL
                   OR EXISTS (SELECT 1 FROM m.genres g WHERE LOWER(g) = :lowerCaseGenre))
            ORDER BY m.title
            """)
    List<Movie> searchMovies(String lowerCaseLikePattern, String lowerCaseGenre);
}
