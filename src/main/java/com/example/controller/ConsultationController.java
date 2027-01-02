package com.example.controller;

import com.example.dto.ConsultationRequestDTO;
import com.example.dto.ConsultationResponseDTO;
import com.example.dto.ConsultationUpdateRequestDTO;
import com.example.service.ConsultationServices;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/consultation")
public class ConsultationController {

    private final ConsultationServices consultationServices;

    public ConsultationController(
            ConsultationServices consultationServices) {

        this.consultationServices = consultationServices;
    }

    // 1. Create consultation
    @PostMapping("/post")
    public ResponseEntity<ConsultationResponseDTO> createConsultation(
            @Valid @RequestBody ConsultationRequestDTO request) {

        ConsultationResponseDTO response =
                consultationServices.createConsultation(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    // 2. Get all consultations
    @GetMapping("/get")
    public ResponseEntity<List<ConsultationResponseDTO>> getAllConsultations() {

        List<ConsultationResponseDTO> response =
                consultationServices.getAllConsultations();

        return ResponseEntity.ok(response);
    }

    // 3. Get consultation by ID
    @GetMapping("/{id}")
    public ResponseEntity<ConsultationResponseDTO> getConsultationById(
            @PathVariable Long id) {

        ConsultationResponseDTO response =
                consultationServices.getConsultationById(id);

        return ResponseEntity.ok(response);
    }

    // 4. Get consultation by appointment ID
    @GetMapping("/appointment/{appointmentId}")
    public ResponseEntity<ConsultationResponseDTO> getConsultationByAppointmentId(
            @PathVariable Long appointmentId) {

        ConsultationResponseDTO response =
                consultationServices
                        .getConsultationByAppointmentId(appointmentId);

        return ResponseEntity.ok(response);
    }

    // 5. Update consultation
    @PutMapping("/update/{id}")
    public ResponseEntity<ConsultationResponseDTO> updateConsultation(
            @PathVariable Long id,
            @Valid @RequestBody ConsultationUpdateRequestDTO request) {

        ConsultationResponseDTO response =
                consultationServices.updateConsultation(id, request);

        return ResponseEntity.ok(response);
    }


    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<ConsultationResponseDTO>>getConsultationPatienrId(@PathVariable Long patientId){
        List<ConsultationResponseDTO>  response =  consultationServices.getConsultationsByPatientId(patientId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<ConsultationResponseDTO>>getConsultationDoctorId(@PathVariable Long doctorId){
        List<ConsultationResponseDTO>  response =  consultationServices.getConsultationsByDoctorId(doctorId);
        return ResponseEntity.ok(response);
    }


    @GetMapping("/clinic/{clinicId}")
    public ResponseEntity<List<ConsultationResponseDTO>>getConsultationClinicId(@PathVariable Long clinicId){
        List<ConsultationResponseDTO>  response =  consultationServices.getConsultationsByClinicId(clinicId);
        return ResponseEntity.ok(response);
    }


    //Pagination

    @GetMapping("/pagination")
    public ResponseEntity<Page<ConsultationResponseDTO>> getAllConsultationsPagination(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "5") int size) {

        Page<ConsultationResponseDTO> response = consultationServices.getAllConsultationsPagination(page, size);

        return ResponseEntity.ok(response);
    }


    //date filtering

    @GetMapping("/date-range")
    public ResponseEntity<List<ConsultationResponseDTO>>
    getConsultationsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        return ResponseEntity.ok(consultationServices.getConsultationsByDateRange(startDate, endDate));
    }



}