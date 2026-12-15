
package com.example.controller;

import com.example.entity.Doctor;
import com.example.service.DoctorServices;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/doctor")
public class DoctorController {

    private final DoctorServices doctorServices;

    public DoctorController(DoctorServices doctorServices) {
        this.doctorServices = doctorServices;
    }

    @PostMapping
    public ResponseEntity<String> createDoctor(
            @Valid @RequestBody Doctor doctor) {

        doctorServices.createDoctor(doctor);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Doctor Created Successfully");
    }

    @GetMapping
    public ResponseEntity<List<Doctor>> getAllDoctor() {

        List<Doctor> doctorResponse = doctorServices.getAllDoctor();

        return ResponseEntity.ok(doctorResponse);
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<Doctor> doctorGetById(
            @PathVariable Long id) {

        Doctor doctorResponse = doctorServices.doctorGetById(id);

        return ResponseEntity.ok(doctorResponse);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteById(
            @PathVariable Long id) {

        doctorServices.deleteById(id);

        return ResponseEntity.ok("Deleted Successfully");
    }

    @PutMapping("/put/{id}")
    public ResponseEntity<Doctor> updateInfo(
            @PathVariable Long id,
            @Valid @RequestBody Doctor doctor) {

        Doctor doctorResponse = doctorServices.updateInfo(id, doctor);

        return ResponseEntity.ok(doctorResponse);
    }
}
