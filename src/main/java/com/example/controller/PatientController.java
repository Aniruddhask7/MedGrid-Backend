package com.example.controller;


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
    public PatientController(PatientServices patientServices){
        this.patientServices = patientServices;
    }



    @PostMapping
    public ResponseEntity<Patients>createPatient(@Valid @RequestBody Patients patients){
    Patients patient  = patientServices.createPatient(patients);
    return ResponseEntity.status(HttpStatus.CREATED).body(patient);

    }

    @GetMapping
    public ResponseEntity<List<Patients>>getAllPatients(){
      List<Patients> patient =  patientServices.getAllPatients();

      return ResponseEntity.ok(patient);

    }


    @GetMapping("/{id}")
    public ResponseEntity<Patients> getPatientsById (@PathVariable long id){
       Patients patient =  patientServices.getPatientsById(id);

        return ResponseEntity.ok(patient);

    }


    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deletePatientById (@PathVariable long id){
          patientServices.deletePatientById(id);

        return ResponseEntity.ok("Patient Deleted Successfully");

    }


    @PutMapping("/update/{id}")
    public ResponseEntity<Patients>upadetPatents(@PathVariable long id , @RequestBody Patients patients){
       Patients patient = patientServices.updatePatentsDetails(id , patients);

        return ResponseEntity.ok(patient);

    }





}
