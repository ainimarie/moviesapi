package fi.ainimarie.moviesapi.movie;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovieRepository extends JpaRepository<Movie, Long> {

    // Loads genres and actors in the same query, so mapping to responses needs no extra queries.
    @EntityGraph(attributePaths = {"genres", "actors"})
    List<Movie> findAllByOrderByTitleAsc();
}
