package com.example.dto;

import com.example.entity.Patients;
import com.example.entity.User;

public class PatientMapper {

    public static PatientResponseDTO toDTO(Patients patient) {

        User user = patient.getUser();

        UserResponseDTO userDTO = new UserResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getPhone()
        );

        return new PatientResponseDTO(
                patient.getId(),
                patient.getGender(),
                patient.getBloodGroup(),
                patient.getAddress(),
                patient.getDateOfBirth(),
                userDTO
        );
    }
}