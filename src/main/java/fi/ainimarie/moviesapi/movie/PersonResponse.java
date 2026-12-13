package fi.ainimarie.moviesapi.movie;

public record PersonResponse(String firstName, String lastName) {

    static PersonResponse from(Person person) {
        return person == null ? null : new PersonResponse(person.firstName(), person.lastName());
    }
}
