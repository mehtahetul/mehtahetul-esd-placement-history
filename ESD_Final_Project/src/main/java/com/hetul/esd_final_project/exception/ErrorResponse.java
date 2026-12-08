package com.hetul.esd_final_project.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * The JSON body of EVERY error returned by the API, e.g.
 * { "timestamp": "...", "status": 404, "error": "Not Found",
 *   "message": "Organisation with id 99 not found", "path": "/api/v1/organisations/99" }
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> fieldErrors
) {
}
