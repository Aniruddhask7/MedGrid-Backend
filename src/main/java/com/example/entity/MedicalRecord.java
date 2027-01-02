package com.example.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "medical_records")
@Getter
@Setter
public class MedicalRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "medical_record_generator")
    @SequenceGenerator(name = "medical_record_generator", sequenceName = "MEDICAL_RECORD_SEQ", allocationSize = 1)
    @Column(name = "record_id")
    private Long id;

    @NotNull(message = "Patient is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patients patient;

    @NotNull(message = "Consultation is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consultation_id", nullable = false)
    private Consultation consultation;

    @NotBlank(message = "Record type is required")
    @Size(max = 100)
    @Column(name = "RECORD_TYPE", nullable = false, length = 100)
    private String recordType;

    @NotBlank(message = "Description is required")
    @Lob
    @Column(name = "description", nullable = false)
    private String description;

    @Column(name = "record_date", nullable = false)
    private LocalDate recordDate;

    @PrePersist
    public void onCreate() {
        if (recordDate == null) {
            recordDate = LocalDate.now();
        }
    }
}