
package com.example.controller;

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
    public ResponseEntity<Appointment> createAppointment(@Valid @RequestBody Appointment appointment) {

        Appointment savedAppointment = appointmentServices.createAppointment(appointment);

        return ResponseEntity.status(HttpStatus.CREATED).body(savedAppointment);
    }

    // Get All Appointments
    @GetMapping("/get")
    public ResponseEntity<List<Appointment>> getAllAppointments() {
        List<Appointment> response = appointmentServices.getAllAppointments();
        return ResponseEntity.ok(response);
    }

    // Get Appointment By ID
    @GetMapping("/get/{id}")
    public ResponseEntity<Appointment> getAppointmentById(@PathVariable Long id) {
        Appointment response = appointmentServices.getAppointmentById(id);
        return ResponseEntity.ok(response);
    }

    // Delete Appointment
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteAppointment(@PathVariable Long id) {
        appointmentServices.deleteAppointment(id);
        return ResponseEntity.ok("Appointment deleted successfully");
    }


    @PutMapping("/put/{id}")
    public ResponseEntity<Appointment> updateAppointment(@PathVariable Long id, @RequestBody Appointment appointment) {

        Appointment response =  appointmentServices.updateAppointment(id, appointment);
        return ResponseEntity.ok(response);
    }
}
