package com.vibank.frontservice.api.exception;

import com.vibank.frontservice.api.error.ErrorResponse;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(UnauthorizedException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ErrorResponse unauthorized(UnauthorizedException ex) {
        log.warn("Unauthorized: {}", ex.getMessage());
        return new ErrorResponse("UNAUTHORIZED", ex.getMessage());
    }

    @ExceptionHandler(ConflictException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse conflict(ConflictException ex) {
        log.warn("Conflict: {}", ex.getMessage());
        return new ErrorResponse("CONFLICT", ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<?> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fields = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(fe -> fields.put(fe.getField(), fe.getDefaultMessage()));
        log.debug("Validation error: {}", fields);

        return ResponseEntity.badRequest().body(Map.of(
                "error", "VALIDATION_ERROR",
                "fields", fields
        ));
    }

    // 400: кривой JSON
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse badJson(HttpMessageNotReadableException ex) {
        log.warn("BadJson: {}", ex.getMessage());
        return new ErrorResponse("BAD_REQUEST", "Request body is missing or invalid JSON");
    }

    // 400: constraint violations / IllegalArgumentException
    @ExceptionHandler({IllegalArgumentException.class, ConstraintViolationException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse badRequest(Exception ex) {
        log.warn("BadRequest: {}", ex.getMessage());
        return new ErrorResponse("BAD_REQUEST", ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ErrorResponse internal(Exception ex) {
        log.error("Unexpected error", ex);
        return new ErrorResponse("INTERNAL_ERROR", "Internal server error");
    }

    @ExceptionHandler(feign.FeignException.class)
    public ResponseEntity<ErrorResponse> handleFeign(feign.FeignException ex) {
        log.warn("Feign error: status={}, body={}", ex.status(), ex.contentUTF8());

        String body = ex.contentUTF8();
        String message = (body != null && !body.isBlank()) ? body : ex.getMessage();

        int raw = ex.status();
        int status = (raw >= 100 && raw <= 599) ? raw : 502;

        return ResponseEntity
                .status(status)
                .body(new ErrorResponse("DOWNSTREAM_HTTP_ERROR", message));
    }

    @ExceptionHandler(feign.RetryableException.class)
    public ResponseEntity<ErrorResponse> handleRetryable(feign.RetryableException ex) {
        return ResponseEntity
                .status(502)
                .body(new ErrorResponse("DOWNSTREAM_UNAVAILABLE", ex.getMessage()));
    }
}