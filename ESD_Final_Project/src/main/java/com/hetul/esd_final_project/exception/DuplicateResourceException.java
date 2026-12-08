package com.hetul.esd_final_project.exception;

/** -> HTTP 409. e.g. an employee with this email already exists. */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
