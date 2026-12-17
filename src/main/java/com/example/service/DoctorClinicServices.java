
package com.example.service;

import com.example.entity.Clinics;
import com.example.entity.Doctor;
import com.example.entity.DoctorClinic;
import com.example.repository.ClinicRepository;
import com.example.repository.DoctorClinicRepository;
import com.example.repository.DoctorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DoctorClinicServices {

    private final DoctorClinicRepository doctorClinicRepository;
    private final DoctorRepository doctorRepository;
    private final ClinicRepository clinicRepository;

    public DoctorClinicServices(
            DoctorClinicRepository doctorClinicRepository,
            DoctorRepository doctorRepository,
            ClinicRepository clinicRepository) {

        this.doctorClinicRepository = doctorClinicRepository;
        this.doctorRepository = doctorRepository;
        this.clinicRepository = clinicRepository;
    }

    @Transactional
    public DoctorClinic createDoctorClinic(DoctorClinic doctorClinic) {

        Long doctorId = doctorClinic.getDoctor().getId();
        Long clinicId = doctorClinic.getClinic().getId();

        Doctor doctor = doctorRepository.findById(doctorId).orElseThrow(() -> new RuntimeException("Doctor Not Found: " + doctorId));

        Clinics clinic = clinicRepository.findById(clinicId).orElseThrow(() -> new RuntimeException("Clinic Not Found: " + clinicId));

        doctorClinic.setDoctor(doctor);
        doctorClinic.setClinic(clinic);

        return doctorClinicRepository.save(doctorClinic);
    }

    @Transactional
    public List<DoctorClinic> getAllDoctorClinics() {
        return doctorClinicRepository.findAll();
    }

    @Transactional
    public DoctorClinic getDoctorClinicById(Long id) {
        return doctorClinicRepository.findById(id).orElseThrow(() -> new RuntimeException("DoctorClinic Not Found: " + id));
    }

    @Transactional
    public void deleteDoctorClinic(Long id) {
        DoctorClinic doctorClinic = getDoctorClinicById(id);
        doctorClinicRepository.delete(doctorClinic);
    }

   @Transactional
    public DoctorClinic updateDoctorClinic(Long id, DoctorClinic request) {

        DoctorClinic existing = getDoctorClinicById(id);

        Long doctorId = request.getDoctor().getId();
        Long clinicId = request.getClinic().getId();

        Doctor doctor = doctorRepository.findById(doctorId).orElseThrow(() -> new RuntimeException("Doctor Not Found: " + doctorId));

        Clinics clinic = clinicRepository.findById(clinicId).orElseThrow(() -> new RuntimeException("Clinic Not Found: " + clinicId));

        existing.setDoctor(doctor);
        existing.setClinic(clinic);
        existing.setAvailability(request.getAvailability());
        existing.setConsultationFee(request.getConsultationFee());

        return doctorClinicRepository.save(existing);
    }
}
