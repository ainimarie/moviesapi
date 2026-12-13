package fi.ainimarie.moviesapi.common;

/**
 * Input the client has to fix. {@link GlobalExceptionHandler} turns it into a 400 response.
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
