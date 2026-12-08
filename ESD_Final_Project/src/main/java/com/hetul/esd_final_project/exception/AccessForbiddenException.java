package com.hetul.esd_final_project.exception;

/** -> HTTP 403. Logged in correctly but not allowed (e.g. not an Outreach employee). */
public class AccessForbiddenException extends RuntimeException {

    public AccessForbiddenException(String message) {
        super(message);
    }
}
