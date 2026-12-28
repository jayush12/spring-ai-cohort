package com.example.springai.exception;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE;
import static org.springframework.http.ProblemDetail.forStatusAndDetail;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InvalidProviderException.class)
    public ProblemDetail handleInvalidProvider(InvalidProviderException e) {
        log.warn(e.getMessage());
        return forStatusAndDetail(BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(AllProvidersFailedException.class)
    public ProblemDetail handleAllProvidersFailed(AllProvidersFailedException e) {
        log.error("All clients in fallback chain failed for {} provider", e.getProvider());
        return forStatusAndDetail(SERVICE_UNAVAILABLE, e.getMessage());
    }
}
