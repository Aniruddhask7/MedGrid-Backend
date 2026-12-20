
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

    // CREATE
    @Transactional
    public DoctorClinic createDoctorClinic(DoctorClinic doctorClinic) {

        Long doctorId = doctorClinic.getDoctor().getId();
        Long clinicId = doctorClinic.getClinic().getId();

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() ->
                        new RuntimeException("Doctor Not Found: " + doctorId));

        Clinics clinic = clinicRepository.findById(clinicId)
                .orElseThrow(() ->
                        new RuntimeException("Clinic Not Found: " + clinicId));

        // Check duplicate doctor-clinic relationship
        Long count = doctorClinicRepository.countDoctorClinic(
                doctorId, clinicId);

        if (count > 0) {
            throw new IllegalArgumentException(
                    "Doctor is already registered at this clinic");
        }

        doctorClinic.setDoctor(doctor);
        doctorClinic.setClinic(clinic);

        return doctorClinicRepository.save(doctorClinic);
    }

    // GET ALL
    @Transactional(readOnly = true)
    public List<DoctorClinic> getAllDoctorClinics() {
        return doctorClinicRepository.findAll();
    }

    // GET BY ID
    @Transactional(readOnly = true)
    public DoctorClinic getDoctorClinicById(Long id) {
        return doctorClinicRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("DoctorClinic Not Found: " + id));
    }

    // DELETE
    @Transactional
    public void deleteDoctorClinic(Long id) {
        DoctorClinic doctorClinic = getDoctorClinicById(id);
        doctorClinicRepository.delete(doctorClinic);
    }

    // UPDATE
    @Transactional
    public DoctorClinic updateDoctorClinic(Long id, DoctorClinic request) {

        DoctorClinic existing = getDoctorClinicById(id);

        Long doctorId = request.getDoctor().getId();
        Long clinicId = request.getClinic().getId();

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() ->
                        new RuntimeException("Doctor Not Found: " + doctorId));

        Clinics clinic = clinicRepository.findById(clinicId)
                .orElseThrow(() ->
                        new RuntimeException("Clinic Not Found: " + clinicId));

        // Check duplicate only when the relationship is changing
        boolean relationshipChanged =
                !existing.getDoctor().getId().equals(doctorId)
                        || !existing.getClinic().getId().equals(clinicId);

        if (relationshipChanged) {
            Long count = doctorClinicRepository.countDoctorClinic(
                    doctorId, clinicId);

            if (count > 0) {
                throw new IllegalArgumentException(
                        "Doctor is already registered at this clinic");
            }
        }

        existing.setDoctor(doctor);
        existing.setClinic(clinic);
        existing.setAvailability(request.getAvailability());
        existing.setConsultationFee(request.getConsultationFee());
        existing.setStartTime(request.getStartTime());
        existing.setEndTime(request.getEndTime());

        return doctorClinicRepository.save(existing);
    }



}
