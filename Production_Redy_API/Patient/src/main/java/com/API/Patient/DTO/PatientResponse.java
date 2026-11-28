package com.API.Patient.DTO;
import java.time.LocalDate;

public record PatientResponse(
        Long id,
        String fullName,
        LocalDate dateOfBirth,
        String gender,
        String phone,
        String email
) {}
