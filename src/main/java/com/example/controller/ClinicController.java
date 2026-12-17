package com.example.controller;

import com.example.entity.Clinics;
import com.example.service.ClinicServices;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clinic")
public class ClinicController {

    private final ClinicServices clinicServices;
    public ClinicController(ClinicServices clinicServices){
        this.clinicServices =clinicServices;
    }


    @PostMapping
    public ResponseEntity<String>createClinics(@RequestBody Clinics clinics){
        clinicServices.createClinics(clinics);
        return ResponseEntity.status(HttpStatus.CREATED).body("Clinic Created Successfully");
    }


    @GetMapping
    public ResponseEntity<List<Clinics>>getAllClinics(){
      List<Clinics> clinicResponse =  clinicServices.getAllClinics();
        return ResponseEntity.status(HttpStatus.CREATED).body(clinicResponse);
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<Clinics>getClinicById(@PathVariable Long id){
        Clinics responseClinics = clinicServices.getClinicById(id);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseClinics);
    }


    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String>deleteById(@PathVariable Long id){
          clinicServices.deleteById(id);
        return ResponseEntity.status(HttpStatus.CREATED).body("Done");
    }


    @PutMapping("/put/{id}")
    public ResponseEntity<Clinics>updateClinics(@PathVariable Long id , @RequestBody Clinics clinics){
        Clinics responseClinics = clinicServices.updateClinics(id ,clinics );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(responseClinics);
    }



}
