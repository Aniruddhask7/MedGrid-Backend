package com.example.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MedicalRecordRequestDTO {

    @NotNull(message = "Patient ID is required")
    @Positive(message = "Patient ID must be positive")
    private Long patientId;

    @NotNull(message = "Consultation ID is required")
    @Positive(message = "Consultation ID must be positive")
    private Long consultationId;

    @NotBlank(message = "Record type is required")
    @Size(max = 100, message = "Record type cannot exceed 100 characters")
    private String recordType;

    @NotBlank(message = "Description is required")
    private String description;
}