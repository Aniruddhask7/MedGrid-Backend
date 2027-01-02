package com.example.controller;

import com.example.dto.MedicalRecordRequestDTO;
import com.example.dto.MedicalRecordResponseDTO;
import com.example.dto.MedicalRecordUpdateRequestDTO;
import com.example.service.MedicalRecordServices;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/medical-record")
public class MedicalRecordController {

    private final MedicalRecordServices medicalRecordServices;

    public MedicalRecordController(
            MedicalRecordServices medicalRecordServices) {

        this.medicalRecordServices = medicalRecordServices;
    }


    // 1. CREATE MEDICAL RECORD

    @PostMapping("/post")
    public ResponseEntity<MedicalRecordResponseDTO> createMedicalRecord(
            @Valid @RequestBody MedicalRecordRequestDTO request) {

        MedicalRecordResponseDTO response =
                medicalRecordServices.createMedicalRecord(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


    // 2. GET ALL MEDICAL RECORDS

    @GetMapping("/get")
    public ResponseEntity<List<MedicalRecordResponseDTO>>
    getAllMedicalRecords() {

        List<MedicalRecordResponseDTO> response =
                medicalRecordServices.getAllMedicalRecords();

        return ResponseEntity.ok(response);
    }


    // 3. GET MEDICAL RECORD BY ID

    @GetMapping("/{id}")
    public ResponseEntity<MedicalRecordResponseDTO>
    getMedicalRecordById(@PathVariable Long id) {

        MedicalRecordResponseDTO response =
                medicalRecordServices.getMedicalRecordById(id);

        return ResponseEntity.ok(response);
    }


    // 4. UPDATE MEDICAL RECORD

    @PutMapping("/put/{id}")
    public ResponseEntity<MedicalRecordResponseDTO> updateMedicalRecord(
            @PathVariable Long id,
            @Valid @RequestBody MedicalRecordUpdateRequestDTO request) {

        MedicalRecordResponseDTO response =
                medicalRecordServices.updateMedicalRecord(id, request);

        return ResponseEntity.ok(response);
    }


    // 5. DELETE MEDICAL RECORD

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteMedicalRecord(
            @PathVariable Long id) {

        medicalRecordServices.deleteMedicalRecord(id);

        return ResponseEntity.noContent().build();
    }


    // 6. GET MEDICAL RECORDS BY PATIENT ID

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<MedicalRecordResponseDTO>>
    getMedicalRecordsByPatientId(
            @PathVariable Long patientId) {

        List<MedicalRecordResponseDTO> response =
                medicalRecordServices
                        .getMedicalRecordsByPatientId(patientId);

        return ResponseEntity.ok(response);
    }


    // 7. GET MEDICAL RECORDS BY CONSULTATION ID

    @GetMapping("/consultation/{consultationId}")
    public ResponseEntity<List<MedicalRecordResponseDTO>>
    getMedicalRecordsByConsultationId(
            @PathVariable Long consultationId) {

        List<MedicalRecordResponseDTO> response =
                medicalRecordServices
                        .getMedicalRecordsByConsultationId(consultationId);

        return ResponseEntity.ok(response);
    }


    // 8. GET MEDICAL RECORDS BY DOCTOR ID

    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<MedicalRecordResponseDTO>>
    getMedicalRecordsByDoctorId(
            @PathVariable Long doctorId) {

        List<MedicalRecordResponseDTO> response =
                medicalRecordServices
                        .getMedicalRecordsByDoctorId(doctorId);

        return ResponseEntity.ok(response);
    }


    // 9. GET MEDICAL RECORDS BY CLINIC ID

    @GetMapping("/clinic/{clinicId}")
    public ResponseEntity<List<MedicalRecordResponseDTO>>
    getMedicalRecordsByClinicId(
            @PathVariable Long clinicId) {

        List<MedicalRecordResponseDTO> response =
                medicalRecordServices
                        .getMedicalRecordsByClinicId(clinicId);

        return ResponseEntity.ok(response);
    }


    // 10. GET MEDICAL RECORDS BY RECORD TYPE

    @GetMapping("/type/{recordType}")
    public ResponseEntity<List<MedicalRecordResponseDTO>>
    getMedicalRecordsByRecordType(
            @PathVariable String recordType) {

        List<MedicalRecordResponseDTO> response =
                medicalRecordServices
                        .getMedicalRecordsByRecordType(recordType);

        return ResponseEntity.ok(response);
    }


    // 11. GET ALL MEDICAL RECORDS WITH PAGINATION

    @GetMapping("/pagination")
    public ResponseEntity<Page<MedicalRecordResponseDTO>>
    getAllMedicalRecordsPagination(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {

        Page<MedicalRecordResponseDTO> response =
                medicalRecordServices
                        .getAllMedicalRecordsPagination(page, size);

        return ResponseEntity.ok(response);
    }


    // 12. GET MEDICAL RECORDS BY DATE RANGE

    @GetMapping("/date-range")
    public ResponseEntity<List<MedicalRecordResponseDTO>>
    getMedicalRecordsByDateRange(

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate) {

        List<MedicalRecordResponseDTO> response =
                medicalRecordServices
                        .getMedicalRecordsByDateRange(startDate, endDate);

        return ResponseEntity.ok(response);
    }


    // 13. PATIENT-WISE MEDICAL RECORD PAGINATION

    @GetMapping("/patient/{patientId}/pagination")
    public ResponseEntity<Page<MedicalRecordResponseDTO>>
    getMedicalRecordsByPatientPagination(
            @PathVariable Long patientId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {

        Page<MedicalRecordResponseDTO> response =
                medicalRecordServices
                        .getMedicalRecordsByPatientPagination(
                                patientId, page, size
                        );

        return ResponseEntity.ok(response);
    }
}