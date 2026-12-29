package com.hulkhiretech.payment.exception;

import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.hulkhiretech.payment.constant.ErrorCodeEnum;
import com.hulkhiretech.payment.pojo.res.ErrorResponse;

import lombok.extern.slf4j.Slf4j;

/**
 * Global exception handler for handling exceptions across the application.
 * This class handles all exceptions thrown by REST controllers and returns
 * appropriate error responses with proper HTTP status codes.
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Handles ValidationException.
     *
     * @param ex the ValidationException
     * @return ResponseEntity with error response and HTTP status from exception
     */
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(ValidationException ex) {
        log.error("Validation error occurred. Error Code: {}, Error Message: {}",
                ex.getErrorCode(), ex.getErrorMessage());

        ErrorResponse errorResponse = new ErrorResponse(
            ex.getErrorCode(), ex.getErrorMessage());

        return ResponseEntity.status(ex.getHttpStatus()).body(errorResponse);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleInvalidRequestFields(MethodArgumentNotValidException ex) {
        ErrorCodeEnum error = ErrorCodeEnum.INVALID_REQUEST_FIELDS;
        String details = ex.getBindingResult().getFieldErrors().stream()
                .map(fieldError -> fieldError.getField() + ": " + fieldError.getDefaultMessage())
                .distinct()
                .sorted()
                .collect(Collectors.joining("; "));
        String message = details.isEmpty() ? error.getErrorMessage() : error.getErrorMessage() + " " + details;
        return ResponseEntity.badRequest().body(new ErrorResponse(error.getErrorCode(), message));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadableRequestBody() {
        ErrorCodeEnum error = ErrorCodeEnum.INVALID_JSON_BODY;
        return ResponseEntity.badRequest().body(new ErrorResponse(error.getErrorCode(), error.getErrorMessage()));
    }

    /**
     * Handles generic Exception (catch-all handler for unexpected errors).
     *
     * @param ex the Exception
     * @return ResponseEntity with error response and HTTP status 500 INTERNAL_SERVER_ERROR
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(Exception ex) {
        log.error("An unexpected error occurred. Exception: {}", ex.getMessage(), ex);

        ErrorResponse errorResponse = new ErrorResponse(
            ErrorCodeEnum.GENERIC_ERROR.getErrorCode(),
            ErrorCodeEnum.GENERIC_ERROR.getErrorMessage());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }
}
