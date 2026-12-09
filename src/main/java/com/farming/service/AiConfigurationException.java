package com.farming.service;

/**
 * Thrown when required AI or Speech API credentials are not configured on the server.
 */
public class AiConfigurationException extends RuntimeException {
    public AiConfigurationException(String message) {
        super(message);
    }
}
