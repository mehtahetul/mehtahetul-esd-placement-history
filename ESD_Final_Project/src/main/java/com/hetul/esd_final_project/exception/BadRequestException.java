package com.hetul.esd_final_project.exception;

/** -> HTTP 400. Input is syntactically fine but not acceptable (e.g. invalid filter value). */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
