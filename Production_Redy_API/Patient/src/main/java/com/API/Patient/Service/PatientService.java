package com.API.Patient.Service;

import com.API.Patient.DTO.PatientCreateRequest;
import com.API.Patient.DTO.PatientPatchRequest;
import com.API.Patient.DTO.PatientResponse;
import com.API.Patient.DTO.PatientUpdateRequest;
import com.API.Patient.Entity.Patient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface PatientService {

    PatientResponse createPatient(PatientCreateRequest patient);

    List<PatientResponse> getAllPatients();

    PatientResponse getPatientById(Long id);

    PatientResponse updatePatient(Long id, PatientUpdateRequest patientDetails);

    PatientResponse patchPatient(Long id, Map<String, Object> updates);

    //using DTO for patching
    PatientResponse patchPatient(Long id, PatientPatchRequest patientPatchRequest);

    void deletePatient(Long id);

    Page<PatientResponse> searchPatients(
            String query,
            String gender,
            LocalDate dobFrom,
            LocalDate dobTo,
            Pageable pageable
    );
}
