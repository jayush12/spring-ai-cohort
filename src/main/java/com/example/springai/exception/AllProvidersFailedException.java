package com.example.springai.exception;

import lombok.Getter;

@Getter
public class AllProvidersFailedException extends RuntimeException {

    private static final String MESSAGE = "We're facing some issue connecting you with our agents, please try again later";

    private final String provider;

    public AllProvidersFailedException(String provider) {
        super(MESSAGE);
        this.provider = provider;
    }
}
