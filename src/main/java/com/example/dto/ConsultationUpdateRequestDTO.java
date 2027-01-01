package com.example.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ConsultationUpdateRequestDTO {

    @NotBlank(message = "Diagnosis is required")
    @Size(max = 500)
    private String diagnosis;

    @NotBlank(message = "Symptoms are required")
    @Size(max = 500)
    private String symptoms;

    private String notes;
}