package com.example.mlregistry.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** Erreurs métier : ressource introuvable, paramètre invalide, body invalide. */
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponse> handleApiException(ApiException ex) {
        return build(ex.getErrorCode(), ex.getMessage());
    }

    /** Body dont une validation Jakarta échoue (@NotBlank, @Size, @Email...). */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleBodyValidation(MethodArgumentNotValidException ex) {
        String details = ex.getBindingResult().getAllErrors().stream()
                .map(error -> error instanceof FieldError fieldError
                        ? fieldError.getField() + ": " + fieldError.getDefaultMessage()
                        : error.getDefaultMessage())
                .sorted()
                .collect(Collectors.joining("; "));
        return build(ErrorCode.BODY_NOT_VALID, "Request body is not valid. " + details);
    }

    /** Body absent, JSON mal formé, type incorrect, clé inconnue, mauvais Content-Type. */
    @ExceptionHandler({HttpMessageNotReadableException.class, HttpMediaTypeNotSupportedException.class})
    public ResponseEntity<ErrorResponse> handleUnreadableBody(Exception ex) {
        return build(ErrorCode.BODY_NOT_VALID,
                "Request body is missing, malformed, has an unknown key or an unsupported format");
    }

    /** Paramètre d'URL au mauvais format : {id} qui n'est pas un UUID, page=abc... */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return build(ErrorCode.PARAMS_NOT_VALID,
                "Parameter '" + ex.getName() + "' has an invalid format");
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParameter(MissingServletRequestParameterException ex) {
        return build(ErrorCode.PARAMS_NOT_VALID,
                "Parameter '" + ex.getParameterName() + "' is required");
    }

    /** Route inexistante, ou route existante avec une méthode HTTP non prévue. */
    @ExceptionHandler({NoResourceFoundException.class, HttpRequestMethodNotSupportedException.class})
    public ResponseEntity<ErrorResponse> handlePathNotFound(Exception ex) {
        return build(ErrorCode.PATH_NOT_FOUND,
                "The requested path does not exist. Please check the API documentation");
    }

    /** Toute autre erreur : on journalise côté serveur, sans rien exposer au client. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex) {
        log.error("Unexpected error", ex);
        return build(ErrorCode.SERVER_ERROR, "Internal server error. Please try again later");
    }

    private ResponseEntity<ErrorResponse> build(ErrorCode code, String message) {
        return ResponseEntity.status(code.getStatus()).body(new ErrorResponse(code.name(), message));
    }
}