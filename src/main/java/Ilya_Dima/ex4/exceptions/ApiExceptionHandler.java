package Ilya_Dima.ex4.exceptions;

import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.nio.file.AccessDeniedException;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Global API exception handler for REST controllers.
 * Catches and formats common errors into JSON responses with appropriate HTTP status codes.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    /**
     * Handle validation failures on @Valid method arguments.
     * Returns HTTP 400 Bad Request with a JSON body containing all validation error messages.
     *
     * @param ex the exception thrown when validation fails
     * @return ResponseEntity with status 400 and body { "error": "msg1, msg2, ..." }
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String,String>> handleValidation(MethodArgumentNotValidException ex) {
        String msg = ex.getBindingResult().getAllErrors().stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .collect(Collectors.joining(", "));
        return ResponseEntity
                .badRequest()
                .body(Map.of("error", msg));
    }

    /**
     * Handle cases where a requested song (or other domain object) was not found.
     * Returns HTTP 404 Not Found with a JSON body describing the missing resource.
     *
     * @param ex the exception indicating the resource was not found
     * @return ResponseEntity with status 404 and body { "error": "<exception message>" }
     */
    @ExceptionHandler(SongNotFoundException.class)
    public ResponseEntity<Map<String,String>> handleNotFound(SongNotFoundException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", ex.getMessage()));
    }

    /**
     * Handle access denial (e.g. insufficient permissions) across the API.
     * Returns HTTP 403 Forbidden with a JSON body describing why access was denied.
     *
     * @param ex the exception signaling access was denied
     * @return ResponseEntity with status 403 and body { "error": "<exception message>" }
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String,String>> handleForbidden(AccessDeniedException ex) {
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(Map.of("error", ex.getMessage()));
    }
}
