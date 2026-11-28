package com.API.Patient.Controller;
import com.API.Patient.DTO.PatientCreateRequest;
import com.API.Patient.DTO.PatientPatchRequest;
import com.API.Patient.DTO.PatientResponse;
import com.API.Patient.DTO.PatientUpdateRequest;
import com.API.Patient.Service.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.querydsl.QPageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id", "fullName", "dateOfBirth", "gender", "phone", "email"
    );

    @Autowired
    private PatientService patientService;

    @PostMapping
    public ResponseEntity<PatientResponse> create(@RequestBody PatientCreateRequest patient) {
        PatientResponse created = patientService.createPatient(patient);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<Page<PatientResponse>> getAll(@RequestParam(required = false) String query,
                                                        @RequestParam(required = false) String gender,
                                                        @RequestParam(required = false) LocalDate dobFrom,
                                                        @RequestParam(required = false) LocalDate dobTo,
                                                        @RequestParam(defaultValue = "0") int page,
                                                        @RequestParam(defaultValue = "10") int size,
                                                        @RequestParam(defaultValue = "id") String sortBy,
                                                        @RequestParam(defaultValue = "asc") String direction) {
        {
            int safePage = Math.max(page, 0);
            int safeSize = Math.min(Math.max(size, 1), 100);
            String safeSortField = ALLOWED_SORT_FIELDS.contains(sortBy) ? sortBy : "id";
            Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction)
                    ? Sort.Direction.DESC
                    : Sort.Direction.ASC;

            Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(sortDirection, safeSortField));
            Page<PatientResponse> result = patientService.searchPatients(query, gender, dobFrom, dobTo, pageable);
            return ResponseEntity.ok(result);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<PatientResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(patientService.getPatientById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PatientResponse> update(@PathVariable Long id, @RequestBody PatientUpdateRequest patient) {
        return ResponseEntity.ok(patientService.updatePatient(id, patient));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<PatientResponse> patch(
            @PathVariable Long id,
            @RequestBody Map<String, Object> updates
    ) {
        return ResponseEntity.ok(patientService.patchPatient(id, updates));
    }


    @PatchMapping("/dto/{id}")
    public ResponseEntity<PatientResponse> patchWithDTO(
            @PathVariable Long id,
            @RequestBody PatientPatchRequest patientPatchRequest
    ) {
        return ResponseEntity.ok(patientService.patchPatient(id, patientPatchRequest));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        patientService.deletePatient(id);
        return ResponseEntity.noContent().build();
    }
}
