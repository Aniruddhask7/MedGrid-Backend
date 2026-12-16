
package com.example.controller;

import com.example.dto.DoctorResponseDTO;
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
    public ResponseEntity<List<DoctorResponseDTO>> getAllDoctor() {

        List<DoctorResponseDTO> doctorResponse = doctorServices.getAllDoctor();

        return ResponseEntity.ok(doctorResponse);
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<DoctorResponseDTO> doctorGetById(
            @PathVariable Long id) {

        DoctorResponseDTO doctorResponse = doctorServices.doctorGetById(id);

        return ResponseEntity.ok(doctorResponse);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<DoctorResponseDTO> deleteById(@PathVariable Long id) {

        DoctorResponseDTO doctorResponse = doctorServices.deleteById(id);

        return ResponseEntity.ok(doctorResponse);
    }



    @PutMapping("/put/{id}")
    public ResponseEntity<DoctorResponseDTO> updateInfo(@PathVariable Long id, @Valid @RequestBody Doctor doctor) {

        DoctorResponseDTO doctorResponse = doctorServices.updateInfo(id, doctor);

        return ResponseEntity.ok(doctorResponse);
    }
}
