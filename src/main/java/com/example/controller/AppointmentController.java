
package com.example.controller;

import com.example.dto.AppointmentResponseDTO;
import com.example.dto.AppointmentUpdateRequestDTO;
import com.example.entity.Appointment;
import com.example.service.AppointmentServices;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appointment")
public class AppointmentController {

    private final AppointmentServices appointmentServices;

    public AppointmentController(AppointmentServices appointmentServices) {
        this.appointmentServices = appointmentServices;
    }



    // Create Appointment
    @PostMapping("/post")
    public ResponseEntity<AppointmentResponseDTO> createAppointment(
            @Valid @RequestBody Appointment appointment) {

        AppointmentResponseDTO response =
                appointmentServices.createAppointment(appointment);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get All Appointments
    @GetMapping("/get")
    public ResponseEntity<List<AppointmentResponseDTO>> getAllAppointments() {
        List<AppointmentResponseDTO> response = appointmentServices.getAllAppointments();
        return ResponseEntity.ok(response);
    }

    // Get Appointment By ID
    @GetMapping("/get/{id}")
    public ResponseEntity<AppointmentResponseDTO> getAppointmentById(@PathVariable Long id) {
        AppointmentResponseDTO response = appointmentServices.getAppointmentById(id);
        return ResponseEntity.ok(response);
    }

    // Delete Appointment
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Appointment> deleteAppointment(@PathVariable Long id) {
        appointmentServices.deleteAppointment(id);
        return ResponseEntity.noContent().build();
    }



    @PutMapping("/put/{id}")
    public ResponseEntity<AppointmentResponseDTO> updateAppointment(@PathVariable Long id, @Valid @RequestBody AppointmentUpdateRequestDTO request) {

        AppointmentResponseDTO response = appointmentServices.updateAppointment(id, request);

        return ResponseEntity.ok(response);
    }
}
