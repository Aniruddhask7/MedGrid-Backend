package com.example.dto;

import com.example.entity.Doctor;
import com.example.entity.User;
import com.example.entity.Departments;

public class DoctorMapper {

    public static DoctorResponseDTO toDTO(Doctor doctor) {

        User user = doctor.getUser();

        UserResponseDTO userDTO = new UserResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getPhone()
        );

        Departments department = doctor.getDepartment();

        DepartmentResponseDTO departmentDTO = null;

        if (department != null) {
            departmentDTO = new DepartmentResponseDTO(
                    department.getId(),
                    department.getDepartmentName()
            );
        }

        return new DoctorResponseDTO(
                doctor.getId(),
                doctor.getSpecialization(),
                doctor.getQualification(),
                doctor.getExperience(),
                doctor.getConsultation_fee(),
                doctor.getLicence_number(),
                userDTO,
                departmentDTO
        );
    }
}