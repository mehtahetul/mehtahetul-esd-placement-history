package com.hetul.esd_final_project.exception;

/** -> HTTP 401. Wrong email or password (we never say which one, for security). */
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Invalid email or password");
    }
}
