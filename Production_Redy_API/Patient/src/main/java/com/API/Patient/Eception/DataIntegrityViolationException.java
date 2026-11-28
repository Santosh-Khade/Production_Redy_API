package com.API.Patient.Eception;

public class DataIntegrityViolationException extends RuntimeException {
    public DataIntegrityViolationException(String message) {
        super("Data integrity violation: " + message);
    }
}
