
package com.example.service;

import com.example.entity.Clinics;
import com.example.repository.ClinicRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClinicServices {

    private final ClinicRepository clinicRepository;

    public ClinicServices(ClinicRepository clinicRepository) {
        this.clinicRepository = clinicRepository;
    }

    @Transactional
    public void createClinics(Clinics clinics) {
        clinicRepository.save(clinics);
    }

    @Transactional
    public List<Clinics> getAllClinics() {
        return clinicRepository.findAll();
    }


    @Transactional
    public Clinics getClinicById(Long id) {
        return clinicRepository.findById(id).orElseThrow(() -> new RuntimeException("Clinic Not Found With ID: " + id));
    }


    @Transactional
    public void deleteById(Long id) {

        Clinics clinic = clinicRepository.findById(id).orElseThrow(() -> new RuntimeException("Clinic Not Found With ID: " + id));

        clinicRepository.delete(clinic);
    }


    @Transactional
    public Clinics updateClinics(Long id, Clinics clinics) {

        Clinics existingClinic = clinicRepository.findById(id).orElseThrow(() -> new RuntimeException("Clinic Not Found With ID: " + id));

        existingClinic.setClinic_name(clinics.getClinic_name());
        existingClinic.setAddress(clinics.getAddress());
        existingClinic.setCity(clinics.getCity());
        existingClinic.setPhone(clinics.getPhone());

        return clinicRepository.save(existingClinic);
    }
}
