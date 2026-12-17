
package com.example.controller;

import com.example.entity.DoctorClinic;
import com.example.service.DoctorClinicServices;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/doctor-clinic")
public class DoctorClinicController {

    private final DoctorClinicServices doctorClinicServices;

    public DoctorClinicController(DoctorClinicServices doctorClinicServices) {
        this.doctorClinicServices = doctorClinicServices;
    }

    // 1. Create
    @PostMapping
    public ResponseEntity<DoctorClinic> createDoctorClinic(@RequestBody DoctorClinic doctorClinic) {

        DoctorClinic response = doctorClinicServices.createDoctorClinic(doctorClinic);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 2. Get All
    @GetMapping
    public ResponseEntity<List<DoctorClinic>> getAllDoctorClinics() {
        List<DoctorClinic> response = doctorClinicServices.getAllDoctorClinics();
        return ResponseEntity.ok(response);
    }

    // 3. Get By ID
    @GetMapping("/get/{id}")
    public ResponseEntity<DoctorClinic> getDoctorClinicById(@PathVariable Long id) {
         DoctorClinic response = doctorClinicServices.getDoctorClinicById(id);
        return ResponseEntity.ok(response);
    }

    // 4. Delete
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteDoctorClinic(@PathVariable Long id) {

        doctorClinicServices.deleteDoctorClinic(id);

        return ResponseEntity.ok("Doctor Clinic Deleted Successfully");
    }

    // 5. Update
    @PutMapping("/put/{id}")
    public ResponseEntity<DoctorClinic> updateDoctorClinic(@PathVariable Long id, @RequestBody DoctorClinic doctorClinic) {

      DoctorClinic response =  doctorClinicServices.updateDoctorClinic(id, doctorClinic);
        return ResponseEntity.ok(response);
    }
}
