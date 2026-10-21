package cl.brarriodigital.bff.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import cl.brarriodigital.bff.dto.response.ApiErrorResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException exception) {
        return error(HttpStatus.BAD_REQUEST, "Solicitud inválida");
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, HttpMessageNotReadableException.class})
    ResponseEntity<ApiErrorResponse> handleInvalidRequest(Exception exception) {
        return error(HttpStatus.BAD_REQUEST, "Solicitud inválida");
    }

    @ExceptionHandler(RestClientResponseException.class)
    ResponseEntity<ApiErrorResponse> handleDownstreamResponse(RestClientResponseException exception) {
        HttpStatus status = exception.getStatusCode().is4xxClientError()
                ? HttpStatus.valueOf(exception.getStatusCode().value())
                : HttpStatus.BAD_GATEWAY;
        return error(status, status.is4xxClientError()
                ? "Solicitud rechazada por servicio dependiente"
                : "Error en servicio dependiente");
    }

    @ExceptionHandler({CallNotPermittedException.class, RestClientException.class})
    ResponseEntity<ApiErrorResponse> handleDownstreamUnavailable(RuntimeException exception) {
        return error(HttpStatus.SERVICE_UNAVAILABLE, "Servicio dependiente no disponible");
    }

    @ExceptionHandler(IllegalStateException.class)
    ResponseEntity<ApiErrorResponse> handleMissingServiceInstance(IllegalStateException exception) {
        if (exception.getMessage() != null
                && exception.getMessage().startsWith("No instances available for ")) {
            return error(HttpStatus.SERVICE_UNAVAILABLE, "Servicio dependiente no disponible");
        }
        throw exception;
    }

    private ResponseEntity<ApiErrorResponse> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(new ApiErrorResponse(status.value(), message));
    }
}
