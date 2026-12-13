package fi.ainimarie.moviesapi.movie;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import static fi.ainimarie.moviesapi.movie.MovieRequest.stripToNull;

public record PersonRequest(
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName) {

    public PersonRequest {
        firstName = stripToNull(firstName);
        lastName = stripToNull(lastName);
    }

    Person toPerson() {
        return new Person(firstName, lastName);
    }
}
