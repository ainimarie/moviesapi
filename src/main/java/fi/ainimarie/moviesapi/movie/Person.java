package fi.ainimarie.moviesapi.movie;

import jakarta.persistence.Embeddable;

@Embeddable
public record Person(String firstName, String lastName) {
}
