package com.hulkhiretech.payment.exception;

import org.springframework.http.HttpStatus;

import lombok.Data;

/**
 * Unchecked exception for validation errors.
 * This exception is thrown when validation fails during payment processing.
 */
@Data
public class ValidationException extends RuntimeException {

    private final String errorCode;
    private final String errorMessage;
    private final HttpStatus httpStatus;

    /**
     * Constructor with error code, message, and HTTP status.
     *
     * @param errorCode    the error code
     * @param errorMessage the error message
     * @param httpStatus   the HTTP status to return
     */
    public ValidationException(String errorCode, String errorMessage, HttpStatus httpStatus) {
        super(errorMessage);
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.httpStatus = httpStatus;
    }
}
