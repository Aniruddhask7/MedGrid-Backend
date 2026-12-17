
package com.example.controller;

import com.example.dto.PatientResponseDTO;
import com.example.entity.Patients;
import com.example.service.PatientServices;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patient")
public class PatientController {

    private final PatientServices patientServices;

    public PatientController(PatientServices patientServices) {
        this.patientServices = patientServices;
    }

    @PostMapping
    public ResponseEntity<PatientResponseDTO> createPatient(
            @Valid @RequestBody Patients patients) {

        PatientResponseDTO patient = patientServices.createPatient(patients);

        return ResponseEntity.status(HttpStatus.CREATED).body(patient);
    }

    @GetMapping
    public ResponseEntity<List<PatientResponseDTO>> getAllPatients() {

        List<PatientResponseDTO> patient = patientServices.getAllPatients();

        return ResponseEntity.ok(patient);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PatientResponseDTO> getPatientsById(
            @PathVariable long id) {

        PatientResponseDTO patient = patientServices.getPatientsById(id);

        return ResponseEntity.ok(patient);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<PatientResponseDTO> deletePatientById(
            @PathVariable long id) {

        PatientResponseDTO patient = patientServices.deletePatientById(id);

        return ResponseEntity.ok(patient);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<PatientResponseDTO> updatePatents(
            @PathVariable long id,
            @Valid @RequestBody Patients patients) {

        PatientResponseDTO patient =
                patientServices.updatePatentsDetails(id, patients);

        return ResponseEntity.ok(patient);
    }
}
