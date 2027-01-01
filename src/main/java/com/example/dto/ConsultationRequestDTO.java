package com.example.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ConsultationRequestDTO {

    @NotNull(message = "Appointment ID is required")
    @Positive(message = "Appointment ID must be positive")
    private Long appointmentId;

    @NotBlank(message = "Diagnosis is required")
    @Size(max = 500)
    private String diagnosis;

    @NotBlank(message = "Symptoms are required")
    @Size(max = 500)
    private String symptoms;

    private String notes;
}