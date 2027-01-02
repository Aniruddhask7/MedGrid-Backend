package com.example.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MedicalRecordUpdateRequestDTO {

    @NotBlank(message = "Record type is required")
    @Size(max = 100, message = "Record type cannot exceed 100 characters")
    private String recordType;

    @NotBlank(message = "Description is required")
    private String description;
}