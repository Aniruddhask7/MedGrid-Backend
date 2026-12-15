package com.example.service;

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

@Service
public class PatientServices {

    private final PatientRepository patientRepository;
    private final UserRepository userRepository;

    public PatientServices(PatientRepository patientRepository , UserRepository userRepository){
        this.patientRepository = patientRepository;
        this.userRepository =userRepository;

    }


    @Transactional
    public Patients createPatient(Patients patient) {

        Long userId = patient.getUser().getId();

        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("User not found with ID: " + userId));

        if (patientRepository.countByUserId(userId) > 0) {
            throw new patientAlredyExistException("Patient profile already exists for User ID: " + userId);
        }

        patient.setUser(user);

        return patientRepository.save(patient);
    }



    @Transactional
    public List<Patients> getAllPatients(){
      return  patientRepository.findAll();
    }

    @Transactional
    public Patients getPatientsById(long id){
        return patientRepository.findById(id).orElseThrow(() -> new PatientNotFoundException("Patient not found"));
    }

    @Transactional
    public Patients deletePatientById(long id){
        Patients existingPatient = patientRepository.findById(id).orElseThrow(() -> new PatientNotFoundException("Patient not found"));
          patientRepository.delete(existingPatient);

          return existingPatient;
    }

    @Transactional
    public Patients updatePatentsDetails(long id , Patients patients){
        Patients existingPatient = patientRepository.findById(id).orElseThrow(() -> new PatientNotFoundException("Patient not found"));

         existingPatient.setAddress(patients.getAddress());
         existingPatient.setBloodGroup(patients.getBloodGroup());
         existingPatient.setDateOfBirth(patients.getDateOfBirth());
         existingPatient.setGender(patients.getGender());

        return patientRepository.save(existingPatient);
    }




}
