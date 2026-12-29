package com.hulkhiretech.payment.service.client;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import com.hulkhiretech.payment.constant.ErrorCodeEnum;
import com.hulkhiretech.payment.dto.HttpRequest;
import com.hulkhiretech.payment.exception.ValidationException;
import com.hulkhiretech.payment.http.HttpServiceEngine;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Stripe Provider Client
 * 
 * This class handles all interactions with the Stripe payment provider.
 * It manages API calls, payment processing, and transaction management
 * through Stripe's services.
 */
@Slf4j
@RequiredArgsConstructor
@Component
public class StripeProviderClient {

    private final HttpServiceEngine httpServiceEngine;

    @CircuitBreaker(name = "payment-validation-service", fallbackMethod = "fallbackProcessPayment")
    public ResponseEntity<String> makeHttpCall(HttpRequest httpRequest) {
        log.info("Processing HTTP client call");

        ResponseEntity<String> response = httpServiceEngine.makeHttpCall(httpRequest);

        log.info("Response - {}", response.getBody());
        return response;
    }

    public ResponseEntity<String> fallbackProcessPayment(
            HttpRequest httpRequest, Throwable t) {
        // Handle fallback logic here
        log.error("Fallback method called due to: {}", t.getMessage(), t);
       
        // if t is instance of PaymentValidationException, rethrow it with typecast
        if (t instanceof ValidationException pve) {
            log.error("Rethrowing PaymentValidationException from fallback: {}", pve.getMessage(), pve);
            throw pve;
        }
       
        log.error("Returning fallback error response for HTTP call to URL: {}", httpRequest.getUrl());
        throw new ValidationException(
                ErrorCodeEnum.UNABLE_TO_CONNECT_TO_STRIPE_PROVIDER.getErrorCode(),
                ErrorCodeEnum.UNABLE_TO_CONNECT_TO_STRIPE_PROVIDER.getErrorMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR);
    }

    
}
