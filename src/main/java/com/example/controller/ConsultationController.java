package com.example.controller;

import com.example.entity.Consultation;
import com.example.service.ConsultationServices;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/consultation")
public class ConsultationController {

    private final ConsultationServices consultationServices;

    public ConsultationController(ConsultationServices consultationServices) {
        this.consultationServices = consultationServices;
    }

    // Create consultation
    @PostMapping("/post")
    public ResponseEntity<Consultation> createConsultation(@Valid @RequestBody Consultation consultation) {

        Consultation response = consultationServices.createConsultation(consultation);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get all consultations
    @GetMapping("/get")
    public ResponseEntity<List<Consultation>> getAllConsultations() {

        return ResponseEntity.ok(consultationServices.getAllConsultations());
    }

    // Get consultation by ID
    @GetMapping("/{id}")
    public ResponseEntity<Consultation> getConsultationById(@PathVariable Long id) {

        return ResponseEntity.ok(consultationServices.getConsultationById(id));
    }

    // Get consultation by appointment ID
    @GetMapping("/appointment/{appointmentId}")
    public ResponseEntity<Consultation>
    getConsultationByAppointmentId(@PathVariable Long appointmentId) {

        return ResponseEntity.ok(consultationServices.getConsultationByAppointmentId(appointmentId));
    }

    // Update consultation
    @PutMapping("/update/{id}")
    public ResponseEntity<Consultation> updateConsultation(@PathVariable Long id, @RequestBody Consultation request) {

        return ResponseEntity.ok(consultationServices.updateConsultation(id, request));
    }
}