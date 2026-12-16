package com.example.dto;

import com.example.entity.Doctor;
import com.example.entity.User;

public class DoctorMapper {

    public static DoctorResponseDTO toDTO(Doctor doctor) {

        User user = doctor.getUser();

        UserResponseDTO userDTO = new UserResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getPhone()
        );

        return new DoctorResponseDTO(
                doctor.getId(),
                doctor.getSpecialization(),
                doctor.getQualification(),
                doctor.getExperience(),
                doctor.getConsultation_fee(),
                doctor.getLicence_number(),
                userDTO
        );
    }
}