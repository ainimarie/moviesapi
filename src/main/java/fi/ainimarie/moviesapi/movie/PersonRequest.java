package fi.ainimarie.moviesapi.movie;

import static fi.ainimarie.moviesapi.movie.MovieRequest.stripToNull;

public record PersonRequest(String firstName, String lastName) {

    public PersonRequest {
        firstName = stripToNull(firstName);
        lastName = stripToNull(lastName);
    }

    Person toPerson() {
        return new Person(firstName, lastName);
    }
}
