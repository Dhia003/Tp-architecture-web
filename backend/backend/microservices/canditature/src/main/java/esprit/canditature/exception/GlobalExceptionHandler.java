package esprit.canditature.exception;

import feign.FeignException;
import feign.RetryableException;
import feign.codec.DecodeException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private ResponseEntity<Map<String, Object>> body(HttpStatus status, String message) {
        return ResponseEntity.status(status)
                .body(Map.of("status", status.value(), "error", status.getReasonPhrase(), "message", message));
    }

    // Erreurs metier locales
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<Map<String, Object>> notFoundLocal(NotFoundException e) {
        return body(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<Map<String, Object>> conflict(ConflictException e) {
        return body(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<Map<String, Object>> badRequest(BadRequestException e) {
        return body(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    // Erreurs distantes (Feign)
    @ExceptionHandler(FeignException.NotFound.class)
    public ResponseEntity<Map<String, Object>> remoteNotFound(FeignException.NotFound e) {
        return body(HttpStatus.NOT_FOUND, "Candidat ou job introuvable");
    }

    @ExceptionHandler(DecodeException.class)
    public ResponseEntity<Map<String, Object>> decode(DecodeException e) {
        return body(HttpStatus.BAD_GATEWAY, "Reponse illisible du service distant");
    }

    // Service arrete mais encore dans le cache Eureka (connexion refusee)
    @ExceptionHandler(RetryableException.class)
    public ResponseEntity<Map<String, Object>> retryable(RetryableException e) {
        return body(HttpStatus.SERVICE_UNAVAILABLE, "Service distant indisponible");
    }

    // Service absent d'Eureka : le load balancer renvoie un 503 ; autres erreurs distantes -> 502
    @ExceptionHandler(FeignException.class)
    public ResponseEntity<Map<String, Object>> feign(FeignException e) {
        if (e.status() == 503 || e.status() == -1) {
            return body(HttpStatus.SERVICE_UNAVAILABLE, "Service distant indisponible");
        }
        return body(HttpStatus.BAD_GATEWAY, "Erreur du service distant (" + e.status() + ")");
    }
}
