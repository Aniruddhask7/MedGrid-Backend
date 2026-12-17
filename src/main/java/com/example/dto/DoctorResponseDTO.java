package com.example.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DoctorResponseDTO {

    private Long id;
    private String specialization;
    private String qualification;
    private String experience;
    private String consultation_fee;
    private String licence_number;

    private UserResponseDTO user;

    private DepartmentResponseDTO department;
}