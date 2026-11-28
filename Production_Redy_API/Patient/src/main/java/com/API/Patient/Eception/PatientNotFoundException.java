package com.API.Patient.Eception;

public class PatientNotFoundException extends RuntimeException {
    public PatientNotFoundException(String message, Long id) {
        super("Patient not found with id : " + id);
    }
}
