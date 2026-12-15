
package com.example.service;

import com.example.entity.Doctor;
import com.example.exception.DoctorAlreadyExistException;
import com.example.exception.DoctorNotFoundException;
import com.example.exception.UserNotFoundException;
import com.example.repository.DoctorRepository;
import com.example.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DoctorServices {

    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;

    public DoctorServices(
            DoctorRepository doctorRepository,
            UserRepository userRepository) {

        this.doctorRepository = doctorRepository;
        this.userRepository = userRepository;
    }

    // Create Doctor
    @Transactional
    public void createDoctor(Doctor doctor) {

        if (doctor.getUser() == null) {
            throw new IllegalArgumentException("User ID is required");
        }

        Long userId = doctor.getUser().getId();

        if (doctorRepository.existsById(doctor.getId())) {
            throw new DoctorAlreadyExistException("Doctor Already Exists With ID: " + doctor.getId());
        }

        if (doctorRepository.countByUserId(userId) > 0) {throw new DoctorAlreadyExistException("Doctor Profile Already Exist For UserId " + userId);}

        // Check whether User exists
        var user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("User Not Found With ID: " + userId));

        doctor.setUser(user);

        doctorRepository.save(doctor);
    }

    // Get All Doctors
    @Transactional
    public List<Doctor> getAllDoctor() {
        return doctorRepository.findAll();
    }

    // Get Doctor By ID
    @Transactional
    public Doctor doctorGetById(Long id) {

        return doctorRepository.findById(id).orElseThrow(() -> new DoctorNotFoundException("Doctor Not Found With ID: " + id));
    }

    // Delete Doctor
    @Transactional
    public Doctor deleteById(Long id) {

        Doctor existingDoctor = doctorRepository.findById(id).orElseThrow(() -> new DoctorNotFoundException("Doctor Not Found With ID: " + id));

        doctorRepository.delete(existingDoctor);

        return existingDoctor;
    }

    // Update Doctor
    @Transactional
    public Doctor updateInfo(Long id, Doctor doctor) {

        Doctor existingDoctor = doctorRepository.findById(id).orElseThrow(() -> new DoctorNotFoundException("Doctor Not Found With ID: " + id));

        existingDoctor.setLicence_number(doctor.getLicence_number());
        existingDoctor.setConsultation_fee(doctor.getConsultation_fee());
        existingDoctor.setExperience(doctor.getExperience());
        existingDoctor.setQualification(doctor.getQualification());
        existingDoctor.setSpecialization(doctor.getSpecialization());

        return doctorRepository.save(existingDoctor);
    }
}
