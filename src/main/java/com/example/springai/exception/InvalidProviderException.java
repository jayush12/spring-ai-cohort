package com.example.springai.exception;

public class InvalidProviderException extends RuntimeException {

    public InvalidProviderException(String provider) {
        super("Invalid provider '" + provider + "'. Allowed values: primary, secondary");
    }
}
