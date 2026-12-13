package fi.ainimarie.moviesapi.movie;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;

import java.util.ArrayList;
import java.util.List;

@Entity
public class Movie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    // YEAR is a reserved word in H2
    @Column(name = "release_year")
    private int year;

    private Integer ageLimit;

    private Integer rating;

    private String synopsis;

    @Embedded
    @AttributeOverride(name = "firstName", column = @Column(name = "director_first_name"))
    @AttributeOverride(name = "lastName", column = @Column(name = "director_last_name"))
    private Person director;

    @ElementCollection
    @CollectionTable(name = "movie_genre", joinColumns = @JoinColumn(name = "movie_id"))
    @OrderColumn(name = "position")
    @Column(name = "genre")
    private List<String> genres = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "movie_actor", joinColumns = @JoinColumn(name = "movie_id"))
    @OrderColumn(name = "position")
    private List<Person> actors = new ArrayList<>();

    protected Movie() {
        // required by JPA
    }

    public Movie(String title, int year, Integer ageLimit, Integer rating, String synopsis,
                 Person director, List<String> genres, List<Person> actors) {
        this.title = title;
        this.year = year;
        this.ageLimit = ageLimit;
        this.rating = rating;
        this.synopsis = synopsis;
        this.director = director;
        this.genres = new ArrayList<>(genres);
        this.actors = new ArrayList<>(actors);
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public int getYear() {
        return year;
    }

    public Integer getAgeLimit() {
        return ageLimit;
    }

    public Integer getRating() {
        return rating;
    }

    public String getSynopsis() {
        return synopsis;
    }

    public Person getDirector() {
        return director;
    }

    public List<String> getGenres() {
        return List.copyOf(genres);
    }

    public List<Person> getActors() {
        return List.copyOf(actors);
    }
}
