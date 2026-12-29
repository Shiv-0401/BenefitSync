package com.benefitsync.api.controller;

import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.util.Map;

/** The JSON error shape every endpoint returns: timestamp, status, error, message. */
public final class ApiErrors {
    private ApiErrors() {
    }

    public static Map<String, Object> body(HttpStatus status, String message) {
        return Map.of(
                "timestamp", Instant.now().toString(),
                "status", status.value(),
                "error", status.getReasonPhrase(),
                "message", message
        );
    }
}
