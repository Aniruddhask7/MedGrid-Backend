
package com.example.service;

import com.example.dto.PatientMapper;
import com.example.dto.PatientResponseDTO;
import com.example.entity.Patients;
import com.example.entity.User;
import com.example.exception.PatientNotFoundException;
import com.example.exception.UserNotFoundException;
import com.example.exception.patientAlredyExistException;
import com.example.repository.PatientRepository;
import com.example.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PatientServices {

    private final PatientRepository patientRepository;
    private final UserRepository userRepository;

    public PatientServices(PatientRepository patientRepository,
                           UserRepository userRepository) {
        this.patientRepository = patientRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public PatientResponseDTO createPatient(Patients patient) {

        Long userId = patient.getUser().getId();

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new UserNotFoundException(
                                "User not found with ID: " + userId));

        if (patientRepository.countByUserId(userId) > 0) {
            throw new patientAlredyExistException(
                    "Patient profile already exists for User ID: " + userId);
        }

        patient.setUser(user);

        Patients savedPatient = patientRepository.save(patient);

        return PatientMapper.toDTO(savedPatient);
    }

    @Transactional
    public List<PatientResponseDTO> getAllPatients() {

        return patientRepository.findAll()
                .stream()
                .map(PatientMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public PatientResponseDTO getPatientsById(long id) {

        Patients patient = patientRepository.findById(id)
                .orElseThrow(() ->
                        new PatientNotFoundException("Patient not found"));

        return PatientMapper.toDTO(patient);
    }

    @Transactional
    public PatientResponseDTO deletePatientById(long id) {

        Patients existingPatient = patientRepository.findById(id)
                .orElseThrow(() ->
                        new PatientNotFoundException("Patient not found"));

        PatientResponseDTO response = PatientMapper.toDTO(existingPatient);

        patientRepository.delete(existingPatient);

        return response;
    }

    @Transactional
    public PatientResponseDTO updatePatentsDetails(long id, Patients patients) {

        Patients existingPatient = patientRepository.findById(id)
                .orElseThrow(() ->
                        new PatientNotFoundException("Patient not found"));

        existingPatient.setAddress(patients.getAddress());
        existingPatient.setBloodGroup(patients.getBloodGroup());
        existingPatient.setDateOfBirth(patients.getDateOfBirth());
        existingPatient.setGender(patients.getGender());

        Patients updatedPatient = patientRepository.save(existingPatient);

        return PatientMapper.toDTO(updatedPatient);
    }
}
