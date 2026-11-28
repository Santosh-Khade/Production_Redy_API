package com.API.Patient.ServiceImpl;

import com.API.Patient.DTO.PatientCreateRequest;
import com.API.Patient.DTO.PatientPatchRequest;
import com.API.Patient.DTO.PatientResponse;
import com.API.Patient.DTO.PatientUpdateRequest;
import com.API.Patient.Eception.PatientNotFoundException;
import com.API.Patient.Entity.Patient;
import com.API.Patient.Repository.PatientRepository;
import com.API.Patient.Service.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class PatientImpl implements PatientService {

    @Autowired
    PatientRepository patientRepository;




    @Override
    public PatientResponse createPatient(PatientCreateRequest request) {

        String e = normalizeEmail(request.email());
        validateEmailForCreate(e);
        Patient patient = new Patient();
        patient.setFullName(request.fullName()!=null ? request.fullName().trim() : null);
        patient.setDateOfBirth(request.dateOfBirth());
        patient.setGender(request.gender()!=null ? request.gender().trim().toUpperCase() : null);
        patient.setPhone(request.phone()!=null ? request.phone().trim() : null);
        patient.setEmail(request.email()!=null ? request.email().trim() : null);

        Patient save = patientRepository.save(patient);
        return toResponse(save);
    }

    @Override
    public List<PatientResponse> getAllPatients() {
        List<PatientResponse> all = patientRepository.findAll().stream().map(patient -> new PatientResponse(
                patient.getId(),
                patient.getFullName(),
                patient.getDateOfBirth(),
                patient.getGender(),
                patient.getPhone(),
                patient.getEmail()
        )).toList();

        return all;
    }

    @Override
    @Transactional(readOnly = true)
    public PatientResponse getPatientById(Long id) {
        Patient patient = patientRepository.findById(id).orElseThrow(() -> new PatientNotFoundException("Patient not found with id : " + id, id));
        return new PatientResponse(
                patient.getId(),
                patient.getFullName(),
                patient.getDateOfBirth(),
                patient.getGender(),
                patient.getPhone(),
                patient.getEmail()
        );
    }

    @Override

    @Transactional(readOnly = true)
    public PatientResponse updatePatient(Long id, PatientUpdateRequest patientDetails) {

        String e = normalizeEmail(patientDetails.email());
        validateEmailForUpdate(e, id);

        Patient patient = patientRepository.findById(id).orElseThrow(() -> new PatientNotFoundException("Patient not found with id: " + id, id));

       patient.setDateOfBirth(patientDetails.dateOfBirth()!=null ? patientDetails.dateOfBirth() : null);
        patient.setGender(patientDetails.gender()!=null ? patientDetails.gender().trim().toUpperCase() : null);
        patient.setPhone(patientDetails.phone()!=null ? patientDetails.phone().trim() : null);
        patient.setEmail(patientDetails.email()!=null ? patientDetails.email().trim() : null);
        Patient save = patientRepository.save(patient);
        return new PatientResponse(
                save.getId(),
                save.getFullName(),
                save.getDateOfBirth(),
                save.getGender(),
                save.getPhone(),
                save.getEmail()
        );
    }








    @Override
    public PatientResponse patchPatient(Long id, Map<String, Object> updates) {

        String e = normalizeEmail((String) updates.get("email"));
        validateEmailForPatch(e, id);

        Patient existing = patientRepository.findById(id).orElseThrow(() -> new PatientNotFoundException("Patient not found with id: " + id, id));
        if (updates.containsKey("fullName") && updates.get("fullName") != null) {
            existing.setFullName(updates.get("fullName").toString().trim());
        }
        if (updates.containsKey("dateOfBirth") && updates.get("dateOfBirth") != null) {
            existing.setDateOfBirth(java.time.LocalDate.parse(updates.get("dateOfBirth").toString()));
        }
        if (updates.containsKey("gender") && updates.get("gender") != null) {
            existing.setGender(updates.get("gender").toString().trim().toUpperCase());
        }
        if (updates.containsKey("phone") && updates.get("phone") != null) {
            existing.setPhone(updates.get("phone").toString().trim());
        }
        if (updates.containsKey("email") && updates.get("email") != null) {
            existing.setEmail(updates.get("email").toString().trim());
        }

        Patient save = patientRepository.save(existing);
        return toResponse(save);
    }

    @Override
    public PatientResponse patchPatient(Long id, PatientPatchRequest patientPatchRequest) {

        Patient existing = patientRepository.findById(id).orElseThrow(() -> new PatientNotFoundException("Patient not found with id: " + id, id));

        if (patientPatchRequest.fullName() != null) {
            existing.setFullName(patientPatchRequest.fullName());
        }
        if (patientPatchRequest.dateOfBirth() != null) {
            existing.setDateOfBirth(patientPatchRequest.dateOfBirth());
        }
        if (patientPatchRequest.gender() != null) {
            existing.setGender(patientPatchRequest.gender());
        }
        if (patientPatchRequest.phone() != null) {
            existing.setPhone(patientPatchRequest.phone());
        }
        if (patientPatchRequest.email() != null) {
            existing.setEmail(patientPatchRequest.email());
        }

        Patient save = patientRepository.save(existing);
        return toResponse(save);
    }


    @Override
    public void deletePatient(Long id) {
        Patient patient1 = patientRepository.findById(id).orElseThrow(() -> new PatientNotFoundException("Patient not found with id: " + id, id));
        patientRepository.delete(patient1);

    }

    @Override
    public Page<PatientResponse> searchPatients(String query, String gender, LocalDate dobFrom, LocalDate dobTo, Pageable pageable) {

        Page<Patient> patients = patientRepository.findAll((root, criteriaQuery, criteriaBuilder) -> {
            var predicates = criteriaBuilder.conjunction();

            if (query != null && !query.isEmpty()) {
                String likeQuery = "%" + query.toLowerCase() + "%";
                predicates.getExpressions().add(criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("fullName")), likeQuery),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("email")), likeQuery),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("phone")), likeQuery)
                ));
            }

            if (gender != null && !gender.isEmpty()) {
                predicates.getExpressions().add(criteriaBuilder.equal(criteriaBuilder.lower(root.get("gender")), gender.toLowerCase()));
            }

            if (dobFrom != null) {
                predicates.getExpressions().add(criteriaBuilder.greaterThanOrEqualTo(root.get("dateOfBirth"), dobFrom));
            }

            if (dobTo != null) {
                predicates.getExpressions().add(criteriaBuilder.lessThanOrEqualTo(root.get("dateOfBirth"), dobTo));
            }

            return predicates;
        }, pageable);

        return patients.map(this::toResponse);
    }


    private PatientResponse toResponse(Patient patient) {
        return new PatientResponse(
                patient.getId(),
                patient.getFullName(),
                patient.getDateOfBirth(),
                patient.getGender(),
                patient.getPhone(),
                patient.getEmail()
        );
    }

    private void validateEmailForCreate(String email) {
        if (email != null && patientRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Email already exists: " + email);
        }
    }

    private void validateEmailForUpdate(String email, Long id) {
        if (email != null && patientRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new IllegalArgumentException("Email already exists: " + email);
        }
    }

    private void validateEmailForPatch(String email, Long id) {
        if (email != null && patientRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new IllegalArgumentException("Email already exists: " + email);
        }
    }

    private String normalizeEmail(String email) {
        return email != null ? email.trim().toLowerCase() : null;
    }

}
